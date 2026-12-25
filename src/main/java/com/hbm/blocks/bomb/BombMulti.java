package com.hbm.blocks.bomb;

import com.hbm.blocks.ModBlocks;
import com.hbm.explosion.ExplosionChaos;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.explosion.ExplosionNukeGeneric;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.bomb.TileEntityBombMulti;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.*;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.items.ItemStackHandler;

import java.util.List;

public class BombMulti extends BlockNukeBase {

    public static final PropertyDirection FACING = BlockHorizontal.FACING;
    public static final AxisAlignedBB MULTI_BB = new AxisAlignedBB(0.0, 0.0, 0.0, 1.0, 0.5, 1.0);

    public final float explosionBaseValue = 8.0F;
    public float explosionValue = 0.0F;
    public int clusterCount = 0;
    public int fireRadius = 0;
    public int poisonRadius = 0;
    public int gasCloud = 0;

    public BombMulti(Material materialIn, String s) {
        super(materialIn);
        this.setTranslationKey(s);
        this.setRegistryName(s);

        ModBlocks.ALL_BLOCKS.add(this);
    }

    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityBombMulti();
    }

    @Override
    protected Item getBlockItem() {
        return Item.getItemFromBlock(ModBlocks.bomb_multi);
    }

    @Override
    protected Class<? extends TileEntity> getTileEntityClass() {
        return TileEntityBombMulti.class;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if(world.isRemote)
        {
            return true;
        } else if(!player.isSneaking())
        {
            TileEntityBombMulti entity = (TileEntityBombMulti) world.getTileEntity(pos);
            if(entity != null)
            {
                player.openGui(MainRegistry.instance, ModBlocks.guiID_bomb_multi, world, pos.getX(), pos.getY(), pos.getZ());
            }
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void neighborChanged(IBlockState state, World worldIn, BlockPos pos, Block blockIn, BlockPos fromPos) {
        if (!worldIn.isRemote && worldIn.getRedstonePowerFromNeighbors(pos) > 0)
            igniteTestBomb(worldIn, pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    public void igniteTestBomb(World world, int x, int y, int z)
    {
        BlockPos pos = new BlockPos(x, y, z);
        TileEntityBombMulti bomb = (TileEntityBombMulti) world.getTileEntity(pos);

        if (!world.isRemote)
        {
            if(bomb.isReady())
            {
                this.explosionValue = this.explosionBaseValue;
                switch(bomb.getEffectType(4))
                {
                    case 0:
                        this.explosionValue += 1.0F;
                        break;
                    case 1:
                        this.explosionValue += 4.0F;
                        break;
                    case 2:
                        this.clusterCount += 50;
                        break;
                    case 3:
                        this.fireRadius += 10;
                        break;
                    case 4:
                        this.poisonRadius += 15;
                        break;
                    case 5:
                        this.gasCloud += 50;
                }
                switch(bomb.getEffectType(5))
                {
                    case 0:
                        this.explosionValue += 1.0F;
                        break;
                    case 1:
                        this.explosionValue += 4.0F;
                        break;
                    case 2:
                        this.clusterCount += 50;
                        break;
                    case 3:
                        this.fireRadius += 10;
                        break;
                    case 4:
                        this.poisonRadius += 15;
                        break;
                    case 5:
                        this.gasCloud += 50;
                }
                bomb.clearSlots();
                world.setBlockToAir(pos);

                world.playSound(null, x, y, z, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.BLOCKS, 1.0f, world.rand.nextFloat() * 0.1F + 0.9F);
                ExplosionLarge.explode(world, x, y, z, explosionValue, true, true, true);
                if(this.clusterCount > 0)
                    ExplosionChaos.cluster(world, x, y, z, this.clusterCount, 0.5);

                if(this.fireRadius > 0)
                    ExplosionChaos.burn(world, pos, this.fireRadius);

                if(this.poisonRadius > 0)
                    ExplosionNukeGeneric.wasteNoSchrab(world, pos, this.poisonRadius);

                if(this.gasCloud > 0)
                    ExplosionChaos.spawnChlorine(world, x, y, z, this.gasCloud, (double) this.gasCloud / 50, 0);

                this.explosionValue = 0;
                this.clusterCount = 0;
                this.fireRadius = 0;
                this.poisonRadius = 0;
                this.gasCloud = 0;
            }
        }
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return MULTI_BB;
    }

    @Override
    public void explode(World world, BlockPos pos) {
        if (!world.isRemote)
            igniteTestBomb(world, pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public void addInformation(ItemStack stack, World world, List<String> tooltip, ITooltipFlag advanced) {
        TileEntityBombMulti probe = new TileEntityBombMulti();
        ItemStackHandler inventory = readInventoryFromItem(stack, probe.inventory.getSlots());

        if (inventory != null && probe.isReady(inventory)) {
            int type1 = probe.getEffectType(4, inventory);
            int type2 = probe.getEffectType(5, inventory);
            String toolTip = "";

            if (type1 == type2) {
                if (type1 == 0) {
                    toolTip = TextFormatting.GRAY + "[Gunpowder]";
                } else if (type1 == 1) {
                    toolTip = TextFormatting.RED + "[TNT]";
                } else if (type1 == 2) {
                    toolTip = TextFormatting.DARK_GRAY + "[Cluster]";
                } else if (type1 == 3) {
                    toolTip = TextFormatting.DARK_RED + "[Fire]";
                } else if (type1 == 4) {
                    toolTip = TextFormatting.GREEN + "[Poison]";
                } else if (type1 == 5) {
                    toolTip = TextFormatting.DARK_PURPLE + "[Gas]";
                }
            } else {
                String type1ToolTip = "";
                String type2ToolTip = "";

                if (type1 == 0) {
                    type1ToolTip = TextFormatting.GRAY + "[Gunpowder &";
                } else if (type1 == 1) {
                    type1ToolTip = TextFormatting.RED + "[TNT &";
                } else if (type1 == 2) {
                    type1ToolTip = TextFormatting.DARK_GRAY + "[Cluster &";
                } else if (type1 == 3) {
                    type1ToolTip = TextFormatting.DARK_RED + "[Fire &";
                } else if (type1 == 4) {
                    type1ToolTip = TextFormatting.GREEN + "[Poison &";
                } else if (type1 == 5) {
                    type1ToolTip = TextFormatting.DARK_PURPLE + "[Gas &";
                }

                if (type2 == 0) {
                    type2ToolTip = TextFormatting.GRAY + "& Gunpowder]";
                } else if (type2 == 1) {
                    type2ToolTip = TextFormatting.RED + "& TNT]";
                } else if (type2 == 2) {
                    type2ToolTip = TextFormatting.DARK_GRAY + "& Cluster]";
                } else if (type2 == 3) {
                    type2ToolTip = TextFormatting.DARK_RED + "& Fire]";
                } else if (type2 == 4) {
                    type2ToolTip = TextFormatting.GREEN + "& Poison]";
                } else if (type2 == 5) {
                    type2ToolTip = TextFormatting.DARK_PURPLE + "& Gas]";
                }
                toolTip = type1ToolTip + type2ToolTip;
            }
            tooltip.add(toolTip);
        }
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.ENTITYBLOCK_ANIMATED;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isBlockNormalCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isNormalCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isNormalCube(IBlockState state, IBlockAccess world, BlockPos pos) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, new IProperty[]{FACING});
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return ((EnumFacing)state.getValue(FACING)).getIndex();
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        EnumFacing enumfacing = EnumFacing.byIndex(meta);

        if (enumfacing.getAxis() == EnumFacing.Axis.Y)
        {
            enumfacing = EnumFacing.NORTH;
        }

        return this.getDefaultState().withProperty(FACING, enumfacing);
    }



    @Override
    public IBlockState withRotation(IBlockState state, Rotation rot) {
        return state.withProperty(FACING, rot.rotate((EnumFacing)state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirrorIn)
    {
        return state.withRotation(mirrorIn.toRotation((EnumFacing)state.getValue(FACING)));
    }
}