package com.hbm.blocks.bomb;

import java.util.List;

import com.hbm.util.I18nUtil;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.BombConfig;
import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.bomb.TileEntityNukePrototype;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.items.ItemStackHandler;

public class NukePrototype extends BlockNukeBase {

	public static final PropertyDirection FACING = BlockHorizontal.FACING;
	
	public NukePrototype(Material materialIn, String s) {
		super(materialIn);
		this.setTranslationKey(s);
		this.setRegistryName(s);
		
		ModBlocks.ALL_BLOCKS.add(this);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new TileEntityNukePrototype();
	}

	@Override
	protected Item getBlockItem() {
		return Item.getItemFromBlock(ModBlocks.nuke_prototype);
	}

	@Override
	protected Class<? extends TileEntity> getTileEntityClass() {
		return TileEntityNukePrototype.class;
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
		return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
	}
	
	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		if(world.isRemote)
		{
			return true;
		} else if(!player.isSneaking() && player.getHeldItem(hand).getItem() == ModItems.igniter) {
			igniteTestBomb(world, pos.getX(), pos.getY(), pos.getZ());
			return true;
		} else if(!player.isSneaking())
		{
			TileEntityNukePrototype entity = (TileEntityNukePrototype) world.getTileEntity(pos);
			if(entity != null)
			{
				player.openGui(MainRegistry.instance, ModBlocks.guiID_nuke_prototype, world, pos.getX(), pos.getY(), pos.getZ());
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
	
	public void igniteTestBomb(World world, int x, int y, int z) {
		if (!world.isRemote) {
			BlockPos pos = new BlockPos(x, y, z);
			TileEntityNukePrototype bomb = (TileEntityNukePrototype) world.getTileEntity(pos);

			if (bomb.isReady()) {
				bomb.clearSlots();
				world.setBlockToAir(pos);

				world.playSound(null, x, y, z, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.BLOCKS, 1.0f, world.rand.nextFloat() * 0.1F + 0.9F);
				EntityNukeExplosionMK3 entity = new EntityNukeExplosionMK3(world);
				entity.posX = x;
				entity.posY = y;
				entity.posZ = z;
				if(!EntityNukeExplosionMK3.isJammed(world, entity)){
					entity.destructionRange = BombConfig.prototypeRadius;
					entity.speed = BombConfig.blastSpeed;
					entity.coefficient = 1.0F;
					entity.waste = false;

					EntityCloudFleija cloud = new EntityCloudFleija(world, BombConfig.prototypeRadius, BombConfig.blastSpeed);
					cloud.posX = x;
					cloud.posY = y;
					cloud.posZ = z;

					world.spawnEntity(entity);
					world.spawnEntity(cloud);
				}
			}
    	}
	}

	@Override
	public void explode(World world, BlockPos pos) {
		if (!world.isRemote)
			igniteTestBomb(world, pos.getX(), pos.getY(), pos.getZ());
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

	@Override
	public void addInformation(ItemStack stack, World player, List<String> tooltip, ITooltipFlag advanced) {
		TileEntityNukePrototype probe = new TileEntityNukePrototype();
		ItemStackHandler inventory = readInventoryFromItem(stack, probe.inventory.getSlots());

		tooltip.add("§b[" + I18nUtil.resolveKey("trait.schrabbomb") + "]§r");
		tooltip.add(" §e" + I18nUtil.resolveKey("desc.radius", BombConfig.prototypeRadius) + "§r");
		if (inventory != null && probe.isReady(inventory))
			tooltip.add("§2[Is ready]§r");
	}
}