package com.hbm.tileentity.bomb;

import com.hbm.interfaces.INBTSavingDropState;
import com.hbm.items.ModItems;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public class TileEntityNukeFleija extends TileEntity implements INBTSavingDropState {

	public ItemStackHandler inventory = new ItemStackHandler(11){
		protected void onContentsChanged(int slot) {
			super.onContentsChanged(slot);
			markDirty();
		}
    };
	private String customName;
	private boolean destroyedByCreativePlayer;
	private boolean hasBeenCleared;

	public boolean isUseableByPlayer(EntityPlayer player) {
		if (world.getTileEntity(pos) != this) {
			return false;
		} else {
			return player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64;
		}
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		NBTTagCompound tag = inventory.serializeNBT();
		compound.setTag("inventory", tag);
		return super.writeToNBT(compound);
	}

	@Override
	public void readFromNBT(NBTTagCompound compound) {
		if (compound.hasKey("inventory"))
			inventory.deserializeNBT(compound.getCompoundTag("inventory"));
		super.readFromNBT(compound);
	}

	@Override
	public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
		return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
	}

	@Override
	public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
		return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY
				? CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(inventory)
				: super.getCapability(capability, facing);
	}

	public String getInventoryName() {
		return this.hasCustomInventoryName() ? this.customName : "container.nukeFleija";
	}

	public boolean hasCustomInventoryName() {
		return this.customName != null && !this.customName.isEmpty();
	}

	public void setCustomName(String name) {
		this.customName = name;
	}

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		return INFINITE_EXTENT_AABB;
	}

	public boolean isPIFilled(int slot) {
		return isPIFilled(slot, this.inventory);
	}

	public boolean isPIFilled(int slot, ItemStackHandler inventory) {
		return inventory.getStackInSlot(slot).getItem() == ModItems.fleija_igniter;
	}

	public boolean isPROPFilled(int slot) {
		return isPROPFilled(slot, this.inventory);
	}

	public boolean isPROPFilled(int slot, ItemStackHandler inventory) {
		return inventory.getStackInSlot(slot).getItem() == ModItems.fleija_propellant;
	}

	public boolean isU2CFilled(int slot) {
		return isU2CFilled(slot, this.inventory);
	}

	public boolean isU2CFilled(int slot, ItemStackHandler inventory) {
		return inventory.getStackInSlot(slot).getItem() == ModItems.fleija_core;
	}

	public boolean isReady() {
		return isReady(this.inventory);
	}

	public boolean isReady(ItemStackHandler inventory) {
        return isPIFilled(0, inventory)
                && isPROPFilled(1, inventory)
                && isPROPFilled(2, inventory) && isPROPFilled(3, inventory)
                && isU2CFilled(4, inventory) && isU2CFilled(5, inventory)
                && isU2CFilled(6, inventory) && isU2CFilled(7, inventory)
                && isU2CFilled(8, inventory) && isU2CFilled(9, inventory)
                && isPIFilled(10, inventory);
    }

	public void clearSlots() {
		for (int i = 0; i < inventory.getSlots(); i++) {
			inventory.setStackInSlot(i, ItemStack.EMPTY);
		}
		this.hasBeenCleared = true;
	}

	@Override
	public double getMaxRenderDistanceSquared() {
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