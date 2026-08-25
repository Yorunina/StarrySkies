package de.dafuqs.starryskies.state_providers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProviderType;


import java.util.List;

public class AlternatingBockStateProvider extends BlockStateProvider {

	public static final Codec<AlternatingBockStateProvider> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
			BlockState.CODEC.listOf().fieldOf("states").forGetter((provider) -> provider.states)
	).apply(instance, AlternatingBockStateProvider::new));
	private final List<BlockState> states;
	
	protected AlternatingBockStateProvider(List<BlockState> states) {
		this.states = states;
	}
	
	public BlockStateProviderType<?> type() {
		return StarryStateProviders.ALTERNATING_STATE_PROVIDER.get();
	}

	public BlockState getState(RandomSource random, BlockPos pos) {
		int sum = Math.abs(pos.getX()) + Math.abs(pos.getY()) + Math.abs(pos.getZ());
		int mod = sum % this.states.size();
		return states.get(mod);
	}

}
