package com.hbm.tileentity.bomb;

import com.hbm.blocks.bomb.NukeBalefire;
import com.hbm.interfaces.INBTSavingDropState;
import com.hbm.items.ModItems;
import com.hbm.lib.HBMSoundHandler;
import com.hbm.tileentity.TileEntityMachineBase;

import api.hbm.energy.IBatteryItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ITickable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class TileEntityNukeBalefire extends TileEntityMachineBase implements ITickable, INBTSavingDropState {

	public boolean ready;
	public boolean started;
	public int timer;
	private boolean destroyedByCreativePlayer;
	private boolean hasBeenCleared;

	public TileEntityNukeBalefire() {
		super(2);
		timer = 18000;
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		started = compound.getBoolean("started");
		timer = compound.getInteger("timer");
		super.readFromNBT(compound);
	}

	@Override
	public @NotNull NBTTagCompound writeToNBT(NBTTagCompound compound) {
		compound.setBoolean("started", started);
		compound.setInteger("timer", timer);
		return super.writeToNBT(compound);
	}

	@Override
	public String getName() {
		return "container.nukeFstbmb";
	}

	@Override
	public void update() {
		if(!world.isRemote) {

			if(!isReady()) {
				started = false;
			}

			if(started) {
				timer--;

				if(timer % 20 == 0)
					world.playSound(null, pos.getX(), pos.getY(), pos.getZ(), HBMSoundHandler.fstbmbPing, SoundCategory.BLOCKS, 5.0F, 1.0F);
			}

			if(timer <= 0) {
				NukeBalefire.igniteTestBomb(world, pos.getX(), pos.getY(), pos.getZ());
			}

			NBTTagCompound data = new NBTTagCompound();
			data.setInteger("timer", timer);
			data.setBoolean("ready", isReady());
			data.setBoolean("started", started);
			networkPack(data, 250);
		}
	}

	public void handleButtonPacket(int value, int meta) {

		if(meta == 0 && isReady()) {
			world.playSound(null, pos.getX(), pos.getY(), pos.getZ(), HBMSoundHandler.fstbmbStart, SoundCategory.BLOCKS, 5.0F, 1.0F);
			started = true;
		}

		if(meta == 1)
			timer = value * 20;
	}

	@Override
	public void networkUnpack(NBTTagCompound data) {
		timer = data.getInteger("timer");
		started = data.getBoolean("started");
		ready = data.getBoolean("ready");
	}

	public boolean isEggFilled() {

		return isEggFilled(this.inventory);
	}

	public boolean isEggFilled(ItemStackHandler inventory) {

        return inventory.getStackInSlot(0).getItem() == ModItems.egg_balefire;
    }

	public byte isBatteryFilled() {

		return isBatteryFilled(this.inventory);
	}

	public byte isBatteryFilled(ItemStackHandler inventory) {

		if(inventory.getStackInSlot(1).getItem() == ModItems.battery_spark &&
				((IBatteryItem)ModItems.battery_spark).getCharge(inventory.getStackInSlot(1)) == ((IBatteryItem)ModItems.battery_spark).getMaxCharge(inventory.getStackInSlot(1)))
			return 0;

		if(inventory.getStackInSlot(1).getItem() == ModItems.battery_trixite &&
				((IBatteryItem)ModItems.battery_trixite).getCharge(inventory.getStackInSlot(1)) == ((IBatteryItem)ModItems.battery_trixite).getMaxCharge(inventory.getStackInSlot(1)))
			return 1;

		return -1;
	}

	public boolean isReady() {

		return isReady(this.inventory);
	}

	public boolean isReady(ItemStackHandler inventory) {

		return isEggFilled(inventory) && isBatteryFilled(inventory) != -1;
	}

	public String getMinutes() {

		String mins = "" + (timer / 1200);

		if(mins.length() == 1)
			mins = "0" + mins;

		return mins;
	}

	public String getSeconds() {

		String mins = "" + ((timer / 20) % 60);

		if(mins.length() == 1)
			mins = "0" + mins;

		return mins;
	}

	public void clearSlots() {

		for(int i = 0; i < inventory.getSlots(); i++)
		{
			inventory.setStackInSlot(i, ItemStack.EMPTY);
		}
		this.hasBeenCleared = true;
	}
	
	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		return TileEntity.INFINITE_EXTENT_AABB;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public double getMaxRenderDistanceSquared()
	{
		return 65536.0D;
	}

	@Override
	public void setDestroyedByCreativePlayer(boolean value) {
		this.destroyedByCreativePlayer = value;
	}

	@Override
	public boolean isDestroyedByCreativePlayer() {
		return this.destroyedByCreativePlayer;
	}

	@Override
	public boolean isCleared() {
		return this.hasBeenCleared;
	}

	@Override
	public boolean shouldDrop() {
		if (!this.destroyedByCreativePlayer) return true;
		for (int i = 0; i < this.inventory.getSlots(); i++) {
			if (!this.inventory.getStackInSlot(i).isEmpty()) return true;
		}
		return false;
	}
}