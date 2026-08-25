package de.dafuqs.starryskies.client;

import de.dafuqs.starryskies.StarrySkies;
import de.dafuqs.starryskies.client.sky.StarrySkyBox;
import de.dafuqs.starryskies.client.sky.StarrySkyEffects;
import de.dafuqs.starryskies.configs.StarrySkyConfig;
import de.dafuqs.starryskies.registries.StarryDimensionKeys;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterDimensionSpecialEffectsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = StarrySkies.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class StarrySkiesClient {

	public static StarrySkyBox SKYBOX;

	@SubscribeEvent
	public static void clientSetup(FMLClientSetupEvent event) {
		boolean rainbow = StarrySkyConfig.CONFIG.rainbowSkybox.get();
		StarrySkyBoxTextures.INSTANCE.set(
				rainbow ? "textures/skybox/rainbow_up.png" : "textures/skybox/light.png",
				rainbow ? "textures/skybox/rainbow_down.png" : "textures/skybox/darker.png",
				rainbow ? "textures/skybox/rainbow_hori.png" : "textures/skybox/hori.png",
				rainbow ? "textures/skybox/rainbow_hori.png" : "textures/skybox/hori.png",
				rainbow ? "textures/skybox/rainbow_hori.png" : "textures/skybox/hori.png",
				rainbow ? "textures/skybox/rainbow_hori.png" : "textures/skybox/hori.png"
		);
		SKYBOX = new StarrySkyBox();
	}

	@SubscribeEvent
	public static void registerDimensionEffects(RegisterDimensionSpecialEffectsEvent event) {
		event.register(StarryDimensionKeys.STARRY_SKIES_DIMENSION_ID, new StarrySkyEffects());
	}

}
