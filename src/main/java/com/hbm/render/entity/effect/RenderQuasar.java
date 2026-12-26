package com.hbm.render.entity.effect;

import com.hbm.config.GeneralConfig;
import com.hbm.entity.effect.EntityQuasar;
import com.hbm.render.entity.RenderBlackHole;
import com.hbm.render.entity.RenderBlackHole.BHData;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.registry.IRenderFactory;

public class RenderQuasar extends Render<EntityQuasar> {

	public static final IRenderFactory<EntityQuasar> FACTORY = man -> new RenderQuasar(man);

	public RenderQuasar(RenderManager renderManager){
		super(renderManager);
	}

	@Override
	public void doRender(EntityQuasar entity, double x, double y, double z, float entityYaw, float partialTicks){
		if(GeneralConfig.blackHoleGravitationalLensing){
			BHData data = new BHData();
			data.x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * (double) partialTicks;
			data.y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * (double) partialTicks;
			data.z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * (double) partialTicks;
			data.size = entity.getDataManager().get(EntityQuasar.SIZE);
			data.entityId = entity.getEntityId();
			data.type = 6;
			data.ticksExisted = entity.ticksExisted;
			data.partialTicks = partialTicks;
			data.tiltAngle = (entity.getEntityId() % 90 - 45) * (float) (Math.PI / 180.0D);
			RenderBlackHole.BH_DATA_MAP.put(data.entityId, data);
			return;
		}
		RenderBlackHole.doRender(6, entity.getEntityId(), entity.ticksExisted,
				entity.getDataManager().get(EntityQuasar.SIZE), x, y, z, partialTicks);
	}

	@Override
	protected ResourceLocation getEntityTexture(EntityQuasar entity){
		return null;
	}
}