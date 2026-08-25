package de.dafuqs.starryskies.worldgen.dimension;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.dafuqs.starryskies.registries.StarryRegistryKeys;
import de.dafuqs.starryskies.worldgen.PlacedSphere;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.RandomSupport;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class StarrySkyChunkGenerator extends ChunkGenerator {

	public static final Codec<StarrySkyChunkGenerator> CODEC = RecordCodecBuilder.create(
			(instance) -> instance.group(
					BiomeSource.CODEC.fieldOf("biome_source").forGetter((generator) -> generator.biomeSource),
					RegistryFileCodec.create(StarryRegistryKeys.SYSTEM_GENERATOR, SystemGenerator.CODEC).fieldOf("system_generator").forGetter((generator) -> generator.systemGenerator)
			).apply(instance, StarrySkyChunkGenerator::new));

	protected final Holder<SystemGenerator> systemGenerator;

	public StarrySkyChunkGenerator(BiomeSource biomeSource, Holder<SystemGenerator> systemGenerator) {
		super(biomeSource);
		this.systemGenerator = systemGenerator;
	}

	@Override
	protected Codec<? extends ChunkGenerator> codec() {
		return CODEC;
	}

	@Override
	public void buildSurface(WorldGenRegion region, StructureManager structures, RandomState noiseConfig, ChunkAccess chunk) {
		ChunkPos chunkPos = chunk.getPos();

		int chunkPosStartX = chunkPos.getMinBlockX();
		int chunkPosStartZ = chunkPos.getMinBlockZ();

		// Generate floor if set
		if (systemGenerator.value().getFloorHeight() > chunk.getMinBuildHeight()) {
			for (int y = chunk.getMinBuildHeight(); y < getSeaLevel(); y++) {
				for (int x = 0; x < 16; x++) {
					for (int z = 0; z < 16; z++) {
						chunk.setBlockState(new BlockPos(chunkPosStartX + x, y, chunkPosStartZ + z), systemGenerator.value().getSeaBlock(y), false);
					}
				}
			}
		}
	}

	@Override
	public void applyCarvers(WorldGenRegion chunkRegion, long seed, RandomState noiseConfig, BiomeManager biomeAccess, StructureManager structureAccessor, ChunkAccess chunk, GenerationStep.Carving step) {
		// no carver
		// generate spheres
		for (PlacedSphere<?> sphere : systemGenerator.value().getSystem(chunk, seed, chunkRegion)) {
			if (sphere.isInChunk(chunk.getPos())) {
				sphere.generate(chunk, chunkRegion);
			}
		}
	}

	@Override
	public int getGenDepth() {
		return systemGenerator.value().getFloorHeight();
	}

	@Override
	public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState noiseConfig, StructureManager structureAccessor, ChunkAccess chunk) {
		return CompletableFuture.completedFuture(chunk);
	}

	@Override
	public void spawnOriginalMobs(WorldGenRegion chunkRegion) {
		ChunkPos chunkPos = chunkRegion.getCenter();
		Holder<Biome> biome = chunkRegion.getBiome(chunkPos.getWorldPosition().atY(chunkRegion.getMaxBuildHeight()));
		WorldgenRandom chunkRandom = new WorldgenRandom(new LegacyRandomSource(RandomSupport.generateUniqueSeed()));
		chunkRandom.setDecorationSeed(chunkRegion.getSeed(), chunkPos.getMinBlockX(), chunkPos.getMinBlockZ());
		NaturalSpawner.spawnMobsForChunkGeneration(chunkRegion, biome, chunkPos, chunkRandom);

		for (PlacedSphere<?> sphere : systemGenerator.value().getSystem(chunkRegion, chunkRegion.getSeed(), chunkPos.x, chunkPos.z)) {
			sphere.populateEntities(chunkPos, chunkRegion, chunkRandom);
		}
	}

	@Override
	public int getSeaLevel() {
		return systemGenerator.value().getFloorHeight();
	}

	@Override
	public int getMinY() {
		return 0;
	}

	@Override
	public int getBaseHeight(int x, int z, Heightmap.Types heightmap, LevelHeightAccessor world, RandomState noiseConfig) {
		return systemGenerator.value().getFloorHeight();
	}

	@Override
	public void addDebugScreenInfo(List<String> text, RandomState noiseConfig, BlockPos pos) {

	}

	@Override
	public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor world, RandomState noiseConfig) {
		BlockState[] states = new BlockState[world.getHeight()];
		Arrays.fill(states, Blocks.AIR.defaultBlockState());
		return new NoiseColumn(world.getMinBuildHeight(), states);
	}

	public SystemGenerator getSystemGenerator() {
		return this.systemGenerator.value();
	}
}
