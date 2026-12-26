package com.hbm.explosion;

import com.hbm.blocks.generic.DecoBlockAlt;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos.MutableBlockPos;
import net.minecraft.world.World;

import java.util.Arrays;

public class ExplosionFleija
{
	public int posX;
	public int posY;
	public int posZ;
	public int radius;
	public int radius2;
	public World worldObj;
	private int n = 1;
	private int nlimit;
	private int shell;
	public int shellCursor;
	public int[] shellOffsets;
	public float explosionCoefficient = 1.0F;
	public float explosionCoefficient2 = 1.0F;
	
	public void saveToNbt(NBTTagCompound nbt, String name) {
		nbt.setInteger(name + "posX", posX);
		nbt.setInteger(name + "posY", posY);
		nbt.setInteger(name + "posZ", posZ);
		nbt.setInteger(name + "radius", radius);
		nbt.setInteger(name + "radius2", radius2);
		nbt.setInteger(name + "n", n);
		nbt.setInteger(name + "nlimit", nlimit);
		nbt.setInteger(name + "shell", shell);
		nbt.setFloat(name + "explosionCoefficient", explosionCoefficient);
		nbt.setFloat(name + "explosionCoefficient2", explosionCoefficient2);
	}
	
	public void readFromNbt(NBTTagCompound nbt, String name) {
		posX = nbt.getInteger(name + "posX");
		posY = nbt.getInteger(name + "posY");
		posZ = nbt.getInteger(name + "posZ");
		radius = nbt.getInteger(name + "radius");
		radius2 = nbt.getInteger(name + "radius2");
		n = nbt.getInteger(name + "n");
		nlimit = nbt.getInteger(name + "nlimit");
		shell = nbt.getInteger(name + "shell");
		explosionCoefficient = nbt.getFloat(name + "explosionCoefficient");
		explosionCoefficient2 = nbt.getFloat(name + "explosionCoefficient2");
	}
	
	public ExplosionFleija(int x, int y, int z, World world, int rad, float coefficient, float coefficient2)
	{
		this.posX = x;
		this.posY = y;
		this.posZ = z;
		
		this.worldObj = world;
		
		this.radius = rad;
		this.radius2 = this.radius * this.radius;

		this.explosionCoefficient = coefficient;
		this.explosionCoefficient2 = coefficient2;
		
		this.nlimit = this.radius2 * 4;
	}
	
	public boolean update()
	{
		int k = Math.max(1, (int)Math.ceil(Math.sqrt(this.n) / 2.0D));
		if(this.shell != k || this.shellOffsets == null) {
			this.shell = k;
			int lo = k == 1 ? -1 : (k - 1) * (k - 1);
			int hi = k * k;
			int[] buf = new int[3 * (int)(4 * Math.PI * k * k) + 48];
			int count = 0;
			for(int y = k; y >= -k; y--) {
				for(int x = -k; x <= k; x++) {
					int base = x * x + y * y;
					if(base > hi) continue;
					int zMax = (int)Math.sqrt(hi - base);
					int zMin = lo >= base ? (int)Math.sqrt(lo - base) + 1 : 0;
					for(int z = -zMax; z <= zMax; z++) {
						if(zMin > 0 && z > -zMin && z < zMin) continue;
						int xz2 = x * x + z * z;
						int d = this.radius2 - xz2;
						if(d <= 0) continue;
						int dist = (int)Math.sqrt(d);
						if(y > dist || y <= -dist) continue;
						if(count == buf.length) buf = Arrays.copyOf(buf, buf.length * 2);
						buf[count++] = x; buf[count++] = y; buf[count++] = z;
					}
				}
			}
			this.shellOffsets = Arrays.copyOf(buf, count);
			int prev = this.n - 1 - (4 * (k - 1) * (k - 1) + 1);
			this.shellCursor = prev < 0 ? 0 : (int)((long)(prev + 1) * (this.shellOffsets.length / 3) / (8 * k - 4));
		}
		int step = this.n - (4 * (k - 1) * (k - 1) + 1);
		int target = (int)((long)(step + 1) * (this.shellOffsets.length / 3) / (8 * k - 4));
		MutableBlockPos pos = new BlockPos.MutableBlockPos();
		while(this.shellCursor < target) {
			int i = this.shellCursor++ * 3;
			pos.setPos(this.posX + this.shellOffsets[i], this.posY + this.shellOffsets[i + 1], this.posZ + this.shellOffsets[i + 2]);
			if(!(this.worldObj.getBlockState(pos).getBlock().getExplosionResistance(null) > 2_000_000 && pos.getY() <= 0)
					&& !(this.worldObj.getBlockState(pos).getBlock() instanceof DecoBlockAlt)) {
				this.worldObj.removeTileEntity(pos);
				this.worldObj.setBlockToAir(pos);
			}
		}
		this.n++;
		return this.n > this.nlimit;
	}
}