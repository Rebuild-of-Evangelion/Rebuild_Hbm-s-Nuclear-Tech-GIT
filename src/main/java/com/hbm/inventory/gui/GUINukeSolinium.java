package com.hbm.inventory.gui;

import org.lwjgl.opengl.GL11;

import com.hbm.inventory.container.ContainerNukeSolinium;
import com.hbm.lib.RefStrings;
import com.hbm.tileentity.bomb.TileEntityNukeSolinium;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.util.ResourceLocation;

public class GUINukeSolinium extends GuiContainer {
	
	private static ResourceLocation texture = new ResourceLocation(RefStrings.MODID + ":textures/gui/weapon/soliniumSchematic.png");
	private TileEntityNukeSolinium testNuke;
	
	public GUINukeSolinium(InventoryPlayer invPlayer, TileEntityNukeSolinium tedf) {
		super(new ContainerNukeSolinium(invPlayer, tedf));
		testNuke = tedf;
		
		this.xSize = 182;
		this.ySize = 228;
	}
	
	@Override
	protected void drawGuiContainerForegroundLayer( int i, int j) {
		String name = this.testNuke.hasCustomInventoryName() ? this.testNuke.getInventoryName() : I18n.format(this.testNuke.getInventoryName());
		
		this.fontRenderer.drawString(name, this.xSize / 2 - this.fontRenderer.getStringWidth(name) / 2, 6, 4210752);
	}
	
	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		super.drawScreen(mouseX, mouseY, partialTicks);
		super.renderHoveredToolTip(mouseX, mouseY);
	}
	
	@Override
	protected void drawGuiContainerBackgroundLayer(float p_146976_1_, int p_146976_2_, int p_146976_3_) {
		super.drawDefaultBackground();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);

		for(int i = 0; i <= 8; i++)
		{
			if(testNuke.isPIFilled(i)) switch(i)
			{
				case 0: drawTexturedModalRect(guiLeft + 26, guiTop + 90, 0, 228, 20, 14); break;
				case 3: drawTexturedModalRect(guiLeft + 96, guiTop + 90, 70, 228, 20, 14); break;
				case 5: drawTexturedModalRect(guiLeft + 26, guiTop + 104, 0, 242, 20, 14); break;
				case 8: drawTexturedModalRect(guiLeft + 96, guiTop + 104, 70, 242, 20, 14); break;
			}
			if(testNuke.isPROPFilled(i)) switch(i)
			{
				case 1: drawTexturedModalRect(guiLeft + 46, guiTop + 90, 20, 228, 16, 14); break;
				case 2: drawTexturedModalRect(guiLeft + 79, guiTop + 90, 53, 228, 17, 14); break;
				case 6: drawTexturedModalRect(guiLeft + 46, guiTop + 104, 20, 242, 16, 14); break;
				case 7: drawTexturedModalRect(guiLeft + 79, guiTop + 104, 53, 242, 17, 14); break;
			}
		}
		
		if(testNuke.isCoreFilled(4))
			drawTexturedModalRect(guiLeft + 65, guiTop + 98, 39, 236, 12, 12);
		
		if(testNuke.isReady())
			drawTexturedModalRect(guiLeft + 153, guiTop + 96, 182, 0, 16, 16);
	}
}