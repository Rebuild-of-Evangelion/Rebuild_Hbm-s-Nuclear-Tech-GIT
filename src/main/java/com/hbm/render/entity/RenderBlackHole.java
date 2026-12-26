package com.hbm.render.entity;

import com.hbm.entity.effect.EntityQuasar;
import com.hbm.main.ResourceManager;
import org.lwjgl.opengl.*;
import org.lwjgl.BufferUtils;

import com.hbm.config.GeneralConfig;
import com.hbm.entity.effect.EntityBlackHole;
import com.hbm.entity.effect.EntityRagingVortex;
import com.hbm.entity.effect.EntityVortex;
import com.hbm.lib.RefStrings;
import com.hbm.main.ClientProxy;
import com.hbm.main.MainRegistry;
import com.hbm.render.GLCompat;
import com.hbm.render.amlfrom1710.Vec3;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.GlStateManager.DestFactor;
import net.minecraft.client.renderer.GlStateManager.SourceFactor;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.IRenderFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.apache.commons.io.IOUtils;
import org.lwjgl.util.vector.Matrix4f;

public class RenderBlackHole extends Render<EntityBlackHole> {

	public static final IRenderFactory<EntityBlackHole> FACTORY = RenderBlackHole::new;

	public static ResourceLocation swirl = new ResourceLocation(RefStrings.MODID, "textures/entity/bhole.png");
	public static ResourceLocation disc = new ResourceLocation(RefStrings.MODID, "textures/entity/bholeDisc.png");

	public static ResourceLocation quasarDisc = new ResourceLocation(RefStrings.MODID, "textures/entity/bholeD.png");

	private static final int NOISE_TEXTURE_SIZE = 256;
	private static final float DEG_TO_RAD = (float) (Math.PI / 180.0D);
	private static final ResourceLocation BLACK_HOLE_SHADER = new ResourceLocation(RefStrings.MODID, "shaders/black_hole");

	private static int blackHoleShader = 0;
	private static int depthFrameBuffer = -1;
	private static int depthTexture = -1;
	private static int depthFbWidth = -1;
	private static int depthFbHeight = -1;
	private static DynamicTexture noiseTexture;
	private static DynamicTexture colorRampTexture;
	private static int sceneColorCopyFb = -1;
	private static int sceneColorCopyTex = -1;
	private static int sceneCopyWidth = -1;
	private static int sceneCopyHeight = -1;

	public static final Map<Integer, BHData> BH_DATA_MAP = new LinkedHashMap<>();
	private static final FloatBuffer MAT4_BUFFER = BufferUtils.createFloatBuffer(16);

	public static class BHData {
		public double x, y, z;
		public float size;
		public int type;
		public int entityId;
		public int ticksExisted;
		public float partialTicks;
		public double distSqr;
		public float tiltAngle;
	}

	protected RenderBlackHole(RenderManager renderManager){
		super(renderManager);
	}

	@Override
	public void doRender(EntityBlackHole entity, double x, double y, double z, float entityYaw, float partialTicks){
		if(!ClientProxy.renderingConstant) return;
		if(GeneralConfig.blackHoleGravitationalLensing){
			BHData data = new BHData();
			data.x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double) partialTicks;
			data.y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double) partialTicks;
			data.z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double) partialTicks;
			data.size = entity.getDataManager().get(EntityBlackHole.SIZE);
			data.entityId = entity.getEntityId();
			data.ticksExisted = entity.ticksExisted;
			data.partialTicks = partialTicks;
			data.tiltAngle = (entity.getEntityId() % 90 - 45) * DEG_TO_RAD;

			if(entity instanceof EntityVortex vor) {
				data.type = vor.getType();
			} else if(entity instanceof EntityRagingVortex) {
				data.type = 5;
			} else if(entity instanceof EntityQuasar) {
				data.type = 6;
			} else {
				data.type = 4;
			}
			BH_DATA_MAP.put(data.entityId, data);
			return;
		}

		int type;

		if(entity instanceof EntityVortex vor) {
			type = vor.getType();
		} else if(entity instanceof EntityRagingVortex) {
			type = 5;
		} else if(entity instanceof EntityQuasar) {
			type = 6;
		} else {
			type = 4;
		}
		doRender(type, entity.getEntityId(), entity.ticksExisted, entity.getDataManager().get(EntityBlackHole.SIZE), x, y, z, partialTicks);
	}

	public static void doRender(int type, int rand, int age, float size, double x, double y, double z, float partialTicks){
		GL11.glPushMatrix();
		GL11.glTranslatef((float)x, (float)y, (float)z);
		GlStateManager.disableLighting();
		GlStateManager.disableCull();

		GL11.glScalef(size, size, size);

		GlStateManager.disableTexture2D();
		GlStateManager.color(0F, 0F, 0F, 1F);
		ResourceManager.sphere.renderAll();
		GlStateManager.color(1F, 1F, 1F, 1F);
		GlStateManager.enableTexture2D();

		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);

		if(type == 4 || type == 6) {
			renderDisc(type, rand, age, partialTicks);
			renderJets(rand);

		} else if(type == 5) {
			renderSwirl(5, rand, age, partialTicks);
			renderJets(rand);

		} else {
			renderSwirl(type, rand, age, partialTicks);
		}

		GlStateManager.enableCull();
		GlStateManager.enableLighting();

		GL11.glPopMatrix();
	}

	public static ResourceLocation discTex(int type){
		return type == 6 ? quasarDisc : disc;
	}

	public static void renderDisc(int type, int rand, int age, float interp){

		float glow = 0.75F;

		Minecraft.getMinecraft().getTextureManager().bindTexture(discTex(type));

		GL11.glPushMatrix();
		GL11.glRotatef(rand % 90 - 45, 1, 0, 0);
		GL11.glRotatef(rand % 360, 0, 1, 0);
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		GlStateManager.enableBlend();
		GlStateManager.disableAlpha();
		GlStateManager.depthMask(false);
		GlStateManager.alphaFunc(GL11.GL_GEQUAL, 0.0F);
		GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);

		Tessellator tes = Tessellator.getInstance();
		BufferBuilder buf = tes.getBuffer();

		int count = 16;

		Vec3 vec = Vec3.createVectorHelper(1, 0, 0);

		float[] color = {0, 0, 0, 0};
		for(int k = 0; k < steps(); k++) {

			GL11.glPushMatrix();
			GL11.glRotatef((age + interp % 360) * -((float)Math.pow(k + 1, 1.25)), 0, 1, 0);
			GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
			double s = 3 - k * 0.175D;

			for(int j = 0; j < 2; j++) {

				buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
				for(int i = 0; i < count; i++) {

					if(j == 0){
						setColorFromIteration(type, k, 1F, color);
					} else {
						color[0] = 1;
						color[1] = 1;
						color[2] = 1;
						color[3] = glow;
					}
					buf.pos(vec.xCoord * s, 0, vec.zCoord * s).tex(0.5 + vec.xCoord * 0.25, 0.5 + vec.zCoord * 0.25).color(color[0], color[1], color[2], color[3]).endVertex();
					setColorFromIteration(type, k, 0F, color);
					buf.pos(vec.xCoord * s * 2, 0, vec.zCoord * s * 2).tex(0.5 + vec.xCoord * 0.5, 0.5 + vec.zCoord * 0.5).color(color[0], color[1], color[2], color[3]).endVertex();

					rotateY(vec, (float)(Math.PI * 2 / count));
					setColorFromIteration(type, k, 0F, color);
					buf.pos(vec.xCoord * s * 2, 0, vec.zCoord * s * 2).tex(0.5 + vec.xCoord * 0.5, 0.5 + vec.zCoord * 0.5).color(color[0], color[1], color[2], color[3]).endVertex();

					if(j == 0){
						setColorFromIteration(type, k, 1F, color);
					} else {
						color[0] = 1;
						color[1] = 1;
						color[2] = 1;
						color[3] = glow;
					}
					buf.pos(vec.xCoord * s, 0, vec.zCoord * s).tex(0.5 + vec.xCoord * 0.25, 0.5 + vec.zCoord * 0.25).color(color[0], color[1], color[2], color[3]).endVertex();
				}
				tes.draw();

				GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
			}

			GL11.glPopMatrix();
		}

		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.disableBlend();
		GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
		GlStateManager.depthMask(true);
		GlStateManager.enableAlpha();
		GL11.glPopMatrix();
	}

	public static int steps(){
		return 15;
	}

	public static void setColorFromIteration(int type, int iteration, float alpha, float[] col){

		if(type == 6) {
			float r = 1.0F;
			float g = (float) Math.pow(iteration / 15F, 2);
			float b = (float) Math.pow(iteration / 15F, 2);
			col[0] = r;
			col[1] = g;
			col[2] = b;
			col[3] = alpha;
			return;
		}

		if(iteration < 5) {
			float g = 0.125F + iteration * (1F / 10F);
			col[0] = 1;
			col[1] = g;
			col[2] = 0;
			col[3] = alpha;
			return;
		}

		if(iteration == 5) {
			col[0] = 1.0F;
			col[1] = 1.0F;
			col[2] = 1.0F;
			col[3] = alpha;
			return;
		}

		int i = iteration - 6;
		float r = 1.0F - i * (1F / 9F);
		float g = 1F - i * (1F / 9F);
		float b = i * (1F / 5F);
		col[0] = r;
		col[1] = g;
		col[2] = b;
		col[3] = alpha;
	}

	public static void renderSwirl(int type, int rand, int age, float interp){

		float glow = 0.75F;

		if(type == 6)
			glow = 0.25F;

		Minecraft.getMinecraft().getTextureManager().bindTexture(swirl);

		GL11.glPushMatrix();
		GL11.glRotatef(rand % 90 - 45, 1, 0, 0);
		GL11.glRotatef(rand % 360, 0, 1, 0);
		GL11.glRotatef((age + interp % 360) * -5, 0, 1, 0);
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		GlStateManager.enableBlend();
		GlStateManager.disableAlpha();
		GlStateManager.depthMask(false);
		GlStateManager.alphaFunc(GL11.GL_GEQUAL, 0.0F);
		GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);
		Vec3 vec = Vec3.createVectorHelper(1, 0, 0);

		Tessellator tes = Tessellator.getInstance();
		BufferBuilder buf = tes.getBuffer();

		double s = 3;
		int count = 16;

		float[] color = {0, 0, 0, 0};

		//swirl, inner part (solid)
		for(int j = 0; j < 2; j++) {
			buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
			for(int i = 0; i < count; i++) {
				color[0] = 0;
				color[1] = 0;
				color[2] = 0;
				color[3] = 1;
				buf.pos(vec.xCoord * 0.9, 0, vec.zCoord * 0.9).tex(0.5 + vec.xCoord * 0.25 / s * 0.9, 0.5 + vec.zCoord * 0.25 / s * 0.9).color(color[0], color[1], color[2], color[3]).endVertex();

				if(j == 0){
					setColorFull(type, color);
				} else {
					color[0] = 1;
					color[1] = 1;
					color[2] = 1;
					color[3] = glow;
				}

				buf.pos(vec.xCoord * s, 0, vec.zCoord * s).tex(0.5 + vec.xCoord * 0.25, 0.5 + vec.zCoord * 0.25).color(color[0], color[1], color[2], color[3]).endVertex();

				rotateY(vec, (float)(Math.PI * 2 / count));

				if(j == 0){
					setColorFull(type, color);
				} else {
					color[0] = 1;
					color[1] = 1;
					color[2] = 1;
					color[3] = glow;
				}

				buf.pos(vec.xCoord * s, 0, vec.zCoord * s).tex(0.5 + vec.xCoord * 0.25, 0.5 + vec.zCoord * 0.25).color(color[0], color[1], color[2], color[3]).endVertex();
				color[0] = 0;
				color[1] = 0;
				color[2] = 0;
				color[3] = 1;
				buf.pos(vec.xCoord * 0.9, 0, vec.zCoord * 0.9).tex(0.5 + vec.xCoord * 0.25 / s * 0.9, 0.5 + vec.zCoord * 0.25 / s * 0.9).color(color[0], color[1], color[2], color[3]).endVertex();
			}

			tes.draw();

			GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
		}

		GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA);

		//swirl, outer part (fade)
		for(int j = 0; j < 2; j++) {

			buf.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_TEX_COLOR);
			for(int i = 0; i < count; i++) {

				if(j == 0){
					setColorFull(type, color);
				}else {
					color[0] = 1;
					color[1] = 1;
					color[2] = 1;
					color[3] = glow;
				}
				buf.pos(vec.xCoord * s, 0, vec.zCoord * s).tex(0.5 + vec.xCoord * 0.25, 0.5 + vec.zCoord * 0.25).color(color[0], color[1], color[2], color[3]).endVertex();

				setColorNone(type, color);
				buf.pos(vec.xCoord * s * 2, 0, vec.zCoord * s * 2).tex(0.5 + vec.xCoord * 0.5, 0.5 + vec.zCoord * 0.5).color(color[0], color[1], color[2], color[3]).endVertex();

				rotateY(vec, (float)(Math.PI * 2 / count));
				setColorNone(type, color);
				buf.pos(vec.xCoord * s * 2, 0, vec.zCoord * s * 2).tex(0.5 + vec.xCoord * 0.5, 0.5 + vec.zCoord * 0.5).color(color[0], color[1], color[2], color[3]).endVertex();

				if(j == 0)
					setColorFull(type, color);
				else {
					color[0] = 1;
					color[1] = 1;
					color[2] = 1;
					color[3] = glow;
				}
				buf.pos(vec.xCoord * s, 0, vec.zCoord * s).tex(0.5 + vec.xCoord * 0.25, 0.5 + vec.zCoord * 0.25).color(color[0], color[1], color[2], color[3]).endVertex();
			}
			tes.draw();

			GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
		}

		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.disableBlend();
		GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
		GlStateManager.depthMask(true);
		GlStateManager.enableAlpha();

		GL11.glPopMatrix();
	}

	public static void renderJets(int rand){

		Tessellator tes = Tessellator.getInstance();
		BufferBuilder buf = tes.getBuffer();

		GL11.glPushMatrix();
		GL11.glRotatef(rand % 90 - 45, 1, 0, 0);
		GL11.glRotatef(rand % 360, 0, 1, 0);

		GlStateManager.disableAlpha();
		GlStateManager.depthMask(false);
		GlStateManager.alphaFunc(GL11.GL_GEQUAL, 0.0F);
		GlStateManager.enableBlend();
		GlStateManager.blendFunc(SourceFactor.SRC_ALPHA, DestFactor.ONE);
		GlStateManager.shadeModel(GL11.GL_SMOOTH);
		GlStateManager.disableTexture2D();

		for(int j = -1; j <= 1; j += 2) {
			buf.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);

			buf.pos(0, 0, 0).color(1, 1, 1, 0.35F).endVertex();

			Vec3 jet = Vec3.createVectorHelper(0.5, 0, 0);

			for(int i = 0; i <= 12; i++) {
				buf.pos(jet.xCoord, 10 * j, jet.zCoord).color(1.0F, 1.0F, 1.0F, 0.0F).endVertex();
				rotateY(jet, (float)(Math.PI / 6 * -j));
			}

			tes.draw();
		}
		GlStateManager.enableTexture2D();
		GlStateManager.shadeModel(GL11.GL_FLAT);
		GlStateManager.disableBlend();
		GlStateManager.alphaFunc(GL11.GL_GREATER, 0.1F);
		GlStateManager.depthMask(true);
		GlStateManager.enableAlpha();
		GL11.glPopMatrix();
	}

	public static void setColorFull(int type, float[] color){
		if(type == 4) {
			com.hbm.render.RenderHelper.unpackColor(0xFFB900, color);//blackhole
		} else if(type == 5) {
			com.hbm.render.RenderHelper.unpackColor(0xCB00FF, color);//quasar
		} else if(type == 3) {
			com.hbm.render.RenderHelper.unpackColor(0xFF5000, color);//super
		} else if(type == 1) {
			com.hbm.render.RenderHelper.unpackColor(0x0065FF, color);//resonant
		} else {
			com.hbm.render.RenderHelper.unpackColor(0xFF8469, color);//normal
		}
		color[3] = 1;
	}

	public static void setColorNone(int type, float[] color){
		if(type == 4) {
			com.hbm.render.RenderHelper.unpackColor(0xFFB900, color);//blackhole
		} else if(type == 5) {
			com.hbm.render.RenderHelper.unpackColor(0xCB00FF, color);//quasar
		} else if(type == 3) {
			com.hbm.render.RenderHelper.unpackColor(0xFF5000, color);//super
		} else if(type == 1) {
			com.hbm.render.RenderHelper.unpackColor(0x0065FF, color);//resonant
		} else {
			com.hbm.render.RenderHelper.unpackColor(0xFF8469, color);//normal
		}
		color[3] = 0;
	}

	public static void rotateY(Vec3 vec, float angle) {
		float cos = (float) Math.cos(angle);
		float sin = (float) Math.sin(angle);
		double x = vec.xCoord;
		double z = vec.zCoord;
		vec.xCoord = x * cos + z * sin;
		vec.zCoord = z * cos - x * sin;
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityBlackHole entity){
		return null;
	}

	public static void render(float partialTicks){
		if(!GeneralConfig.blackHoleGravitationalLensing || !Display.isVisible() || BH_DATA_MAP.isEmpty()){
			return;
		}

		Minecraft mc = Minecraft.getMinecraft();
		if(mc.world == null || mc.player == null) return;

		Entity viewer = mc.getRenderViewEntity();
		if(viewer == null) return;

		double vx = viewer.lastTickPosX + (viewer.posX - viewer.lastTickPosX) * (double) partialTicks;
		double vy = viewer.lastTickPosY + (viewer.posY - viewer.lastTickPosY) * (double) partialTicks;
		double vz = viewer.lastTickPosZ + (viewer.posZ - viewer.lastTickPosZ) * (double) partialTicks;

		loadBlackHoleShader();
		if(blackHoleShader == 0){
			BH_DATA_MAP.clear();
			return;
		}

		ensureDepthTexture(mc);
		ensureSceneColorCopy(mc);
		ensureDefaultTextures();

		List<BHData> sortedList = new ArrayList<>(BH_DATA_MAP.values());
		for(BHData data : sortedList){
			double dx = data.x - vx;
			double dy = data.y - vy;
			double dz = data.z - vz;
			data.distSqr = dx * dx + dy * dy + dz * dz;
		}
		sortedList.sort((a, b) -> Double.compare(b.distSqr, a.distSqr));

		// ---- Save GL state ----
		int prevActiveTex = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
		GlStateManager.setActiveTexture(GL13.GL_TEXTURE0);
		int prevTex0 = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		GlStateManager.setActiveTexture(GL13.GL_TEXTURE1);
		int prevTex1 = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		GlStateManager.setActiveTexture(GL13.GL_TEXTURE2);
		int prevTex2 = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		GlStateManager.setActiveTexture(GL13.GL_TEXTURE3);
		int prevTex3 = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);

		boolean prevBlend = GL11.glGetBoolean(GL11.GL_BLEND);
		int prevSrcBlend = GL11.glGetInteger(GL11.GL_BLEND_SRC);
		int prevDstBlend = GL11.glGetInteger(GL11.GL_BLEND_DST);
		boolean prevDepth = GL11.glGetBoolean(GL11.GL_DEPTH_TEST);
		boolean prevDepthMask = GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
		boolean prevCull = GL11.glGetBoolean(GL11.GL_CULL_FACE);
		boolean prevLighting = GL11.glGetBoolean(GL11.GL_LIGHTING);

		// Read matrices from GL state
		FloatBuffer modelViewBuf = BufferUtils.createFloatBuffer(16);
		GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, modelViewBuf);
		modelViewBuf.rewind();
		Matrix4f modelViewMatrix = new Matrix4f();
		modelViewMatrix.load(modelViewBuf);
		modelViewMatrix.m03 = 0;
		modelViewMatrix.m13 = 0;
		modelViewMatrix.m23 = 0;

		FloatBuffer projBuf = BufferUtils.createFloatBuffer(16);
		GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, projBuf);
		projBuf.rewind();
		Matrix4f projMatrix = new Matrix4f();
		projMatrix.load(projBuf);

		// ---- Set up rendering state ----
		GlStateManager.disableDepth();
		GlStateManager.depthMask(false);
		GlStateManager.disableCull();
		GlStateManager.enableTexture2D();
		GlStateManager.disableLighting();
		GlStateManager.colorMask(true, true, true, false);
		GlStateManager.enableBlend();
		GlStateManager.blendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

		GLCompat.useProgram(blackHoleShader);

		// Static textures: noise and color ramp
		GlStateManager.setActiveTexture(GL13.GL_TEXTURE2);
		GlStateManager.bindTexture(noiseTexture.getGlTextureId());
		GLCompat.uniform1i(GLCompat.getUniformLocation(blackHoleShader, "TextureSampler"), 2);

		GlStateManager.setActiveTexture(GL13.GL_TEXTURE3);
		GlStateManager.bindTexture(colorRampTexture.getGlTextureId());
		GLCompat.uniform1i(GLCompat.getUniformLocation(blackHoleShader, "ColorSampler"), 3);

		Matrix4f invProjMatrix = Matrix4f.invert(projMatrix, null);
		Matrix4f invViewMatrix = Matrix4f.invert(modelViewMatrix, null);
		float time = mc.world.getTotalWorldTime() + partialTicks;

		for(int iterIdx = 0; iterIdx < sortedList.size(); iterIdx++){
			BHData data = sortedList.get(iterIdx);
			copyDepthFromMain(mc);
			copyColorFromMain(mc);

			GlStateManager.setActiveTexture(GL13.GL_TEXTURE0);
			GlStateManager.bindTexture(sceneColorCopyTex);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
			GLCompat.uniform1i(GLCompat.getUniformLocation(blackHoleShader, "MainColorSampler"), 0);

			GlStateManager.setActiveTexture(GL13.GL_TEXTURE1);
			GlStateManager.bindTexture(depthTexture);
			GLCompat.uniform1i(GLCompat.getUniformLocation(blackHoleShader, "MainDepthSampler"), 1);

			// Common uniforms
			GLCompat.uniform2f(GLCompat.getUniformLocation(blackHoleShader, "screenSize"),
					(float) mc.displayWidth, (float) mc.displayHeight);
			uploadMatrix4("projectionMatrix", projMatrix);
			uploadMatrix4("modelViewMatrix", modelViewMatrix);
			uploadMatrix4("invProjectionMatrix", invProjMatrix);
			uploadMatrix4("invModelViewMatrix", invViewMatrix);
			GLCompat.uniform3f(GLCompat.getUniformLocation(blackHoleShader, "cameraPos"),
					(float) vx, (float) vy, (float) vz);
			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "time"), time);
			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "noiseTextureSize"), (float) NOISE_TEXTURE_SIZE);

			float bhSize = data.size * 6.0F;
			GLCompat.uniform3f(GLCompat.getUniformLocation(blackHoleShader, "entityPos"),
					(float) data.x, (float) data.y, (float) data.z);
			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "scale"), bhSize);
			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "maxRenderDistance"),
					(float) (mc.gameSettings.renderDistanceChunks * 16));

			float intensity;
			float accretionDiskDensity;
			float diskColorR, diskColorG, diskColorB;
			float diskOuterColorR, diskOuterColorG, diskOuterColorB;
			float diskInnerColorR, diskInnerColorG, diskInnerColorB;

			switch(data.type){
				case 1:
					intensity = 1.0F;
					accretionDiskDensity = 0.01F;
					diskColorR = 0.4F; diskColorG = 0.7F; diskColorB = 1.0F;
					diskOuterColorR = 0.7F; diskOuterColorG = 1.1F; diskOuterColorB = 1.5F;
					diskInnerColorR = 0.0F; diskInnerColorG = 0.3F; diskInnerColorB = 0.9F;
					break;
				case 2:
					intensity = 1.0F;
					accretionDiskDensity = 0.01F;
					diskColorR = 1.0F; diskColorG = 0.82F; diskColorB = 0.79F;
					diskOuterColorR = 1.0F; diskOuterColorG = 0.92F; diskOuterColorB = 0.85F;
					diskInnerColorR = 1.0F; diskInnerColorG = 0.68F; diskInnerColorB = 0.55F;
					break;
				case 3:
					intensity = 1.0F;
					accretionDiskDensity = 0.01F;
					diskColorR = 1.0F; diskColorG = 0.72F; diskColorB = 0.67F;
					diskOuterColorR = 1.0F; diskOuterColorG = 0.87F; diskOuterColorB = 0.75F;
					diskInnerColorR = 1.0F; diskInnerColorG = 0.6F; diskInnerColorB = 0.41F;
					break;
				case 4:
					intensity = 1.2F;
					accretionDiskDensity = 0.01F;
					diskColorR = 1.0F; diskColorG = 0.99F; diskColorB = 0.9F;
					diskOuterColorR = 2.0F; diskOuterColorG = 1.95F; diskOuterColorB = 1.68F;
					diskInnerColorR = 1.0F; diskInnerColorG = 0.88F; diskInnerColorB = 0.46F;
					break;
				case 5:
					intensity = 1.45F;
					accretionDiskDensity = 0.01F;
					diskColorR = 0.82F; diskColorG = 0.68F; diskColorB = 1.0F;
					diskOuterColorR = 1.55F; diskOuterColorG = 1.25F; diskOuterColorB = 2.0F;
					diskInnerColorR = 0.45F; diskInnerColorG = 0.18F; diskInnerColorB = 0.95F;
					break;
				case 6:
					intensity = 1.35F;
					accretionDiskDensity = 0.01F;
					diskColorR = 1.0F; diskColorG = 1.0F; diskColorB = 1.0F;
					diskOuterColorR = 1.8F; diskOuterColorG = 0.1F; diskOuterColorB = 0.05F;
					diskInnerColorR = 0.55F; diskInnerColorG = 0.1F; diskInnerColorB = 0.1F;
					break;
				default:
					intensity = 1.0F;
					accretionDiskDensity = 0.01F;
					diskColorR = 0.45F; diskColorG = 0.85F; diskColorB = 1.0F;
					diskOuterColorR = 0.85F; diskOuterColorG = 1.35F; diskOuterColorB = 1.6F;
					diskInnerColorR = 0.05F; diskInnerColorG = 0.45F; diskInnerColorB = 1.0F;
					break;
			}

			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "accretionDiskRadiusScale"), 1.0F);
			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "accretionDiskThicknessScale"), 1.0F);
			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "accretionDiskDensity"), accretionDiskDensity);
			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "tiltAngle"),
					data.tiltAngle);
			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "intensity"), intensity);
			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "renderQuality"), 1.0F);
			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "ditherStrength"), 2.0F);
			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "lensBoundarySoftness"), 0.6F);
			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "diskNoiseStrength"), 1.0F);
			GLCompat.uniform1f(GLCompat.getUniformLocation(blackHoleShader, "diskTextureStrength"), 0.35F);
			GLCompat.uniform3f(GLCompat.getUniformLocation(blackHoleShader, "accretionDiskColor"),
					diskColorR, diskColorG, diskColorB);
			GLCompat.uniform3f(GLCompat.getUniformLocation(blackHoleShader, "accretionDiskOuterColor"),
					diskOuterColorR, diskOuterColorG, diskOuterColorB);
			GLCompat.uniform3f(GLCompat.getUniformLocation(blackHoleShader, "accretionDiskInnerColor"),
					diskInnerColorR, diskInnerColorG, diskInnerColorB);

			Tessellator tessellator = Tessellator.getInstance();
			BufferBuilder bufferbuilder = tessellator.getBuffer();
			bufferbuilder.begin(GL11.GL_TRIANGLES, DefaultVertexFormats.POSITION);
			bufferbuilder.pos(-1, -1, 0).endVertex();
			bufferbuilder.pos(3, -1, 0).endVertex();
			bufferbuilder.pos(-1, 3, 0).endVertex();
			tessellator.draw();
		}

		// ---- Restore GL state ----
		GLCompat.useProgram(0);

		GlStateManager.setActiveTexture(GL13.GL_TEXTURE3);
		GlStateManager.bindTexture(prevTex3);
		GlStateManager.setActiveTexture(GL13.GL_TEXTURE2);
		GlStateManager.bindTexture(prevTex2);
		GlStateManager.setActiveTexture(GL13.GL_TEXTURE1);
		GlStateManager.bindTexture(prevTex1);
		GlStateManager.setActiveTexture(GL13.GL_TEXTURE0);
		GlStateManager.bindTexture(prevTex0);
		GlStateManager.setActiveTexture(prevActiveTex);

		GlStateManager.blendFunc(prevSrcBlend, prevDstBlend);
		if(!prevBlend) GlStateManager.disableBlend();
		if(prevDepth) GlStateManager.enableDepth(); else GlStateManager.disableDepth();
		GlStateManager.depthMask(prevDepthMask);
		if(prevCull) GlStateManager.enableCull(); else GlStateManager.disableCull();
		if(prevLighting) GlStateManager.enableLighting(); else GlStateManager.disableLighting();
		GlStateManager.colorMask(true, true, true, true);

		mc.getFramebuffer().bindFramebuffer(false);

		BH_DATA_MAP.clear();
	}

	private static void uploadMatrix4(String name, Matrix4f mat){
		mat.store(MAT4_BUFFER);
		MAT4_BUFFER.rewind();
		GLCompat.uniformMatrix4(GLCompat.getUniformLocation(blackHoleShader, name), false, MAT4_BUFFER);
	}

	private static void loadBlackHoleShader(){
		if(blackHoleShader != 0) return;

		int vertexShader = 0;
		int fragmentShader = 0;
		try {
			int program = GLCompat.createProgram();

			vertexShader = GLCompat.createShader(GLCompat.GL_VERTEX_SHADER);
			ByteBuffer vertSrc = readFileToBuf(new ResourceLocation(
					BLACK_HOLE_SHADER.getNamespace(), BLACK_HOLE_SHADER.getPath() + ".vert"));
			GLCompat.shaderSource(vertexShader, vertSrc);
			GLCompat.compileShader(vertexShader);
			if(GLCompat.getShaderi(vertexShader, GLCompat.GL_COMPILE_STATUS) == GL11.GL_FALSE){
				String log = GLCompat.getShaderInfoLog(vertexShader, GLCompat.GL_INFO_LOG_LENGTH);
				MainRegistry.logger.error("[BH] Vertex shader compile error: " + log);
				throw new RuntimeException("Error creating vertex shader: " + BLACK_HOLE_SHADER);
			}

			fragmentShader = GLCompat.createShader(GLCompat.GL_FRAGMENT_SHADER);
			ByteBuffer fragSrc = readFileToBuf(new ResourceLocation(
					BLACK_HOLE_SHADER.getNamespace(), BLACK_HOLE_SHADER.getPath() + ".frag"));
			GLCompat.shaderSource(fragmentShader, fragSrc);
			GLCompat.compileShader(fragmentShader);
			if(GLCompat.getShaderi(fragmentShader, GLCompat.GL_COMPILE_STATUS) == GL11.GL_FALSE){
				String log = GLCompat.getShaderInfoLog(fragmentShader, GLCompat.GL_INFO_LOG_LENGTH);
				MainRegistry.logger.error("[BH] Fragment shader compile error: " + log);
				throw new RuntimeException("Error creating fragment shader: " + BLACK_HOLE_SHADER);
			}

			GLCompat.attachShader(program, vertexShader);
			GLCompat.attachShader(program, fragmentShader);
			GLCompat.linkProgram(program);
			if(GLCompat.getProgrami(program, GLCompat.GL_LINK_STATUS) == GL11.GL_FALSE){
				String log = GLCompat.getProgramInfoLog(program, GLCompat.GL_INFO_LOG_LENGTH);
				MainRegistry.logger.error("[BH] Program link error: " + log);
				throw new RuntimeException("Error linking shader: " + BLACK_HOLE_SHADER);
			}

			GLCompat.deleteShader(vertexShader);
			GLCompat.deleteShader(fragmentShader);
			blackHoleShader = program;
		} catch(Exception x){
			GLCompat.deleteShader(vertexShader);
			GLCompat.deleteShader(fragmentShader);
			MainRegistry.logger.error("[BH] loadBlackHoleShader: EXCEPTION", x);
			x.printStackTrace();
		}
	}

	private static ByteBuffer readFileToBuf(ResourceLocation file) throws IOException {
		InputStream in = Minecraft.getMinecraft().getResourceManager().getResource(file).getInputStream();
		byte[] bytes = IOUtils.toByteArray(in);
		IOUtils.closeQuietly(in);
		ByteBuffer buf = BufferUtils.createByteBuffer(bytes.length);
		buf.put(bytes);
		buf.rewind();
		return buf;
	}

	private static void ensureDepthTexture(Minecraft mc){
		if(depthFrameBuffer == -1 || depthFbWidth != mc.displayWidth || depthFbHeight != mc.displayHeight){
			if(depthFrameBuffer != -1){
				GLCompat.deleteFramebuffers(depthFrameBuffer);
				GL11.glDeleteTextures(depthTexture);
			}
			depthFrameBuffer = GLCompat.genFramebuffers();
			GLCompat.bindFramebuffer(GLCompat.GL_FRAMEBUFFER, depthFrameBuffer);
			depthTexture = GL11.glGenTextures();
			GlStateManager.bindTexture(depthTexture);
			GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL14.GL_DEPTH_COMPONENT24,
					mc.displayWidth, mc.displayHeight, 0, GL11.GL_DEPTH_COMPONENT, GL11.GL_FLOAT, (FloatBuffer) null);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
			GLCompat.framebufferTexture2D(GLCompat.GL_FRAMEBUFFER, GLCompat.GL_DEPTH_ATTACHMENT,
					GL11.GL_TEXTURE_2D, depthTexture, 0);
			depthFbWidth = mc.displayWidth;
			depthFbHeight = mc.displayHeight;
		}
	}

	private static void copyDepthFromMain(Minecraft mc){
		GLCompat.bindFramebuffer(GLCompat.GL_READ_FRAMEBUFFER, mc.getFramebuffer().framebufferObject);
		GLCompat.bindFramebuffer(GLCompat.GL_DRAW_FRAMEBUFFER, depthFrameBuffer);
		GLCompat.blitFramebuffer(0, 0, mc.displayWidth, mc.displayHeight,
				0, 0, mc.displayWidth, mc.displayHeight,
				GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
		mc.getFramebuffer().bindFramebuffer(false);
	}

	private static void ensureSceneColorCopy(Minecraft mc){
		if(sceneColorCopyFb == -1 || sceneCopyWidth != mc.displayWidth || sceneCopyHeight != mc.displayHeight){
			if(sceneColorCopyFb != -1){
				GLCompat.deleteFramebuffers(sceneColorCopyFb);
				GL11.glDeleteTextures(sceneColorCopyTex);
			}
			sceneColorCopyFb = GLCompat.genFramebuffers();
			GLCompat.bindFramebuffer(GLCompat.GL_FRAMEBUFFER, sceneColorCopyFb);
			sceneColorCopyTex = GL11.glGenTextures();
			GlStateManager.bindTexture(sceneColorCopyTex);
			GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8,
					mc.displayWidth, mc.displayHeight, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
			GLCompat.framebufferTexture2D(GLCompat.GL_FRAMEBUFFER, GLCompat.GL_COLOR_ATTACHMENT0,
					GL11.GL_TEXTURE_2D, sceneColorCopyTex, 0);
			sceneCopyWidth = mc.displayWidth;
			sceneCopyHeight = mc.displayHeight;
		}
	}

	private static void copyColorFromMain(Minecraft mc){
		GLCompat.bindFramebuffer(GLCompat.GL_READ_FRAMEBUFFER, mc.getFramebuffer().framebufferObject);
		GLCompat.bindFramebuffer(GLCompat.GL_DRAW_FRAMEBUFFER, sceneColorCopyFb);
		GLCompat.blitFramebuffer(0, 0, mc.displayWidth, mc.displayHeight,
				0, 0, mc.displayWidth, mc.displayHeight,
				GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
		mc.getFramebuffer().bindFramebuffer(false);
	}


	private static void ensureDefaultTextures(){
		if(noiseTexture == null){
			noiseTexture = new DynamicTexture(NOISE_TEXTURE_SIZE, NOISE_TEXTURE_SIZE);
			int[] pixels = noiseTexture.getTextureData();
			Random random = new Random(0x48424D4C);
			for(int y = 0; y < NOISE_TEXTURE_SIZE; y++){
				for(int x = 0; x < NOISE_TEXTURE_SIZE; x++){
					int value = random.nextInt(256);
					pixels[y * NOISE_TEXTURE_SIZE + x] = (255 << 24) | (value << 16) | (value << 8) | value;
				}
			}
			noiseTexture.updateDynamicTexture();
			GlStateManager.bindTexture(noiseTexture.getGlTextureId());
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
		}
		if(colorRampTexture == null){
			colorRampTexture = new DynamicTexture(256, 256);
			int[] pixels = colorRampTexture.getTextureData();
			float ir = 1.7F, ig = 0.5F, ib = 0.1F;
			float or = 0.5F, og = 0.6F, ob = 1.0F;
			for(int y = 0; y < 256; y++){
				float radial = y / 255.0F;
				int r = clampByte(ir + (or - ir) * radial);
				int g = clampByte(ig + (og - ig) * radial);
				int b = clampByte(ib + (ob - ib) * radial);
				int packed = (255 << 24) | (b << 16) | (g << 8) | r;
				for(int x = 0; x < 256; x++){
					pixels[y * 256 + x] = packed;
				}
			}
			colorRampTexture.updateDynamicTexture();
			GlStateManager.bindTexture(colorRampTexture.getGlTextureId());
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
		}
	}

	private static int clampByte(float value){
		int v = Math.round(value * 255.0F);
		if(v < 0) return 0;
		if(v > 255) return 255;
		return v;
	}
}