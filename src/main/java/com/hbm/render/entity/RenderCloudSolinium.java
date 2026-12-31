package com.hbm.render.entity;

import com.hbm.main.ResourceManager;
import org.lwjgl.opengl.GL11;

import com.hbm.entity.effect.EntityCloudSolinium;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.IRenderFactory;

public class RenderCloudSolinium extends Render<EntityCloudSolinium> {

	public static final IRenderFactory<EntityCloudSolinium> FACTORY = (RenderManager man) -> {return new RenderCloudSolinium(man);};

    public float scale = 0;
    public float ring = 0;

	protected RenderCloudSolinium(RenderManager renderManager) {
		super(renderManager);
		scale = 0;
	}
	
	@Override
	public void doRender(EntityCloudSolinium cloud, double x, double y, double z, float entityYaw, float partialTicks) {
		GL11.glPushMatrix();
		GL11.glTranslated(x, y, z);
        GlStateManager.disableLighting();
		GL11.glDisable(GL11.GL_LIGHTING);
        GlStateManager.disableCull();

		double r = cloud.getScale();
		double t = cloud.age + partialTicks;
		double processed = (t + 1.0D) * (cloud.getSpeed() + t / 2.0D);
		float s = (float) (r * Math.sqrt(Math.min(1.0D, processed / (4.0D * r * r))));
		GL11.glScalef(s, s, s);

		GlStateManager.disableTexture2D();
		GlStateManager.color(0F, 187 / 255F, 1F, 1F);
		ResourceManager.sphere.renderAll();
		GlStateManager.color(1F, 1F, 1F, 1F);
		GlStateManager.enableTexture2D();
		GlStateManager.enableLighting();
		GL11.glEnable(GL11.GL_LIGHTING);
		GlStateManager.enableCull();
        GL11.glPopMatrix();
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityCloudSolinium entity) {
		return null;
	}
}