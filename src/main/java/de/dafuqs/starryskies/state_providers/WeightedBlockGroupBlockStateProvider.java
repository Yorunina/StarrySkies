package de.dafuqs.starryskies.state_providers;

import com.mojang.serialization.*;
import de.dafuqs.starryskies.data_loaders.*;
import net.minecraft.core.BlockPos;
import net.minecraft.util.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.stateproviders.*;


public class WeightedBlockGroupBlockStateProvider extends BlockStateProvider {

	public static final Codec<WeightedBlockGroupBlockStateProvider> CODEC = ExtraCodecs.NON_EMPTY_STRING.fieldOf("group").xmap(WeightedBlockGroupBlockStateProvider::new, (provider) -> provider.group).codec();
	private final String group;
	
	protected WeightedBlockGroupBlockStateProvider(String group) {
		this.group = group;
	}
	
	public BlockStateProviderType<?> type() {
		return StarryStateProviders.WEIGHTED_BLOCK_GROUP_STATE_PROVIDER.get();
	}
	
	public BlockState getState(RandomSource random, BlockPos pos) {
		return WeightedBlockGroupDataLoader.INSTANCE.getEntry(group, random);
	}

}
