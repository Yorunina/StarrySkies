package de.dafuqs.starryskies.worldgen.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.dafuqs.starryskies.StarrySkies;
import de.dafuqs.starryskies.Support;
import de.dafuqs.starryskies.configs.StarrySkyConfig;
import de.dafuqs.starryskies.registries.StarryRegistryKeys;
import de.dafuqs.starryskies.worldgen.ConfiguredSphere;
import de.dafuqs.starryskies.worldgen.GenerationGroup;
import de.dafuqs.starryskies.worldgen.PlacedSphere;
import de.dafuqs.starryskies.worldgen.SphereConfig;
import it.unimi.dsi.fastutil.objects.Object2FloatArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;



import java.awt.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static de.dafuqs.starryskies.Support.getWeightedRandom;

public class SystemGenerator {
	
	public static final Codec<SystemGenerator> CODEC = RecordCodecBuilder.create(
			instance -> instance.group(
					Codec.INT.fieldOf("spheres_per_system").forGetter(generator -> generator.spheresPerSystem),
					Codec.INT.fieldOf("min_distance_between_spheres").forGetter(generator -> generator.minDistanceBetweenSpheres),
					Codec.INT.fieldOf("floor_height").forGetter(generator -> generator.floorHeight),
					BlockState.CODEC.fieldOf("floor_state").forGetter(generator -> generator.floorState),
					BlockState.CODEC.fieldOf("bottom_state").forGetter(generator -> generator.bottomState),
					DefaultSphere.CODEC.listOf().fieldOf("fixed_spheres").forGetter(generator -> generator.defaultSpheres)
			).apply(instance, SystemGenerator::new)
	);
	
	private final int spheresPerSystem;
	private final int minDistanceBetweenSpheres;
	private final int floorHeight;
	private final BlockState floorState;
	private final BlockState bottomState;
	private final List<DefaultSphere> defaultSpheres;
	
	private final Map<Map<ConfiguredSphere<?, ?>, Float>, Float> generationGroups = new Object2FloatArrayMap<>();
	private final Map<Point, System> systemCache = new ConcurrentHashMap<>();
	private volatile boolean generationGroupsInitialized;
	
	public SystemGenerator(int spheresPerSystem, int minDistanceBetweenSpheres, int floorHeight, BlockState floorState, BlockState bottomState, List<DefaultSphere> defaultSpheres) {
		this.spheresPerSystem = spheresPerSystem;
		this.minDistanceBetweenSpheres = minDistanceBetweenSpheres;
		this.floorHeight = floorHeight;
		this.floorState = floorState;
		this.bottomState = bottomState;
		this.defaultSpheres = defaultSpheres;
	}
	
	public synchronized void addGenerationGroup(Map<ConfiguredSphere<?, ?>, Float> weightedSpheres, float weight) {
		this.generationGroups.put(weightedSpheres, weight);
	}

	/**
	 * Populates the generation groups for this system generator lazily from the registry access.
	 * Needed because Forge 1.20.1 starts generating chunks before ServerStartingEvent fires.
	 */
	public synchronized void ensureGenerationGroups(RegistryAccess registryAccess) {
		if (this.generationGroupsInitialized) {
			return;
		}
		Registry<GenerationGroup> generationGroupRegistry = registryAccess.registryOrThrow(StarryRegistryKeys.GENERATION_GROUP);
		Registry<SystemGenerator> systemGeneratorRegistry = registryAccess.registryOrThrow(StarryRegistryKeys.SYSTEM_GENERATOR);
		Registry<ConfiguredSphere<?, ?>> configuredSphereRegistry = registryAccess.registryOrThrow(StarryRegistryKeys.CONFIGURED_SPHERE);

		for (GenerationGroup generationGroup : generationGroupRegistry) {
			ResourceLocation generationGroupId = generationGroupRegistry.getResourceKey(generationGroup).orElseThrow().location();
			SystemGenerator systemGenerator = systemGeneratorRegistry.get(generationGroup.systemGeneratorId());
			if (systemGenerator != this) {
				continue;
			}

			Map<ConfiguredSphere<?, ?>, Float> weightedSpheres = new Object2ObjectArrayMap<>();
			for (ConfiguredSphere<?, ?> sphere : configuredSphereRegistry) {
				SphereConfig.Generation sphereGenerationGroup = sphere.getGenerationGroup();
				if (sphereGenerationGroup != null && sphereGenerationGroup.group().equals(generationGroupId)) {
					weightedSpheres.put(sphere, sphereGenerationGroup.weight());
				}
			}

			if (!weightedSpheres.isEmpty()) {
				this.addGenerationGroup(weightedSpheres, generationGroup.weight());
			}
		}
		this.generationGroupsInitialized = true;
	}
	
	public int getFloorHeight() {
		return this.floorHeight;
	}
	
	public BlockState getSeaBlock(int heightY) {
		if (heightY == 0) {
			return bottomState;
		} else {
			return floorState;
		}
	}
	
	/**
	 * Returns the system at the given chunk coordinates
	 * If a system does not exist yet, it will be generated
	 *
	 * @param chunkX chunk chunkX location
	 * @param chunkZ chunk chunkZ location
	 * @return The List of spheres representing the system this chunk is in
	 */
	public System getSystem(WorldGenLevel worldAccess, long seed, int chunkX, int chunkZ) {
		Point systemPos = Support.getSystemCoordinateFromChunkCoordinate(chunkX, chunkZ);
		return getSystem(worldAccess, seed, systemPos);
	}
	
	public System getSystem(WorldGenLevel world, BlockPos pos) {
		ChunkPos chunkPos = new ChunkPos(pos);
		Point systemPos = Support.getSystemCoordinateFromChunkCoordinate(chunkPos.x, chunkPos.z);
		return getSystem(world, world.getSeed(), systemPos);
	}
	
	public System getSystem(WorldGenLevel world, Point systemPos) {
		ensureGenerationGroups(world.registryAccess());
		return getOrGenerateSystem(world, world.getSeed(), systemPos, world.getMinBuildHeight(), world.getHeight());
	}
	
	public System getSystem(WorldGenLevel worldAccess, long seed, Point systemPos) {
		ensureGenerationGroups(worldAccess.registryAccess());
		return getOrGenerateSystem(worldAccess, seed, systemPos, worldAccess.getMinBuildHeight(), worldAccess.getHeight());
	}
	
	public Iterable<? extends PlacedSphere<?>> getSystem(ChunkAccess chunk, long seed, WorldGenLevel level) {
		ensureGenerationGroups(level.registryAccess());
		Point systemPos = Support.getSystemCoordinateFromChunkCoordinate(chunk.getPos().x, chunk.getPos().z);
		return getOrGenerateSystem(level, seed, systemPos, chunk.getMinBuildHeight(), chunk.getHeight());
	}

	private System getOrGenerateSystem(WorldGenLevel level, long seed, Point systemPos, int bottomY, int worldHeight) {
		return systemCache.computeIfAbsent(systemPos,
				key -> System.generateSystem(this, bottomY, worldHeight, seed, key, level));
	}
	
	public record DefaultSphere(int systemX, int systemZ, int x, int y, int z, ResourceLocation sphereId) {
		public static final Codec<DefaultSphere> CODEC = RecordCodecBuilder.create(
				instance -> instance.group(
						Codec.INT.fieldOf("system_x").forGetter(s -> s.systemX),
						Codec.INT.fieldOf("system_y").forGetter(s -> s.systemZ),
						Codec.INT.fieldOf("x").forGetter(s -> s.x),
						Codec.INT.fieldOf("y").forGetter(s -> s.y),
						Codec.INT.fieldOf("z").forGetter(s -> s.z),
						ResourceLocation.CODEC.fieldOf("sphere_id").forGetter(s -> s.sphereId)
				).apply(instance, DefaultSphere::new)
		);
	}
	
	public record System(List<PlacedSphere<?>> spheres) implements Iterable<PlacedSphere<?>> {
		
		private static System generateSystem(SystemGenerator systemGenerator, int bottomY, int worldHeight, long seed, Point systemPoint, WorldGenLevel level) {
			int systemPointX = systemPoint.x;
			int systemPointZ = systemPoint.y;
			
			WorldgenRandom systemRandom = getSystemRandom(systemPoint, seed);
			
			// Places a log/leaf planet at 16, 16 in the starry dimension etc.
			List<PlacedSphere<?>> defaultSpheres = getDefaultSpheres(systemGenerator, systemPointX, systemPointZ, systemRandom, level);
			List<PlacedSphere<?>> spheresInSystem = new ArrayList<>(defaultSpheres);
			
			// try to create DENSITY spheresInSystem in this system
			for (int currentDensity = 0; currentDensity < systemGenerator.spheresPerSystem; currentDensity++) {
				
				// create new planets
				PlacedSphere<?> currentSphere = getRandomSphere(systemGenerator, systemRandom, systemPoint, level, bottomY, worldHeight, spheresInSystem);
				if (currentSphere == null) {
					continue;
				}
				
				spheresInSystem.add(currentSphere);
			}
			
			StarrySkies.LOGGER.debug("Created a new system with {} spheres at system position {},{}", spheresInSystem.size(), systemPointX, systemPointZ);
			
			return new System(spheresInSystem);
		}
		
		private static WorldgenRandom getSystemRandom(Point systemPoint, long seed) {
			WorldgenRandom systemRandom = new WorldgenRandom(new LegacyRandomSource(seed));
			systemRandom.setLargeFeatureSeed(seed, systemPoint.x, systemPoint.y);
			return systemRandom;
		}
		
		private static List<PlacedSphere<?>> getDefaultSpheres(SystemGenerator systemGenerator, int systemPointX, int systemPointZ, WorldgenRandom systemRandom, WorldGenLevel level) {
			if (systemGenerator.defaultSpheres.isEmpty()) {
				return List.of();
			}

			Registry<ConfiguredSphere<?, ?>> templateRegistry = level.registryAccess().registryOrThrow(StarryRegistryKeys.CONFIGURED_SPHERE);
			ArrayList<PlacedSphere<?>> defaultSpheres = new ArrayList<>();
			for (DefaultSphere defaultSphere : systemGenerator.defaultSpheres) {
				if (systemPointX == defaultSphere.systemX && systemPointZ == defaultSphere.systemZ) {
					ConfiguredSphere<?, ?> template = templateRegistry.get(defaultSphere.sphereId);
					if (template != null) {
						BlockPos pos = new BlockPos(defaultSphere.x, defaultSphere.y, defaultSphere.z);
						PlacedSphere<?> sphere = template.generate(systemRandom, level, new BlockPos(pos), template.getSize(systemRandom));
						sphere.setPosition(pos);
						defaultSpheres.add(sphere);
					}
				}
			}
			
			return defaultSpheres;
		}
		
		private static PlacedSphere<?> getRandomSphere(SystemGenerator systemGenerator, WorldgenRandom systemRandom, Point systemPoint, WorldGenLevel level, int bottomY, int worldHeight, List<PlacedSphere<?>> spheresInSystem) {
			int systemSizeChunks = StarrySkyConfig.CONFIG.systemSizeChunks.get();
			int systemSizeBlocks = systemSizeChunks * 16;
			int maxAttempts = Math.min(256, Math.max(64, systemGenerator.spheresPerSystem / 4));

			for (int attempt = 0; attempt < maxAttempts; attempt++) {
				Map<ConfiguredSphere<?, ?>, Float> spheresInSelectedGroup = getWeightedRandom(systemGenerator.generationGroups, systemRandom);
				if (spheresInSelectedGroup == null || spheresInSelectedGroup.isEmpty()) {
					return null;
				}
				ConfiguredSphere<?, ?> selectedSphere = getWeightedRandom(spheresInSelectedGroup, systemRandom);
				if (selectedSphere == null) {
					return null;
				}

				float radius = selectedSphere.getSize(systemRandom);
				if (!Float.isFinite(radius) || radius <= 0.0F) {
					continue;
				}
				int iRadius = (int) Math.ceil(radius);
				int minCoordinate = iRadius;
				int maxCoordinate = systemSizeBlocks - iRadius;
				int yRange = worldHeight - systemGenerator.floorHeight - iRadius * 2;
				if (maxCoordinate < minCoordinate || yRange <= 0) {
					return null;
				}

				int xPos = Support.getRandomBetween(systemRandom, minCoordinate, maxCoordinate)
						+ systemSizeBlocks * systemPoint.x;
				int zPos = Support.getRandomBetween(systemRandom, minCoordinate, maxCoordinate)
						+ systemSizeBlocks * systemPoint.y;
				int yPos = bottomY + systemGenerator.floorHeight + iRadius + systemRandom.nextInt(yRange);
				BlockPos spherePos = new BlockPos(xPos, yPos, zPos);
				PlacedSphere<?> placed = selectedSphere.generate(systemRandom, level, spherePos, radius);
				placed.setPosition(spherePos);

				boolean intersects = false;
				for (PlacedSphere<?> sphere : spheresInSystem) {
					int distMin = sphere.getRadius() + iRadius + systemGenerator.minDistanceBetweenSpheres;
					if (spherePos.distSqr(sphere.getPosition()) < (long) distMin * distMin) {
						intersects = true;
						break;
					}
				}
				if (!intersects) {
					return placed;
				}
			}

			StarrySkies.LOGGER.debug("Could not place a sphere in system {},{} after {} attempts", systemPoint.x, systemPoint.y, maxAttempts);
			return null;
		}

		@Override
		public Iterator<PlacedSphere<?>> iterator() {
			return this.spheres.iterator();
		}
	}
	
}
