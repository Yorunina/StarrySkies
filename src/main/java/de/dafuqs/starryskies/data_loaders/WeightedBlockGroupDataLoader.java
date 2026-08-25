package de.dafuqs.starryskies.data_loaders;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.dafuqs.starryskies.StarrySkies;
import de.dafuqs.starryskies.Support;
import it.unimi.dsi.fastutil.objects.Object2FloatArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;
import java.util.Map;

public class WeightedBlockGroupDataLoader extends SimpleJsonResourceReloadListener {

	public static final String LOCATION = "starry_skies/weighted_block_group";
	public static final ResourceLocation ID = StarrySkies.id(LOCATION);
	public static final WeightedBlockGroupDataLoader INSTANCE = new WeightedBlockGroupDataLoader();

	protected static final Map<String, Map<Block, Float>> GROUPS = new Object2ObjectArrayMap<>();

	public record Entry(String group, Map<ResourceLocation, Float> weightedBlockIDs) {
		public static final Codec<WeightedBlockGroupDataLoader.Entry> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
				Codec.STRING.fieldOf("group").forGetter(WeightedBlockGroupDataLoader.Entry::group),
				Codec.unboundedMap(ResourceLocation.CODEC, Codec.FLOAT).fieldOf("blocks").forGetter(WeightedBlockGroupDataLoader.Entry::weightedBlockIDs)
		).apply(instance, WeightedBlockGroupDataLoader.Entry::new));
	}

	private WeightedBlockGroupDataLoader() {
		super(new Gson(), LOCATION);
	}

	@Override
	protected void apply(Map<ResourceLocation, JsonElement> prepared, ResourceManager manager, ProfilerFiller profiler) {
		GROUPS.clear();
		for (Map.Entry<ResourceLocation, JsonElement> entry : prepared.entrySet()) {
			Entry.CODEC.parse(JsonOps.INSTANCE, entry.getValue())
					.resultOrPartial(StarrySkies.LOGGER::error)
					.ifPresent(value -> {
						for (Map.Entry<ResourceLocation, Float> e : value.weightedBlockIDs().entrySet()) {
							if (BuiltInRegistries.BLOCK.containsKey(e.getKey())) {
								Block block = BuiltInRegistries.BLOCK.get(e.getKey());
								GROUPS.computeIfAbsent(value.group(), k -> new Object2FloatArrayMap<>()).put(block, e.getValue());
							}
						}
					});
		}
	}

	public Map<Block, Float> get(String blockGroup) {
		return GROUPS.get(blockGroup);
	}

	public BlockState getEntry(String group, RandomSource random) {
		Map<Block, Float> weightedBlocks = get(group);
		if (weightedBlocks == null) {
			StarrySkies.LOGGER.warn("Trying to query a nonexistent WeightedBlockGroup: {}", group);
			StarrySkies.LOGGER.error(Arrays.toString(Thread.currentThread().getStackTrace()));
			return Blocks.AIR.defaultBlockState();
		} else if (weightedBlocks.isEmpty()) {
			StarrySkies.LOGGER.warn("Trying to query an empty WeightedBlockGroup: {}", group);
			StarrySkies.LOGGER.error(Arrays.toString(Thread.currentThread().getStackTrace()));
			return Blocks.AIR.defaultBlockState();
		}
		return Support.getWeightedRandom(weightedBlocks, random).defaultBlockState();
	}

}
