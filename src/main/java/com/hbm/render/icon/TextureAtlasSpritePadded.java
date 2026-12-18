package com.hbm.render.icon;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.compress.utils.IOUtils;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.function.Function;

@SideOnly(Side.CLIENT)
public class TextureAtlasSpritePadded extends TextureAtlasSprite {
    private final String sourcePath;

    public TextureAtlasSpritePadded(String spriteName, String sourcePath) {
        super(spriteName);
        this.sourcePath = sourcePath;
    }

    public static int paddedSize(int width, int height) {
        int mipLevels = Minecraft.getMinecraft().getTextureMapBlocks().getMipmapLevels();
        int requiredMultiple = mipLevels <= 0 ? 1 : 1 << mipLevels;
        int size = Math.max(width, height);
        int remainder = size % requiredMultiple;
        return remainder == 0 ? size : size + requiredMultiple - remainder;
    }

    @Override
    public boolean hasCustomLoader(IResourceManager manager, ResourceLocation location) {
        return true;
    }

    @Override
    public boolean load(IResourceManager manager, ResourceLocation location, Function<ResourceLocation, TextureAtlasSprite> textureGetter) {
        ResourceLocation sourceLocation = new ResourceLocation(location.getNamespace(), sourcePath);
        IResource resource = null;

        try {
            resource = manager.getResource(sourceLocation);
            if (resource.getMetadata("animation") != null) {
                throw new IOException("Animated padded atlas sprites are unsupported: " + sourceLocation);
            }

            BufferedImage image = TextureUtil.readBufferedImage(resource.getInputStream());
            if (image == null) {
                throw new IOException("Failed to decode texture: " + sourceLocation);
            }

            int sourceWidth = image.getWidth();
            int sourceHeight = image.getHeight();
            int size = paddedSize(sourceWidth, sourceHeight);

            this.width = size;
            this.height = size;

            int[][] frameData = new int[Minecraft.getMinecraft().getTextureMapBlocks().getMipmapLevels() + 1][];
            frameData[0] = new int[size * size];

            for (int y = 0; y < size; y++) {
                int sourceY = Math.min(y, sourceHeight - 1);
                for (int x = 0; x < size; x++) {
                    int sourceX = Math.min(x, sourceWidth - 1);
                    frameData[0][y * size + x] = image.getRGB(sourceX, sourceY);
                }
            }

            this.framesTextureData.add(frameData);
        } catch (RuntimeException | IOException e) {
            FMLClientHandler.instance().trackBrokenTexture(sourceLocation, e.getMessage());
            return true;
        } finally {
            IOUtils.closeQuietly(resource);
        }
        return false;
    }
}