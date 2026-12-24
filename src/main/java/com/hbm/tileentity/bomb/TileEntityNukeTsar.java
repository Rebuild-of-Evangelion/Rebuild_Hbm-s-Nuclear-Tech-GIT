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
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.ItemStackHandler;

public class TileEntityNukeTsar extends TileEntity implements INBTSavingDropState {

	public ItemStackHandler inventory;
	private String customName;
	private boolean destroyedByCreativePlayer;
	private boolean hasBeenCleared;
	
	public TileEntityNukeTsar() {
		inventory = new ItemStackHandler(12){
			@Override
			protected void onContentsChanged(int slot) {
				markDirty();
				super.onContentsChanged(slot);
			}
		};
	}
	
	public String getInventoryName() {
		return this.hasCustomInventoryName() ? this.customName : "container.nukeTsar";
	}

	public boolean hasCustomInventoryName() {
		return this.customName != null && !this.customName.isEmpty();
	}
	
	public void setCustomName(String name) {
		this.customName = name;
	}
	
	public boolean isUseableByPlayer(EntityPlayer player) {
		if(world.getTileEntity(pos) != this)
		{
			return false;
		}else{
			return player.getDistanceSq(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <=64;
		}
	}
	
	@Override
	public void readFromNBT(NBTTagCompound compound) {
		if(compound.hasKey("inventory"))
			inventory.deserializeNBT(compound.getCompoundTag("inventory"));
		super.readFromNBT(compound);
	}
	
	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		compound.setTag("inventory", inventory.serializeNBT());
		return super.writeToNBT(compound);
	}

	public boolean isLensFilled(int slot){
		return isLensFilled(slot, this.inventory);
	}

	public boolean isLensFilled(int slot, ItemStackHandler inventory){
		return inventory.getStackInSlot(slot) != ItemStack.EMPTY && inventory.getStackInSlot(slot).getItem() == ModItems.man_explosive8;
	}

	public boolean isUCDTFilled(){
		return isUCDTFilled(this.inventory);
	}

	public boolean isUCDTFilled(ItemStackHandler inventory){
		return inventory.getStackInSlot(5).getItem() == ModItems.mike_core;
	}

	public boolean isDTFilled(){
		return isDTFilled(this.inventory);
	}

	public boolean isDTFilled(ItemStackHandler inventory){
		return inventory.getStackInSlot(6).getItem() == ModItems.mike_deut;
	}

	public byte isTriggerReady() {
		return isTriggerReady(this.inventory);
	}

	public byte isTriggerReady(ItemStackHandler inventory) {
		if((isLensFilled(0, inventory) && isLensFilled(1, inventory) &&
				inventory.getStackInSlot(2).getItem() == ModItems.man_core &&
				isLensFilled(3, inventory) && isLensFilled(4, inventory))
				&& (isLensFilled(7, inventory) && isLensFilled(8, inventory) &&
				(inventory.getStackInSlot(9).getItem() == ModItems.man_core) &&
				isLensFilled(10, inventory) && isLensFilled(11, inventory)))
		{
				return 1;
		}
		else if(inventory.getStackInSlot(2).getItem() == ModItems.man_core)
		{
			if(isLensFilled(0, inventory) && isLensFilled(1, inventory) && isLensFilled(3, inventory) && isLensFilled(4, inventory))
				return 0;
		}
		else if(inventory.getStackInSlot(9).getItem() == ModItems.man_core)
		{
			if(isLensFilled(7, inventory) && isLensFilled(8, inventory) && isLensFilled(10, inventory) && isLensFilled(11, inventory))
				return 0;
		}
		return -1;
	}

	public boolean isFusionReady() {
		return isFusionReady(this.inventory);
	}

	public boolean isFusionReady(ItemStackHandler inventory) {
		if(isTriggerReady(inventory) != -1) return isUCDTFilled(inventory) && isDTFilled(inventory);
		return false;
	}

	public boolean isFullyReady() {
		return isFullyReady(this.inventory);
	}

	public boolean isFullyReady(ItemStackHandler inventory) {
        return isTriggerReady(inventory) == 1 && isFusionReady(inventory);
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
	public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
		return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(inventory) : super.getCapability(capability, facing);
	}
	
	@Override
	public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
		return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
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