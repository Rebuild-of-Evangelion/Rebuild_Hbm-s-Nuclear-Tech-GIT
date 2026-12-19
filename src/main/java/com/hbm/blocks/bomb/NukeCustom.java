package com.hbm.blocks.bomb;

import java.util.List;

import com.hbm.util.I18nUtil;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.BombConfig;
import com.hbm.entity.effect.EntityCloudSolinium;
import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.grenade.EntityGrenadeZOMG;
import com.hbm.entity.logic.EntityBalefire;
import com.hbm.entity.logic.EntityNukeExplosionMK3;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.entity.projectile.EntityFallingNuke;
import com.hbm.explosion.ExplosionChaos;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.bomb.TileEntityNukeCustom;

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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.items.ItemStackHandler;

public class NukeCustom extends BlockNukeBase {

	public static final PropertyDirection FACING = BlockHorizontal.FACING;

	public NukeCustom(Material materialIn, String s) {
		super(materialIn);
		this.setTranslationKey(s);
		this.setRegistryName(s);

		ModBlocks.ALL_BLOCKS.add(this);
	}

	@Override
	public TileEntity createNewTileEntity(World worldIn, int meta) {
		return new TileEntityNukeCustom();
	}

	@Override
	protected Item getBlockItem() {
		return Item.getItemFromBlock(ModBlocks.nuke_custom);
	}

	@Override
	protected Class<? extends TileEntity> getTileEntityClass() {
		return TileEntityNukeCustom.class;
	}

	@Override
	public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing facing, float hitX, float hitY, float hitZ, int meta, EntityLivingBase placer) {
		return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
	}

	@Override
	public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
		if (world.isRemote) {
			return true;

		} else if (!player.isSneaking()) {

			TileEntityNukeCustom entity = (TileEntityNukeCustom) world.getTileEntity(pos);

			if (entity != null) {
				player.openGui(MainRegistry.instance, ModBlocks.guiID_nuke_custom, world, pos.getX(), pos.getY(), pos.getZ());
			}
			return true;

		} else {
			return false;
		}
	}

	@Override
	public void neighborChanged(IBlockState state, World world, BlockPos pos, Block blockIn, BlockPos fromPos) {
		if (world.getRedstonePowerFromNeighbors(pos) > 0 && !world.isRemote) {
			TileEntityNukeCustom entity = (TileEntityNukeCustom) world.getTileEntity(pos);
			if(entity != null && (entity.tnt > 0 || entity.nuke > 0 || entity.hydro > 0 ||
				entity.bale > 0 || entity.schrab > 0 || entity.sol > 0 || entity.euph > 0)) {
				this.explode(world, pos);
			}
		}
	}

	public static void explodeCustom(World world, double xCoord, double yCoord, double zCoord, float tnt, float nuke, float hydro, float bale, float dirty, float schrab, float sol, float euph) {

		dirty = Math.min(dirty, BombConfig.maxCustomDirtyRadius);

		/// EUPHEMIUM ///
		if(euph > 0) {

			euph = Math.min(euph, BombConfig.maxCustomEuphLvl);
			EntityGrenadeZOMG zomg = new EntityGrenadeZOMG(world, xCoord, yCoord, zCoord);
			ExplosionChaos.zomg(world, xCoord, yCoord, zCoord, (int)(100 * euph), null, zomg);

		// SOLINIUM ///
		} else if(sol > 0) {

			sol += schrab / 2 + bale / 4 + hydro / 8 + nuke / 16 + tnt / 32;
			sol = Math.min(sol, BombConfig.maxCustomSolRadius);

			EntityNukeExplosionMK3 entity = new EntityNukeExplosionMK3(world);
			entity.setPosition(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5);
    		entity.destructionRange = (int) sol;
    		entity.speed = BombConfig.blastSpeed;
    		entity.coefficient = 1.0F;
    		entity.waste = false;
    		entity.extType = 1;
    		world.spawnEntity(entity);

    		EntityCloudSolinium cloud = new EntityCloudSolinium(world, (int)sol);
    		cloud.setPosition(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5);
    		world.spawnEntity(cloud);

		// SCHRABIDIUM ///
		} else if(schrab > 0) {

			schrab += bale / 2 + hydro / 4 + nuke / 8 + tnt / 16;
			schrab = Math.min(schrab, BombConfig.maxCustomSchrabRadius);

			EntityNukeExplosionMK3 entity = new EntityNukeExplosionMK3(world);
			entity.setPosition(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5);
    		entity.destructionRange = (int) schrab;
    		entity.speed = BombConfig.blastSpeed;
    		entity.coefficient = 1.0F;
    		entity.waste = false;
    		world.spawnEntity(entity);

    		EntityCloudFleija cloud = new EntityCloudFleija(world, (int)schrab);
    		cloud.setPosition(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5);
    		world.spawnEntity(cloud);

    	/// ANTIMATTER ///
		} else if(bale > 0) {

			bale += hydro / 2 + nuke / 4 + tnt / 8;
			bale = Math.min(bale, BombConfig.maxCustomBaleRadius);

			EntityBalefire bf = new EntityBalefire(world);
    		bf.setPosition(xCoord + 0.5, yCoord + 0.5, zCoord + 0.5);
			bf.destructionRange = (int) bale;
			world.spawnEntity(bf);
			if(BombConfig.enableNukeClouds) {
				EntityNukeTorex.statFacBale(world, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, bale);
			}

		/// HYDROGEN ///
		} else if(hydro > 0) {

			hydro += nuke / 2 + tnt / 4;
			hydro = Math.min(hydro, BombConfig.maxCustomHydroRadius);
			dirty *= 0.25F;

			world.spawnEntity(EntityNukeExplosionMK5.statFac(world, (int)hydro, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5).moreFallout((int)dirty));
			if(BombConfig.enableNukeClouds) {
				EntityNukeTorex.statFac(world, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, hydro);
			}

		/// NUCLEAR ///
		} else if(nuke > 0) {

			nuke += tnt / 2;
			nuke = Math.min(nuke, BombConfig.maxCustomNukeRadius);

			world.spawnEntity(EntityNukeExplosionMK5.statFac(world, (int)nuke, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5).moreFallout((int)dirty));
			if(BombConfig.enableNukeClouds) {
				EntityNukeTorex.statFac(world, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, nuke);
			}

		/// NON-NUCLEAR ///
		} else if(tnt >= 75) {

			tnt = Math.min(tnt, BombConfig.maxCustomTNTRadius);

			world.spawnEntity(EntityNukeExplosionMK5.statFacNoRad(world, (int)tnt, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5));
			if(BombConfig.enableNukeClouds) {
				EntityNukeTorex.statFac(world, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, tnt);
			}
		} else if(tnt > 0) {

			ExplosionLarge.explode(world, xCoord + 0.5, yCoord + 0.5, zCoord + 0.5, tnt, true, true, true);
		}
	}

	@Override
	public void explode(World world, BlockPos pos) {
		TileEntityNukeCustom entity = (TileEntityNukeCustom) world.getTileEntity(pos);

		if(entity != null && (entity.tnt > 0 || entity.nuke > 0 || entity.hydro > 0 ||
			entity.bale > 0 || entity.schrab > 0 || entity.sol > 0 || entity.euph > 0)) {
			if(!entity.isFalling(entity.inventory)) {
				this.isExploding = true;
				entity.clearSlots();
				world.setBlockToAir(pos);
				NukeCustom.explodeCustom(world, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, entity.tnt, entity.nuke, entity.hydro, entity.bale, entity.dirty, entity.schrab, entity.sol, entity.euph);
				this.isExploding = false;

			} else {
				this.isExploding = true;
				EntityFallingNuke bomb = new EntityFallingNuke(world, entity.tnt, entity.nuke, entity.hydro, entity.bale, entity.dirty, entity.schrab, entity.sol, entity.euph);
				bomb.getDataManager().set(EntityFallingNuke.FACING, world.getBlockState(pos).getValue(FACING));
				bomb.setPositionAndRotation(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
				entity.clearSlots();
				world.setBlockToAir(pos);
				world.spawnEntity(bomb);
				this.isExploding = false;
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
	protected BlockStateContainer createBlockState() {
		return new BlockStateContainer(this, new IProperty[] { FACING });
	}

	@Override
	public int getMetaFromState(IBlockState state) {
		return ((EnumFacing) state.getValue(FACING)).getIndex();
	}

	@Override
	public IBlockState getStateFromMeta(int meta) {
		EnumFacing enumfacing = EnumFacing.byIndex(meta);

		if(enumfacing.getAxis() == EnumFacing.Axis.Y) {
			enumfacing = EnumFacing.NORTH;
		}

		return this.getDefaultState().withProperty(FACING, enumfacing);
	}

	@Override
	public IBlockState withRotation(IBlockState state, Rotation rot) {
		return state.withProperty(FACING, rot.rotate((EnumFacing) state.getValue(FACING)));
	}

	@Override
	public IBlockState withMirror(IBlockState state, Mirror mirrorIn) {
		return state.withRotation(mirrorIn.toRotation((EnumFacing) state.getValue(FACING)));
	}

	@Override
	public void addInformation(ItemStack stack, World player, List<String> tooltip, ITooltipFlag advanced) {
		TileEntityNukeCustom probe = new TileEntityNukeCustom();
		ItemStackHandler inventory = readInventoryFromItem(stack, probe.inventory.getSlots());
		List<Object> stats = null;
		boolean isFalling = false;
		if (inventory != null) {
			stats = probe.refreshDetonationStats(inventory);
			if (probe.isFalling(inventory)) isFalling = true;
		}

		tooltip.add("§d["+ I18nUtil.resolveKey("trait.modularbomb")+"]§r");
		if (stats != null) {
			String modeName = (String) stats.get(0);
			float radius = (float) stats.get(1);
			float dirty = stats.size() > 2 ? (float) stats.get(2) : 0F;

			if (isFalling) tooltip.add("[Is falling]");
            switch (modeName) {
                case "Anti Mass" -> {
                    // Pink text: Anti Mass
                    tooltip.add("§d[Anti Mass]§r");
                    tooltip.add(" §e" + I18nUtil.resolveKey("desc.radius", (int) radius) + "§r");
                }
                case "Solinium" -> {
                    // Light blue text: Solinium
                    tooltip.add("§b[Solinium]§r");
                    tooltip.add(" §e" + I18nUtil.resolveKey("desc.radius", (int) radius) + "§r");
                }
                case "Schrabidium" -> {
                    // Cyan text: Schrabidium
                    tooltip.add("§3[Schrabidium]§r");
                    tooltip.add(" §e" + I18nUtil.resolveKey("desc.radius", (int) radius) + "§r");
                }
                case "Balefire" -> {
                    // Dark Green text: Balefire
                    tooltip.add("§2[Balefire]§r");
                    tooltip.add(" §e" + I18nUtil.resolveKey("desc.radius", (int) radius) + "§r");
                }
                case "Hydrogen" -> {
                    // Yellow text: Hydrogen
                    tooltip.add("§e[Hydrogen]§r");
                    tooltip.add(" §e" + I18nUtil.resolveKey("desc.radius", (int) radius) + "§r");
                    if (!BombConfig.disableNuclear) {
                        tooltip.add("§2[" + I18nUtil.resolveKey("trait.fallout") + "§r" + (dirty > 0F ? "§a(+Salted)§r" : "") + "§2]§r");
                        tooltip.add(" §e" + I18nUtil.resolveKey("desc.radius", (int) (radius * (1 + BombConfig.falloutRange / 100.0) + (dirty > 0F ? dirty * 0.25F : 0))) + "§r");
                    }
                }
                case "Nuclear" -> {
                    // Gold text: Nuclear
                    tooltip.add("§6[Nuclear]§r");
                    tooltip.add(" §e" + I18nUtil.resolveKey("desc.radius", (int) radius) + "§r");
                    if (!BombConfig.disableNuclear) {
                        tooltip.add("§2[" + I18nUtil.resolveKey("trait.fallout") + "§r" + (dirty > 0F ? "§a(+Salted)§r" : "") + "§2]§r");
                        tooltip.add(" §e" + I18nUtil.resolveKey("desc.radius", (int) (radius * (1 + BombConfig.falloutRange / 100.0) + (dirty > 0F ? dirty : 0))) + "§r");
                    }
                }
                case "TNT" -> {
                    if (radius >= 75) {
                        // Red text: TNT (>=75)
                        tooltip.add("§c[TNT]§r");
                        tooltip.add(" §e" + I18nUtil.resolveKey("desc.radius", (int) radius) + "§r");
                    } else {
                        // Green text: TNT (<75)
                        tooltip.add("§a[TNT]§r");
                        tooltip.add(" §e" + I18nUtil.resolveKey("desc.radius", (int) radius) + "§r");
                    }
                }
            }
		}
	}
}