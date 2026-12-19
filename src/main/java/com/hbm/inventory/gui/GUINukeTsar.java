package com.hbm.inventory.gui;

import org.lwjgl.opengl.GL11;

import com.hbm.config.BombConfig;
import com.hbm.inventory.container.ContainerNukeTsar;
import com.hbm.lib.RefStrings;
import com.hbm.tileentity.bomb.TileEntityNukeTsar;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

public class GUINukeTsar extends GuiInfoContainer {
	
	private static ResourceLocation textureTsar = new ResourceLocation(RefStrings.MODID + ":textures/gui/weapon/tsarBombaSchematic.png");
	private static final ResourceLocation textureMike = new ResourceLocation(RefStrings.MODID + ":textures/gui/weapon/ivyMikeSchematic.png");
	private TileEntityNukeTsar testNuke;
	
	public GUINukeTsar(InventoryPlayer invPlayer, TileEntityNukeTsar tedf) {
		super(new ContainerNukeTsar(invPlayer, tedf));
		testNuke = tedf;

		this.xSize = 256;
		this.ySize = 241;
	}
	
	@Override
	protected void drawGuiContainerForegroundLayer( int i, int j) {
		String name = this.testNuke.hasCustomInventoryName() ? this.testNuke.getInventoryName() : I18n.format(this.testNuke.getInventoryName());
		
		this.fontRenderer.drawString(name, this.xSize / 2 - this.fontRenderer.getStringWidth(name) / 2, 6, 4210752);
	}
	
	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		String[] info = null;
		if(testNuke.isFullyReady())
			info = new String[] { "Nuke Radius: "+ (int) BombConfig.tsarRadius + "m"};
		else if(testNuke.isFusionReady())
			info = new String[] { "Nuke Radius: "+ (int) BombConfig.tsarRadius / 2 + "m"};
		else if(testNuke.isTriggerReady() == 1)
			info = new String[] { "Nuke Radius: "+ (int) (BombConfig.manRadius * 1.25) + "m"};
		else if(testNuke.isTriggerReady() == 0)
			info = new String[] { "Nuke Radius: "+ (int) BombConfig.manRadius + "m"};
		if(info != null)
			this.drawCustomInfoStat(mouseX, mouseY, guiLeft + 5, guiTop + 5, 246, 94, mouseX, mouseY, info);
		super.renderHoveredToolTip(mouseX, mouseY);
	}
	
	@Override
	protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
		super.drawDefaultBackground();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(textureTsar);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		Minecraft.getMinecraft().getTextureManager().bindTexture(textureMike);

		for(int i = 0; i <= 11; i++)
		{
			if(testNuke.isLensFilled(i)) switch(i)
			{
				case 0: drawTexturedModalRect(guiLeft + 17, guiTop + 52, 209, 24, 23, 23); break;
				case 1: drawTexturedModalRect(guiLeft + 40, guiTop + 52, 232, 24, 23, 23); break;
				case 3: drawTexturedModalRect(guiLeft + 17, guiTop + 29, 209, 1, 23, 23); break;
				case 4: drawTexturedModalRect(guiLeft + 40, guiTop + 29, 232, 1, 23, 23); break;
				case 7: drawTexturedModalRect(guiLeft + 147, guiTop + 52, 209, 24, 23, 23); break;
				case 8: drawTexturedModalRect(guiLeft + 170, guiTop + 52, 232, 24, 23, 23); break;
				case 10: drawTexturedModalRect(guiLeft + 147, guiTop + 29, 209, 1, 23, 23); break;
				case 11: drawTexturedModalRect(guiLeft + 170, guiTop + 29, 232, 1, 23, 23); break;
			}
		}

		if(testNuke.isUCDTFilled()) drawTexturedModalRect(guiLeft + 65, guiTop + 34, 176, 133, 80, 36);

		if(testNuke.isDTFilled()) drawTexturedModalRect(guiLeft + 69, guiTop + 39, 180, 87, 58, 26);

		if(testNuke.isFullyReady())
		{
			drawTexturedModalRect(guiLeft + 219, guiTop + 44, 213, 115, 16, 16);
		}
		else if(testNuke.isFusionReady()){
			drawTexturedModalRect(guiLeft + 219, guiTop + 44, 195, 115, 16, 16);
		}
		else if(testNuke.isTriggerReady() == 1)
		{
			drawTexturedModalRect(guiLeft + 219, guiTop + 44, 177, 115, 16, 16);
		}
		else if(testNuke.isTriggerReady() == 0)
		{
			drawTexturedModalRect(guiLeft + 219, guiTop + 44, 177, 1, 16, 16);
		}
	}
}