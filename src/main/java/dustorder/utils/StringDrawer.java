package dustorder.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;

public class StringDrawer
{
	private static final double MAX_RENDER_DISTANCE = 256.0D;
	private static final float FONT_SIZE = 0.025F;

	public static void drawString(float partialTicks, BlockPos pos, float line, String[] texts, int[] colors)
	{
		Minecraft client = Minecraft.getMinecraft();
		if (client.player == null || client.gameSettings == null || client.getRenderViewEntity() == null)
		{
			return;
		}
		RenderManager renderManager = client.getRenderManager();
		if (renderManager == null || renderManager.options == null)
		{
			return;
		}

		double x = (double)pos.getX() + 0.5D;
		double y = (double)pos.getY() + 0.5D;
		double z = (double)pos.getZ() + 0.5D;
		if (client.player.getDistanceSq(x, y, z) > MAX_RENDER_DISTANCE * MAX_RENDER_DISTANCE)
		{
			return;
		}

		// 1.12.2 world vertices are relative to the interpolated view entity position (feet),
		// same convention as vanilla nameplates (renderManager.renderPos)
		Entity viewEntity = client.getRenderViewEntity();
		double camX = viewEntity.lastTickPosX + (viewEntity.posX - viewEntity.lastTickPosX) * (double)partialTicks;
		double camY = viewEntity.lastTickPosY + (viewEntity.posY - viewEntity.lastTickPosY) * (double)partialTicks;
		double camZ = viewEntity.lastTickPosZ + (viewEntity.posZ - viewEntity.lastTickPosZ) * (double)partialTicks;
		float dx = (float)(x - camX);
		float dy = (float)(y - camY);
		float dz = (float)(z - camZ);

		FontRenderer fontRenderer = client.fontRenderer;
		boolean thirdPersonFront = renderManager.options.thirdPersonView == 2;

		// same billboard transform as vanilla EntityRenderer.drawNameplate
		GlStateManager.pushMatrix();
		GlStateManager.translate(dx, dy, dz);
		GlStateManager.glNormal3f(0.0F, 1.0F, 0.0F);
		GlStateManager.rotate(-renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
		GlStateManager.rotate((float)(thirdPersonFront ? -1 : 1) * renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
		GlStateManager.scale(-FONT_SIZE, -FONT_SIZE, FONT_SIZE);

		GlStateManager.disableLighting();
		GlStateManager.depthMask(false);
		GlStateManager.disableDepth();  // visible through blocks
		GlStateManager.enableBlend();
		GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);  // SRC_ALPHA, ONE_MINUS_SRC_ALPHA, ONE, ZERO
		GlStateManager.enableTexture2D();

		float totalWidth = 0.0F;
		for (int i = 0; i < texts.length; i++)
		{
			totalWidth += (float)fontRenderer.getStringWidth(texts[i]);
		}

		float writtenWidth = 0.0F;
		for (int i = 0; i < texts.length; i++)
		{
			float renderX = -totalWidth * 0.5F + writtenWidth;
			float renderY = (float)fontRenderer.FONT_HEIGHT * (-0.5F + 1.25F * line);
			fontRenderer.drawString(texts[i], renderX, renderY, colors[i], false);
			writtenWidth += (float)fontRenderer.getStringWidth(texts[i]);
		}

		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		GlStateManager.enableLighting();
		GlStateManager.depthMask(true);
		GlStateManager.enableDepth();
		GlStateManager.disableBlend();
		GlStateManager.popMatrix();
	}
}
