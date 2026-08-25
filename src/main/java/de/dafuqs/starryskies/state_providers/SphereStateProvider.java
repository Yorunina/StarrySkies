package de.dafuqs.starryskies.state_providers;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import de.dafuqs.starryskies.mixin.BlockStateProviderInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.stateproviders.*;

import java.util.stream.Stream;

public class SphereStateProvider {

	/**
	 * Inline (key-less) dispatch for block state providers inside record codecs.
	 * Uses the vanilla BlockStateProvider.CODEC internally, which is proven to work with
	 * the DFU version shipped in 1.20.1.
	 */
	public static final MapCodec<BlockStateProvider> BLOCK_STATE_PROVIDER_MAP_CODEC = new MapCodec<>() {
		@Override
		public <T> DataResult<BlockStateProvider> decode(DynamicOps<T> ops, MapLike<T> input) {
			return BlockStateProvider.CODEC.decode(ops, ops.createMap(input.entries())).map(com.mojang.datafixers.util.Pair::getFirst);
		}

		@Override
		public <T> RecordBuilder<T> encode(BlockStateProvider input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
			T encoded = BlockStateProvider.CODEC.encodeStart(ops, input)
					.getOrThrow(false, error -> new IllegalStateException("Failed to encode block state provider: " + error));
			ops.getMap(encoded).result().ifPresent(map -> map.entries().forEach(entry -> prefix.add(entry.getFirst(), entry.getSecond())));
			return prefix;
		}

		@Override
		public <T> Stream<T> keys(DynamicOps<T> ops) {
			return Stream.of(ops.createString("type"));
		}
	};

	public static final Codec<SphereStateProvider> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
			BLOCK_STATE_PROVIDER_MAP_CODEC.forGetter((provider) -> provider.provider),
			Codec.BOOL.optionalFieldOf("reroll_for_every_pos", false).forGetter((provider) -> provider.rerollForEveryPos)
	).apply(instance, SphereStateProvider::new));
	
	private final BlockStateProvider provider;
	private final boolean rerollForEveryPos;
	
	public SphereStateProvider(BlockStateProvider provider, boolean rerollForEveryPos) {
		this.provider = provider;
		this.rerollForEveryPos = rerollForEveryPos;
	}
	
	public BlockStateProvider getForSphere(WorldGenLevel level, RandomSource random, BlockPos spherePos) {
		if (rerollForEveryPos) {
			return provider;
		} else {
			return BlockStateProvider.simple(provider.getState(random, spherePos));
		}
	}
	
}
