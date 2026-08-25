package de.dafuqs.starryskies;

import com.mojang.datafixers.util.Pair;
import de.dafuqs.starryskies.configs.StarrySkyConfig;
import de.dafuqs.starryskies.worldgen.ConfiguredSphere;
import de.dafuqs.starryskies.worldgen.PlacedSphere;
import de.dafuqs.starryskies.worldgen.dimension.StarrySkyChunkGenerator;
import de.dafuqs.starryskies.worldgen.dimension.SystemGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;


import java.awt.Point;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class Support {

	private static final List<SystemOffset> AROUND_POINTS = List.of(
			new SystemOffset(0, 0),
			new SystemOffset(1, -1),
			new SystemOffset(1, 0),
			new SystemOffset(1, 1),
			new SystemOffset(0, -1),
			new SystemOffset(0, 1),
			new SystemOffset(-1, -1),
			new SystemOffset(-1, 0),
			new SystemOffset(-1, 1)
	);
	
	public static Optional<SphereDistance> getClosestSphere(ServerLevel world, BlockPos pos) {
		if (!(world.getChunkSource().getGenerator() instanceof StarrySkyChunkGenerator starrySkyChunkGenerator)) {
			return Optional.empty();
		}
		
		SystemGenerator systemGenerator = starrySkyChunkGenerator.getSystemGenerator();
		if (systemGenerator != null) {
			PlacedSphere<?> closestSphere = null;
			double currentMinDistance = Double.MAX_VALUE;
			
			for (PlacedSphere<?> p : systemGenerator.getSystem(world, pos)) {
				double currDist = pos.distSqr(p.getPosition());
				if (currDist < currentMinDistance) {
					currentMinDistance = currDist;
					closestSphere = p;
				}
			}
			
			return closestSphere == null
					? Optional.empty()
					: Optional.of(new SphereDistance(closestSphere, currentMinDistance));
		} else {
			return Optional.empty();
		}
	}
	
	public static Optional<Pair<BlockPos, Holder<ConfiguredSphere<?, ?>>>> getClosestSphere3x3(ServerLevel serverWorld, BlockPos position, Predicate<Holder<ConfiguredSphere<?, ?>>> predicate, RegistryAccess registryManager) {
		if (!(serverWorld.getChunkSource().getGenerator() instanceof StarrySkyChunkGenerator starrySkyChunkGenerator)) {
			return Optional.empty();
		}
		
		SystemGenerator systemGenerator = starrySkyChunkGenerator.getSystemGenerator();
		if (systemGenerator == null) {
			return Optional.empty();
		}
		
		PlacedSphere<?> closestSphere = null;
		double currentMinDistance = Double.MAX_VALUE;
		ChunkPos chunkPos = new ChunkPos(position);
		Point systemPos = getSystemCoordinateFromChunkCoordinate(chunkPos.x, chunkPos.z);
		for (SystemOffset currentPoint : AROUND_POINTS) {
			
			for (PlacedSphere<?> p : systemGenerator.getSystem(serverWorld, new Point(systemPos.x + currentPoint.x(), systemPos.y + currentPoint.z()))) {
				if (predicate.test(p.getRegistryEntry(registryManager))) {
					double currDist = position.distSqr(p.getPosition());
					if (currDist < currentMinDistance) {
						currentMinDistance = currDist;
						closestSphere = p;
					}
				}
			}
		}

		return closestSphere == null
				? Optional.empty()
				: Optional.of(new Pair<>(closestSphere.getPosition(), closestSphere.getRegistryEntry(registryManager)));
	}

	public static <E> E getWeightedRandom(Map<E, Float> weights, RandomSource random) {
		E result = null;
		double bestValue = Double.MAX_VALUE;

		for (Map.Entry<E, Float> entry : weights.entrySet()) {
			Float weight = entry.getValue();
			if (weight == null || !Float.isFinite(weight) || weight <= 0.0F) {
				continue;
			}

			double value = -Math.log(Math.max(Double.MIN_VALUE, random.nextDouble())) / weight;

			if (value < bestValue) {
				bestValue = value;
				result = entry.getKey();
			}
		}
		return result;
	}

	public static Point getSystemCoordinateFromChunkCoordinate(int chunkX, int chunkZ) {
		int systemSizeChunks = StarrySkyConfig.CONFIG.systemSizeChunks.get();
		return new Point(
				Math.floorDiv(chunkX, systemSizeChunks),
				Math.floorDiv(chunkZ, systemSizeChunks)
		);
	}

	/**
	 * Returns a random number between lowest and highest
	 *
	 * @param lowest  The lowest number (inclusive)
	 * @param highest The highest number (inclusive)
	 * @return The random number between lowest and highest
	 */
	public static int getRandomBetween(RandomSource random, int lowest, int highest) {
		return lowest + random.nextInt(highest - lowest + 1);
	}

	public static float getRandomBetween(RandomSource random, float lowest, float highest) {
		return lowest + random.nextFloat() * (highest - lowest);
	}

	public static double getDistance(double x1, double y1, double z1, double x2, double y2, double z2) {
		return Math.sqrt((x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2) + (z1 - z2) * (z1 - z2));
	}

	public static double getDistance(BlockPos blockPos1, BlockPos blockpos2) {
		return getDistance(blockPos1.getX(), blockPos1.getY(), blockPos1.getZ(), blockpos2.getX(), blockpos2.getY(), blockpos2.getZ());
	}

	public static boolean isBlockPosInChunkPos(ChunkPos chunkPos, BlockPos blockPos) {
		return (blockPos.getX() >= chunkPos.getMinBlockX()
				&& blockPos.getX() < chunkPos.getMinBlockX() + 16
				&& blockPos.getZ() >= chunkPos.getMinBlockZ()
				&& blockPos.getZ() < chunkPos.getMinBlockZ() + 16);
	}

	public static int getLowerGroundBlock(LevelAccessor world, BlockPos position, int minHeight) {
		BlockPos.MutableBlockPos blockPos$Mutable = new BlockPos.MutableBlockPos(position.getX(), position.getY(), position.getZ());

		//if height is an air block, move down until we reached a solid block. We are now on the surface of a piece of land
		while (blockPos$Mutable.getY() > minHeight) {
			if (!world.isEmptyBlock(blockPos$Mutable)) {
				break;
			}
			blockPos$Mutable.move(Direction.DOWN);
		}
		return blockPos$Mutable.getY();
	}

	public static int getUpperGroundBlock(LevelAccessor world, BlockPos position, int maxHeight) {
		BlockPos.MutableBlockPos blockPos$Mutable = new BlockPos.MutableBlockPos(position.getX(), position.getY(), position.getZ());

		// If the starting position is empty, move up until a solid block is found.
		while (blockPos$Mutable.getY() < maxHeight) {
			if (!world.isEmptyBlock(blockPos$Mutable)) {
				return blockPos$Mutable.getY();
			}
			blockPos$Mutable.move(Direction.UP);
		}
		return -1;
	}
	
	public static class SphereDistance {
		public PlacedSphere<?> sphere;
		public double squaredDistance;
		
		public SphereDistance(PlacedSphere<?> sphere, double squaredDistance) {
			this.sphere = sphere;
			this.squaredDistance = squaredDistance;
		}
	}

	private record SystemOffset(int x, int z) {
	}
	
}
