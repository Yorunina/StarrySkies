package de.dafuqs.starryskies.client.sky;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import de.dafuqs.starryskies.client.StarrySkyBoxTextures;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * Renders a simple cube skybox with a different texture on each face.
 * Inspired by the vanilla end sky rendering (LevelRenderer#renderEndSky).
 */
public class StarrySkyBox {

	public final ResourceLocation[] TEXTURES;

	public StarrySkyBox() {
		// 与 render() 中的旋转顺序一一对应：0=底面, 1=北, 2=南, 3=顶面, 4=东, 5=西
		TEXTURES = new ResourceLocation[] {
				StarrySkyBoxTextures.INSTANCE.DOWN,
				StarrySkyBoxTextures.INSTANCE.NORTH,
				StarrySkyBoxTextures.INSTANCE.SOUTH,
				StarrySkyBoxTextures.INSTANCE.UP,
				StarrySkyBoxTextures.INSTANCE.EAST,
				StarrySkyBoxTextures.INSTANCE.WEST
		};
	}

	public void render(PoseStack poseStack, Matrix4f projectionMatrix) {
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.depthMask(false);
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);

		Tesselator tesselator = Tesselator.getInstance();
		BufferBuilder bufferBuilder = tesselator.getBuilder();

		for (int i = 0; i < 6; ++i) {
			poseStack.pushPose();
			if (i == 1) {
				poseStack.mulPose(Axis.XP.rotationDegrees(90.0F));
			} else if (i == 2) {
				poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
			} else if (i == 3) {
				poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
			} else if (i == 4) {
				poseStack.mulPose(Axis.ZP.rotationDegrees(90.0F));
			} else if (i == 5) {
				poseStack.mulPose(Axis.ZP.rotationDegrees(-90.0F));
			}

			RenderSystem.setShaderTexture(0, TEXTURES[i]);
			Matrix4f matrix4f = poseStack.last().pose();
			bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
			bufferBuilder.vertex(matrix4f, -100.0F, -100.0F, -100.0F).uv(0.0F, 0.0F).color(255, 255, 255, 255).endVertex();
			bufferBuilder.vertex(matrix4f, -100.0F, -100.0F, 100.0F).uv(0.0F, 1.0F).color(255, 255, 255, 255).endVertex();
			bufferBuilder.vertex(matrix4f, 100.0F, -100.0F, 100.0F).uv(1.0F, 1.0F).color(255, 255, 255, 255).endVertex();
			bufferBuilder.vertex(matrix4f, 100.0F, -100.0F, -100.0F).uv(1.0F, 0.0F).color(255, 255, 255, 255).endVertex();
			tesselator.end();
			poseStack.popPose();
		}

		RenderSystem.depthMask(true);
		RenderSystem.disableBlend();
	}

}
