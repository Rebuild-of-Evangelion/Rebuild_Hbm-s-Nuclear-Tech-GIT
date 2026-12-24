package com.hbm.blocks.bomb;

import com.hbm.config.GeneralConfig;
import com.hbm.interfaces.INBTSavingDropState;
import com.hbm.lib.InventoryHelper;
import com.hbm.interfaces.IBomb;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.common.util.Constants;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;

public abstract class BlockNukeBase extends BlockContainer implements IBomb {

    public BlockNukeBase(Material materialIn) {
        super(materialIn);
    }

    protected abstract Item getBlockItem();
    protected abstract Class<? extends TileEntity> getTileEntityClass();

    protected void onNonNBTSavingBreak(World world, BlockPos pos, TileEntity te) {
        InventoryHelper.dropInventoryItems(world, pos, te);
    }

    @Override
    public void dropBlockAsItemWithChance(World world, BlockPos pos, IBlockState state, float chance, int fortune) {
    }

    @Override
    public void onBlockHarvested(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        if (!world.isRemote) {
            TileEntity te = world.getTileEntity(pos);

            if (te instanceof INBTSavingDropState && getTileEntityClass().isInstance(te)) {
                ((INBTSavingDropState) te).setDestroyedByCreativePlayer(player.capabilities.isCreativeMode);
            }
        }
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        if (!world.isRemote) {
            TileEntity te = world.getTileEntity(pos);

            if (te instanceof INBTSavingDropState dropState && getTileEntityClass().isInstance(te)) {
                if (!dropState.isCleared()) {
                    boolean creativeBreak = dropState.isDestroyedByCreativePlayer();

                    if (GeneralConfig.enableBlockItemNBTSaving) {
                        if (dropState.shouldDrop()) {
                            NBTTagCompound tileData = new NBTTagCompound();
                            te.writeToNBT(tileData);
                            boolean hasItems = tileData.hasKey("inventory")
                                    && tileData.getCompoundTag("inventory").hasKey("Items")
                                    && tileData.getCompoundTag("inventory").getTagList("Items", Constants.NBT.TAG_COMPOUND).tagCount() > 0;

                            if (hasItems) {
                                ItemStack itemstack = new ItemStack(Item.getItemFromBlock(this));
                                NBTTagCompound nbttagcompound = new NBTTagCompound();
                                NBTTagCompound blockEntityTag = new NBTTagCompound();
                                NBTTagCompound inventoryTag = new NBTTagCompound();

                                NBTTagList items = tileData.getCompoundTag("inventory").getTagList("Items", Constants.NBT.TAG_COMPOUND).copy();
                                inventoryTag.setTag("Items", items);
                                blockEntityTag.setTag("inventory", inventoryTag);
                                nbttagcompound.setTag("BlockEntityTag", blockEntityTag);
                                itemstack.setTagCompound(nbttagcompound);

                                spawnAsEntity(world, pos, itemstack);
                            } else {
                                spawnAsEntity(world, pos, new ItemStack(Item.getItemFromBlock(this)));
                            }
                        }
                    } else {
                        onNonNBTSavingBreak(world, pos, te);
                        if (!creativeBreak) {
                            spawnAsEntity(world, pos, new ItemStack(Item.getItemFromBlock(this)));
                        }
                    }
                }
            }
        }
        super.breakBlock(world, pos, state);
    }

    @Nullable
    public ItemStackHandler readInventoryFromItem(ItemStack stack, int slots) {
        if (stack.hasTagCompound()) {
            NBTTagCompound beTag = stack.getTagCompound().getCompoundTag("BlockEntityTag");

            if (beTag.hasKey("inventory", Constants.NBT.TAG_COMPOUND)){
                NBTTagCompound invTag = beTag.getCompoundTag("inventory");
                ItemStackHandler inventory = new ItemStackHandler(slots);

                inventory.deserializeNBT(invTag);
                return inventory;
            }
        }
        return null;
    }
}