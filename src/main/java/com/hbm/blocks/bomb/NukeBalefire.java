package com.hbm.blocks.bomb;

import java.util.List;

import com.hbm.config.BombConfig;
import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.logic.EntityBalefire;
import com.hbm.util.I18nUtil;
import com.hbm.tileentity.bomb.TileEntityNukeBalefire;
import com.hbm.blocks.ModBlocks;
import com.hbm.main.MainRegistry;

import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.items.ItemStackHandler;

public class NukeBalefire extends BlockNukeBase {

    public static final PropertyDirection FACING = BlockHorizontal.FACING;

    public NukeBalefire(Material materialIn, String s) {
        super(materialIn);
        this.setTranslationKey(s);
        this.setRegistryName(s);
        ModBlocks.ALL_BLOCKS.add(this);
    }

    @Override
    public TileEntity createNewTileEntity(World worldIn, int meta) {
        return new TileEntityNukeBalefire();
    }

    @Override
    protected Item getBlockItem() {
        return Item.getItemFromBlock(ModBlocks.nuke_fstbmb);
    }

    @Override
    protected Class<? extends TileEntity> getTileEntityClass() {
        return TileEntityNukeBalefire.class;
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if(world.isRemote) {
            return true;
        } else if(!player.isSneaking()) {
            TileEntityNukeBalefire entity = (TileEntityNukeBalefire) world.getTileEntity(pos);
            if(entity != null)
            {
                player.openGui(MainRegistry.instance, ModBlocks.guiID_nuke_fstbmb, world, pos.getX(), pos.getY(), pos.getZ());
            }
            return true;
        } else {
            return false;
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
    public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
        if (!world.isRemote) {
            TileEntityNukeBalefire entity = (TileEntityNukeBalefire) world.getTileEntity(pos);

            if (world.getRedstonePowerFromNeighbors(pos) > 0) {
                if (entity.isReady()) {
                    entity.clearSlots();
                    world.setBlockToAir(pos);

                    igniteTestBomb(world, pos.getX(), pos.getY(), pos.getZ());
                }
            }
        }
    }

    @Override
    public void explode(World world, BlockPos pos) {
        if (!world.isRemote) {
            TileEntityNukeBalefire entity = (TileEntityNukeBalefire) world.getTileEntity(pos);

            if (entity.isReady()) {
                entity.clearSlots();
                world.setBlockToAir(pos);

                igniteTestBomb(world, pos.getX(), pos.getY(), pos.getZ());
            }
        }
    }

    public static boolean igniteTestBomb(World world, int x, int y, int z)
    {
        if (!world.isRemote) {
            EntityBalefire bf = new EntityBalefire(world);
            bf.posX = x + 0.5;
            bf.posY = y + 0.5;
            bf.posZ = z + 0.5;
            bf.destructionRange = BombConfig.fstbmbRadius;
            world.spawnEntity(bf);

            if(BombConfig.enableNukeClouds) {
                EntityNukeTorex.statFacBale(world, x + 0.5, y + 0.5, z + 0.5, BombConfig.fstbmbRadius);
            }
        }

        return false;
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    @Override
    public void addInformation(ItemStack stack, World player, List<String> tooltip, ITooltipFlag advanced) {
        TileEntityNukeBalefire probe = new TileEntityNukeBalefire();
        ItemStackHandler inventory = readInventoryFromItem(stack, probe.inventory.getSlots());

        tooltip.add("§a["+ I18nUtil.resolveKey("trait.balefirebomb")+"]"+"§r");
        tooltip.add(" §e"+I18nUtil.resolveKey("desc.radius", BombConfig.fstbmbRadius)+"§r");
        if (inventory != null && probe.isReady(inventory))
            tooltip.add("§2[Is ready]§r");
    }
}