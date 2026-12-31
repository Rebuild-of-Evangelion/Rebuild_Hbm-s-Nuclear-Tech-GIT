package com.hbm.inventory.container;

import com.hbm.tileentity.bomb.TileEntityNukeSolinium;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.items.SlotItemHandler;

public class ContainerNukeSolinium extends Container {

	private TileEntityNukeSolinium nukeSol;
	
	public ContainerNukeSolinium(InventoryPlayer invPlayer, TileEntityNukeSolinium tedf) {
		
		nukeSol = tedf;
		
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 0, 29, 17));
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 1, 56, 17));
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 2, 110, 17));
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 3, 137, 17));
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 4, 83, 35));
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 5, 29, 53));
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 6, 56, 53));
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 7, 110, 53));
		this.addSlotToContainer(new SlotItemHandler(tedf.inventory, 8, 137, 53));
		
		for(int i = 0; i < 3; i++)
		{
			for(int j = 0; j < 9; j++)
			{
				this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 11 + j * 18, 146 + i * 18));
			}
		}
		
		for(int i = 0; i < 9; i++)
		{
			this.addSlotToContainer(new Slot(invPlayer, i, 11 + i * 18, 204));
		}
	}
	
	@Override
    public ItemStack transferStackInSlot(EntityPlayer p_82846_1_, int par2)
    {
		ItemStack var3 = ItemStack.EMPTY;
		Slot var4 = (Slot) this.inventorySlots.get(par2);
		
		if (var4 != null && var4.getHasStack())
		{
			ItemStack var5 = var4.getStack();
			var3 = var5.copy();
			
            if (par2 <= 8) {
				if (!this.mergeItemStack(var5, 9, this.inventorySlots.size(), false))
				{
					return ItemStack.EMPTY;
				}
			} else if (!this.mergeItemStack(var5, 0, 9, false)){
				return ItemStack.EMPTY;
			}
            
			if (var5.isEmpty())
			{
				var4.putStack(ItemStack.EMPTY);
			}
			else
			{
				var4.onSlotChanged();
			}
		}
		
		return var3;
    }

	@Override
	public boolean canInteractWith(EntityPlayer player) {
		return nukeSol.isUseableByPlayer(player);
	}
}