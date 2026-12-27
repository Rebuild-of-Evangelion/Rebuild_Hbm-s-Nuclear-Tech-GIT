package com.hbm.entity.effect;

import com.hbm.config.CompatibilityConfig;

import net.minecraft.entity.Entity;
import net.minecraft.init.SoundEvents;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class EntityCloudFleijaRainbow extends Entity {

	public static final DataParameter<Integer> AGE = EntityDataManager.createKey(EntityCloudFleijaRainbow.class, DataSerializers.VARINT);
	public static final DataParameter<Integer> MAX_AGE = EntityDataManager.createKey(EntityCloudFleijaRainbow.class, DataSerializers.VARINT);
	public static final DataParameter<Integer> SCALE = EntityDataManager.createKey(EntityCloudFleijaRainbow.class, DataSerializers.VARINT);
	public static final DataParameter<Integer> SPEED = EntityDataManager.createKey(EntityCloudFleijaRainbow.class, DataSerializers.VARINT);
	public static final DataParameter<Boolean> IS_INITIALIZED = EntityDataManager.createKey(EntityCloudFleijaRainbow.class, DataSerializers.BOOLEAN);

	public int age;
	public int maxAge;
	public int scale;
	public int speed;
	public boolean isReloaded = false;
	public boolean isInitialized = false;

	public EntityCloudFleijaRainbow(World p_i1582_1_) {
		super(p_i1582_1_);
		this.setSize(1, 4);
		this.ignoreFrustumCheck = true;
		this.isImmuneToFire = true;
	}

	@Override
	protected void entityInit() {
		this.dataManager.register(AGE, 0);
		this.dataManager.register(MAX_AGE, 0);
		this.dataManager.register(SCALE, 0);
		this.dataManager.register(SPEED, 0);
		this.dataManager.register(IS_INITIALIZED, false);
	}

	@Override
	public void notifyDataManagerChange(DataParameter<?> key) {
		super.notifyDataManagerChange(key);
		if (key == AGE && this.world.isRemote) {
			if ((!this.dataManager.get(IS_INITIALIZED) && this.dataManager.get(AGE) == 0) || (!this.isReloaded && !this.isInitialized)) {
				this.age = this.dataManager.get(AGE);
				this.maxAge = this.dataManager.get(MAX_AGE);
				this.scale = this.dataManager.get(SCALE);
				this.speed = this.dataManager.get(SPEED);
				this.isInitialized = (!this.dataManager.get(IS_INITIALIZED) && this.dataManager.get(AGE) == 0) || this.dataManager.get(IS_INITIALIZED);
				this.isReloaded = !this.isReloaded && !this.isInitialized;
			}
		}
	}

    @Override
	@SideOnly(Side.CLIENT)
    public int getBrightnessForRender()
    {
        return 15728880;
    }

    @Override
	public float getBrightness()
    {
        return 1.0F;
    }

	public EntityCloudFleijaRainbow(World p_i1582_1_, int scale, int speed) {
		super(p_i1582_1_);
		this.setSize(20, 40);
		this.isImmuneToFire = true;
		this.setScale(scale, speed);
	}

    @Override
	public void onUpdate() {
		if(!CompatibilityConfig.isWarDim(world)){
			this.setDead();
			return;
		}
		this.age ++;
		this.dataManager.set(AGE, age);

		this.world.setLastLightningBolt(2);
		this.world.playSound(null, this.posX, this.posY, this.posZ, SoundEvents.ENTITY_LIGHTNING_THUNDER, SoundCategory.AMBIENT, 10000.0F, 0.8F + this.rand.nextFloat() * 0.2F);

		if(this.age == 1){
			this.isInitialized = true;
			this.dataManager.set(IS_INITIALIZED, true);
		} else if(this.age >= this.dataManager.get(MAX_AGE)){
			this.setDead();
		}
    }

	@Override
	protected void readEntityFromNBT(NBTTagCompound compound) {
		if (compound.hasKey("age")) {
			this.age = compound.getInteger("age");
			this.dataManager.set(AGE, this.age);
		}
		if (compound.hasKey("maxAge")) {
			this.maxAge = compound.getInteger("maxAge");
			this.dataManager.set(MAX_AGE, this.maxAge);
		}
		if (compound.hasKey("scale")) {
			this.scale = compound.getInteger("scale");
			this.dataManager.set(SCALE, this.scale);
		}
		if (compound.hasKey("speed")) {
			this.speed = compound.getInteger("speed");
			this.dataManager.set(SPEED, this.speed);
		}
		this.dataManager.set(IS_INITIALIZED, true);
	}

	@Override
	protected void writeEntityToNBT(NBTTagCompound compound) {
		compound.setInteger("age", this.dataManager.get(AGE));
		compound.setInteger("maxAge", this.dataManager.get(MAX_AGE));
		compound.setInteger("scale", this.dataManager.get(SCALE));
		compound.setInteger("speed", this.dataManager.get(SPEED));
	}

	public void setScale(int scale, int speed) {
		double s = 2.0D * speed - 1.0D;
		this.maxAge = (int) Math.ceil((-(2.0D * speed + 1.0D) + Math.sqrt(s * s + 32.0D * scale * scale)) / 2.0D);
		this.dataManager.set(MAX_AGE, this.maxAge);
		this.scale = scale;
		this.dataManager.set(SCALE, this.scale);
		this.speed = speed;
		this.dataManager.set(SPEED, this.speed);
	}

	public int getScale() {
		return this.dataManager.get(SCALE);
	}

	public int getSpeed() {
		return this.dataManager.get(SPEED);
	}
	
    @Override
	@SideOnly(Side.CLIENT)
    public boolean isInRangeToRenderDist(double distance)
    {
        return true;
    }
}