package com.hbm.blocks.bomb;

import java.util.List;

import com.hbm.util.I18nUtil;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.BombConfig;
import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.bomb.TileEntityNukeFleija;

import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyInteger;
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
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.items.ItemStackHandler;

public class NukeFleija extends BlockNukeBase {

	public static final PropertyInteger FACING = PropertyInteger.create("facing", 2, 5);
	
	public NukeFleija(Material materialIn, String s) {
		super(materialIn);
		this.setTranslationKey(s);
		this.setRegistryName(s);
		this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, 2));
		this.setCreativeTab(MainRegistry.nukeTab);

		ModBlocks.ALL_BLOCKS.add(this);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new TileEntityNukeFleija();
	}

	@Override
	protected Item getBlockItem() {
		return Item.getItemFromBlock(ModBlocks.nuke_fleija);
	}

	@Override
	protected Class<? extends TileEntity> getTileEntityClass() {
		return TileEntityNukeFleija.class;
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
		int i = MathHelper.floor(placer.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
		if(i == 0) return this.getDefaultState().withProperty(FACING, 5);
		if(i == 1) return this.getDefaultState().withProperty(FACING, 3);
		if(i == 2) return this.getDefaultState().withProperty(FACING, 4);
		return this.getDefaultState().withProperty(FACING, 2);
	}
	
	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		if(world.isRemote)
		{
			return true;
		} else if(!player.isSneaking())
		{
			TileEntityNukeFleija entity = (TileEntityNukeFleija) world.getTileEntity(pos);
			if(entity != null)
			{
				player.openGui(MainRegistry.instance, ModBlocks.guiID_nuke_fleija, world, pos.getX(), pos.getY(), pos.getZ());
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
			TileEntityNukeFleija bomb = (TileEntityNukeFleija) world.getTileEntity(pos);

			if (bomb.isReady()) {
				bomb.clearSlots();
				world.setBlockToAir(pos);

				world.playSound(null, x, y, z, SoundEvents.ENTITY_GENERIC_EXPLODE, SoundCategory.BLOCKS, 1.0F, world.rand.nextFloat() * 0.1F + 0.9F);
				EntityNukeExplosionMK3 explosion = new EntityNukeExplosionMK3(world);
				explosion.posX = x;
				explosion.posY = y;
				explosion.posZ = z;
				if(!EntityNukeExplosionMK3.isJammed(world, explosion)){
					explosion.destructionRange = BombConfig.fleijaRadius;
					explosion.speed = BombConfig.blastSpeed;
					explosion.coefficient = 1.0F;
					explosion.waste = false;

					EntityCloudFleija cloud = new EntityCloudFleija(world, BombConfig.fleijaRadius, BombConfig.blastSpeed);
					cloud.posX = x;
					cloud.posY = y;
					cloud.posZ = z;

					world.spawnEntity(explosion);
					world.spawnEntity(cloud);
				}
			}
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
	public void explode(World world, BlockPos pos) {
		if (!world.isRemote)
			igniteTestBomb(world, pos.getX(), pos.getY(), pos.getZ());
	}
	
	@Override
	public int getMetaFromState(IBlockState state) {
		return state.getValue(FACING);
	}
	
	@Override
	public IBlockState getStateFromMeta(int meta) {
		if(meta >= 2 && meta <=5)
			return this.getDefaultState().withProperty(FACING, meta);
		return this.getDefaultState().withProperty(FACING, 2);
	}
	
	@Override
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, new IProperty[]{FACING});
	}

	@Override
	public void addInformation(ItemStack stack, World world, List<String> tooltip, ITooltipFlag advanced) {
		TileEntityNukeFleija probe = new TileEntityNukeFleija();
		ItemStackHandler inventory = readInventoryFromItem(stack, probe.inventory.getSlots());

		tooltip.add("§b[" + I18nUtil.resolveKey("trait.schrabbomb") + "]§r");
		tooltip.add(" §e" + I18nUtil.resolveKey("desc.radius", BombConfig.fleijaRadius) + "§r");
		if (inventory != null && probe.isReady(inventory))
			tooltip.add("§2[Is ready]§r");
	}
}