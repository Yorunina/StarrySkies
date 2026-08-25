package de.dafuqs.starryskies.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import de.dafuqs.starryskies.configs.StarrySkyConfig;
import de.dafuqs.starryskies.registries.StarryRegistryKeys;
import de.dafuqs.starryskies.worldgen.ConfiguredSphere;
import de.dafuqs.starryskies.worldgen.PlacedSphere;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceKeyArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.WorldgenRandom;

public class GenerateSphereCommand {

	private static final DynamicCommandExceptionType SPHERE_NOT_FOUND_EXCEPTION = new DynamicCommandExceptionType((id) ->
			Component.translatable("commands.starry_skies.locate.sphere.not_found", id));

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext registryAccess) {
		dispatcher.register(Commands.literal("starryskies_generate")
				.requires((source) -> source.hasPermission(StarrySkyConfig.CONFIG.generateSphereCommandRequiredPermissionLevel.get()))
				.then(Commands.argument("sphere", ResourceKeyArgument.key(StarryRegistryKeys.CONFIGURED_SPHERE))
						.executes(context -> execute(context.getSource(), null, resolveSphere(context)))
						.then(Commands.argument("pos", BlockPosArgument.blockPos())
								.executes(context -> execute(context.getSource(), BlockPosArgument.getLoadedBlockPos(context, "pos"), resolveSphere(context))))));
	}

	@SuppressWarnings("unchecked")
	private static Holder.Reference<ConfiguredSphere<?, ?>> resolveSphere(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		ResourceKey<ConfiguredSphere<?, ?>> key = context.getArgument("sphere", ResourceKey.class);
		return context.getSource().registryAccess().registryOrThrow(StarryRegistryKeys.CONFIGURED_SPHERE).getHolder(key)
				.orElseThrow(() -> SPHERE_NOT_FOUND_EXCEPTION.create(key.location()));
	}

	private static int execute(CommandSourceStack source, BlockPos pos, Holder<ConfiguredSphere<?, ?>> entry) {
		if (pos == null) {
			pos = BlockPos.containing(source.getPosition());
		}

		ConfiguredSphere<?, ?> sphere = entry.value();
		ServerLevel level = source.getLevel();
		RandomSource random = level.getRandom();
		WorldgenRandom chunkRandom = new WorldgenRandom(random);
		PlacedSphere<?> placed = sphere.generate(chunkRandom, level, pos, sphere.getSize(chunkRandom));
		placed.setPosition(new BlockPos(pos.getX(), pos.getY(), pos.getZ()));

		placed.streamChunksWithSphere().forEach(chunkPos -> placed.generate(level.getChunk(chunkPos.x, chunkPos.z), level));
		placed.streamChunksWithSphere().forEach(chunkPos -> placed.decorate(level, chunkPos.getWorldPosition(), random));
		placed.populateEntities(new ChunkPos(pos), level, chunkRandom);
		placed.streamBlockPosesOfSpheres().forEach(blockPos -> level.getChunkSource().blockChanged(blockPos));

		return 0;
	}

}
