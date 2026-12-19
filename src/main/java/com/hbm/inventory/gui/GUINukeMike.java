package com.hbm.inventory.gui;

import org.lwjgl.opengl.GL11;

import com.hbm.config.BombConfig;
import com.hbm.inventory.container.ContainerNukeMike;
import com.hbm.lib.RefStrings;
import com.hbm.tileentity.bomb.TileEntityNukeMike;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

public class GUINukeMike extends GuiInfoContainer {
	
	private static ResourceLocation texture = new ResourceLocation(RefStrings.MODID + ":textures/gui/weapon/ivyMikeSchematic.png");
	private TileEntityNukeMike testNuke;
	
	public GUINukeMike(InventoryPlayer invPlayer, TileEntityNukeMike tedf) {
		super(new ContainerNukeMike(invPlayer, tedf));
		testNuke = tedf;
		
		this.xSize = 176;
		this.ySize = 217;
	}
	
	@Override
	protected void drawGuiContainerForegroundLayer( int i, int j) {
		String name = this.testNuke.hasCustomInventoryName() ? this.testNuke.getInventoryName() : I18n.format(this.testNuke.getInventoryName());
		
		this.fontRenderer.drawString(name, this.xSize / 2 - this.fontRenderer.getStringWidth(name) / 2, 6, 4210752);
		this.fontRenderer.drawString(I18n.format("container.inventory"), 8, this.ySize - 96 + 2, 4210752);
	}
	
	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		String[] info = null;
		if(testNuke.isFullyReady())
			info = new String[] { "Nuke Radius: "+ BombConfig.mikeRadius + "m"};
		else if(testNuke.isTriggerReady() == 1)
			info = new String[] { "Nuke Radius: "+ BombConfig.manRadius + "m"};
		if(info != null)
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 4, guiTop + 13, 165, 60, mouseX, mouseY, info);
		super.renderHoveredToolTip(mouseX, mouseY);
	}
	
	@Override
	protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
		super.drawDefaultBackground();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		for(int i = 0; i <= 4; i++)
		{
			if(testNuke.isLensFilled(i)) switch(i)
			{
				case 0: drawTexturedModalRect(guiLeft + 24, guiTop + 43 , 209, 24, 23, 23); break;
				case 1: drawTexturedModalRect(guiLeft + 47, guiTop + 43 , 232, 24, 23, 23); break;
				case 3: drawTexturedModalRect(guiLeft + 24, guiTop + 20 , 209, 1, 23, 23); break;
				case 4: drawTexturedModalRect(guiLeft + 47, guiTop + 20 , 232, 1, 23, 23); break;
			}
		}

		if(testNuke.isUCDTFilled()) drawTexturedModalRect(guiLeft + 75, guiTop + 25, 176, 49, 80, 36);

		if(testNuke.isDTFilled()) drawTexturedModalRect(guiLeft + 79, guiTop + 30, 180, 87, 58, 26);

		if(testNuke.isDCUFilled()) drawTexturedModalRect(guiLeft + 140, guiTop + 30, 240, 88, 12, 26);

		if(testNuke.isFullyReady())
		{
			drawTexturedModalRect(guiLeft + 5, guiTop + 35, 177, 19, 16, 16);
		}
		else if(testNuke.isTriggerReady() == 1)
		{
			drawTexturedModalRect(guiLeft + 5, guiTop + 35, 177, 1, 16, 16);
		}
	}
}