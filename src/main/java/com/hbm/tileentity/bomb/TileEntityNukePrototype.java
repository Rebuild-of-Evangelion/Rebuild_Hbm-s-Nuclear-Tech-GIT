package com.hbm.tileentity.bomb;

import com.hbm.forgefluid.ModForgeFluids;
import com.hbm.interfaces.INBTSavingDropState;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemCell;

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

public class TileEntityNukePrototype extends TileEntity implements INBTSavingDropState {

	public ItemStackHandler inventory;
	private String customName;
	private boolean destroyedByCreativePlayer;
	private boolean hasBeenCleared;
	
	public TileEntityNukePrototype() {
		inventory = new ItemStackHandler(14){
			@Override
			protected void onContentsChanged(int slot) {
				markDirty();
				super.onContentsChanged(slot);
			}
		};
	}
	
	public String getInventoryName() {
		return this.hasCustomInventoryName() ? this.customName : "container.nukePrototype";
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

	public boolean isSTCFilled(int slot, ItemStackHandler inventory) {
		return ItemCell.isFullCell(inventory.getStackInSlot(slot), ModForgeFluids.SAS3);
	}

	public boolean isUQRFilled(int slot, ItemStackHandler inventory) {
		return inventory.getStackInSlot(slot).getItem() == ModItems.rod_quad_uranium;
	}

	public boolean isLQRFilled(int slot, ItemStackHandler inventory) {
		return inventory.getStackInSlot(slot).getItem() == ModItems.rod_quad_lead;
	}

	public boolean isN237QRFilled(int slot, ItemStackHandler inventory) {
		return inventory.getStackInSlot(slot).getItem() == ModItems.rod_quad_neptunium;
	}
	
	public boolean isReady() {
        return isReady(this.inventory);
    }

	public boolean isReady(ItemStackHandler inventory) {
		return isSTCFilled(0, inventory) && isSTCFilled(1, inventory) &&
				isUQRFilled(2, inventory) && isUQRFilled(3, inventory) &&
				isLQRFilled(4, inventory) && isLQRFilled(5, inventory) &&
				isN237QRFilled(6, inventory) && isN237QRFilled(7, inventory) &&
				isLQRFilled(8, inventory) && isLQRFilled(9, inventory) &&
				isUQRFilled(10, inventory) && isUQRFilled(11, inventory) &&
				isSTCFilled(12, inventory) && isSTCFilled(13, inventory);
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
	public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
		return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(capability, facing);
	}
	
	@Override
	public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
		return capability == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(inventory) :super.getCapability(capability, facing);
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