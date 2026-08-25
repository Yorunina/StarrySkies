package de.dafuqs.starryskies;

import de.dafuqs.starryskies.advancements.StarryAdvancementCriteria;
import de.dafuqs.starryskies.commands.ClosestSphereCommand;
import de.dafuqs.starryskies.commands.GenerateSphereCommand;
import de.dafuqs.starryskies.configs.StarrySkyConfig;
import de.dafuqs.starryskies.data_loaders.UniqueBlockGroupDataLoader;
import de.dafuqs.starryskies.data_loaders.WeightedBlockGroupDataLoader;
import de.dafuqs.starryskies.registries.*;
import de.dafuqs.starryskies.state_providers.StarryStateProviders;
import de.dafuqs.starryskies.worldgen.*;
import de.dafuqs.starryskies.worldgen.dimension.StarrySkyChunkGenerator;
import de.dafuqs.starryskies.worldgen.dimension.SystemGenerator;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Optional;

@Mod(value = StarrySkies.MOD_ID)
@Mod.EventBusSubscriber(modid = StarrySkies.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class StarrySkies {
	
	public static final String MOD_ID = "starry_skies";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	
	public static ResourceLocation id(String name) {
		return new ResourceLocation(MOD_ID, name);
	}
	
	public static boolean isStarryWorld(ServerLevel world) {
		ChunkGenerator chunkGenerator = world.getChunkSource().getGenerator();
		return chunkGenerator instanceof StarrySkyChunkGenerator;
	}

	public StarrySkies() {
		LOGGER.info("Starting up...");
		IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
		ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, StarrySkyConfig.CONFIG_SPEC);

		MinecraftForge.EVENT_BUS.addListener((AddReloadListenerEvent event) -> {
			event.addListener(UniqueBlockGroupDataLoader.INSTANCE);
			event.addListener(WeightedBlockGroupDataLoader.INSTANCE);
		});

		// Register all the stuff
		StarryRegistries.registerRegistries(modBus);
		modBus.addListener((RegisterEvent event) -> {
			event.register(Registries.CHUNK_GENERATOR, StarrySkies.id("starry_skies"), () -> StarrySkyChunkGenerator.CODEC);
		});
		modBus.addListener(StarryRegistries::registerDynamicRegistries);
		StarryStateProviders.register(modBus);
		Spheres.register(modBus);
		StarryFeatures.register(modBus);
		SphereDecorators.register(modBus);
		StarryAdvancementCriteria.register(modBus);

		LOGGER.info("Finished loading.");
	}

	private final static int ADVANCEMENT_CHECK_TICKS = 100;
	private static int tickCounter;

	@SubscribeEvent
	public static void serverTick(TickEvent.ServerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		tickCounter++;
		if (tickCounter % ADVANCEMENT_CHECK_TICKS == 0) {
			tickCounter = 0;
			PlayerList playerList = event.getServer().getPlayerList();
			for (ServerPlayer serverPlayerEntity : playerList.getPlayers()) {
				if (StarrySkies.isStarryWorld(serverPlayerEntity.serverLevel())) {
					Optional<Support.SphereDistance> distance = Support.getClosestSphere(serverPlayerEntity.serverLevel(), serverPlayerEntity.blockPosition());
					if (distance.isPresent() && (Math.sqrt(distance.get().squaredDistance)) < distance.get().sphere.getRadius() + 2) {
						PlacedSphere<?> sphere = distance.get().sphere;
						StarryAdvancementCriteria.SPHERE_DISCOVERED.trigger(serverPlayerEntity, sphere);
					}
				}
			}
		}
	}

	@SubscribeEvent
	public static void register(ServerStartingEvent event) {
		// Build a final map of sphere generation data for each chunk generator
		MinecraftServer server = event.getServer();
		Registry<GenerationGroup> generationGroupRegistry = server.registryAccess().registryOrThrow(StarryRegistryKeys.GENERATION_GROUP);
		Registry<SystemGenerator> systemGeneratorRegistry = server.registryAccess().registryOrThrow(StarryRegistryKeys.SYSTEM_GENERATOR);
		Registry<ConfiguredSphere<?, ?>> configuredSphereRegistry = server.registryAccess().registryOrThrow(StarryRegistryKeys.CONFIGURED_SPHERE);

		for (GenerationGroup generationGroup : generationGroupRegistry) {
			// cursed generator group id lookup. Using getEntries() does return random order, making worldgen undeterministic :C
			ResourceLocation generationGroupId = generationGroupRegistry.getResourceKey(generationGroup).orElseThrow().location();
			ResourceLocation systemGeneratorId = generationGroup.systemGeneratorId();

			SystemGenerator systemGenerator = systemGeneratorRegistry.get(systemGeneratorId);
			if (systemGenerator == null) {
				LOGGER.error("System generator with id {} referenced in starry skies generation group {} was not found", generationGroup.systemGeneratorId(), generationGroupId);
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
				systemGenerator.addGenerationGroup(weightedSpheres, generationGroup.weight());
			}
		}
	}

	@SubscribeEvent
	public static void register(RegisterCommandsEvent event) {
		ClosestSphereCommand.register(event.getDispatcher(), event.getBuildContext());
		GenerateSphereCommand.register(event.getDispatcher(), event.getBuildContext());
	}

}
