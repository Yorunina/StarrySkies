package de.dafuqs.starryskies.client.sky;

import com.mojang.blaze3d.vertex.PoseStack;
import de.dafuqs.starryskies.client.StarrySkiesClient;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * Dimension special effects for the starry overworld, rendering the custom skybox.
 */
public class StarrySkyEffects extends DimensionSpecialEffects {

	public StarrySkyEffects() {
		super(192.0F, true, DimensionSpecialEffects.SkyType.NORMAL, false, false);
	}

	@Override
	public Vec3 getBrightnessDependentFogColor(Vec3 fogColor, float brightness) {
		return fogColor;
	}

	@Override
	public boolean isFoggyAt(int x, int z) {
		return false;
	}

	@Override
	public boolean renderSky(ClientLevel level, int ticks, float partialTick, PoseStack poseStack, Camera camera, Matrix4f projectionMatrix, boolean isFoggy, Runnable setupFog) {
		if (StarrySkiesClient.SKYBOX != null) {
			StarrySkiesClient.SKYBOX.render(poseStack, projectionMatrix);
		}
		return true;
	}

}
