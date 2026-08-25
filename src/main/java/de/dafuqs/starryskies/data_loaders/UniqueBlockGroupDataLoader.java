package de.dafuqs.starryskies.data_loaders;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import de.dafuqs.starryskies.StarrySkies;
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
import java.util.List;
import java.util.Map;

public class UniqueBlockGroupDataLoader extends SimpleJsonResourceReloadListener {

	public static final String LOCATION = "starry_skies/unique_block_group";
	public static final ResourceLocation ID = StarrySkies.id(LOCATION);
	public static final UniqueBlockGroupDataLoader INSTANCE = new UniqueBlockGroupDataLoader();

	protected static final Map<String, Block> GROUPS = new Object2ObjectArrayMap<>();

	public record Entry(String group, List<ResourceLocation> blockIDs) {
		public static final Codec<Entry> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
				Codec.STRING.fieldOf("group").forGetter(Entry::group),
				ResourceLocation.CODEC.listOf().fieldOf("blocks").forGetter(Entry::blockIDs)
		).apply(instance, Entry::new));
	}

	private UniqueBlockGroupDataLoader() {
		super(new Gson(), LOCATION);
	}

	@Override
	protected void apply(Map<ResourceLocation, JsonElement> prepared, ResourceManager manager, ProfilerFiller profiler) {
		GROUPS.clear();
		for (Map.Entry<ResourceLocation, JsonElement> entry : prepared.entrySet()) {
			Entry.CODEC.parse(JsonOps.INSTANCE, entry.getValue())
					.resultOrPartial(StarrySkies.LOGGER::error)
					.ifPresent(value -> {
						for (ResourceLocation blockId : value.blockIDs()) {
							if (BuiltInRegistries.BLOCK.containsKey(blockId)) {
								GROUPS.putIfAbsent(value.group(), BuiltInRegistries.BLOCK.get(blockId));
								break;
							}
						}
					});
		}
	}

	public Block get(String id) {
		return GROUPS.get(id);
	}

	public BlockState getEntry(String group, RandomSource random) {
		Block block = UniqueBlockGroupDataLoader.INSTANCE.get(group);
		if (block == null) {
			StarrySkies.LOGGER.warn("Trying to query a nonexistent UniqueBlockGroup: {}", group);
			StarrySkies.LOGGER.error(Arrays.toString(Thread.currentThread().getStackTrace()));
			return Blocks.AIR.defaultBlockState();
		}
		return block.defaultBlockState();
	}

}