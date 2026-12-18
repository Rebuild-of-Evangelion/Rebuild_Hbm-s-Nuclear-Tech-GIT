package com.hbm.main.client.texture;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.icon.TextureAtlasSpritePadded;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.registry.IRegistry;
import org.apache.commons.lang3.tuple.Pair;

import javax.imageio.ImageIO;
import javax.vecmath.Matrix4f;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class BlockParticleSprites {
    private static final List<ParticleTexture> PARTICLE_TEXTURES = Arrays.asList(
            facingTexture(ModBlocks.bomb_multi, ResourceManager.bomb_multi_tex),
            normalTexture(ModBlocks.crane_splitter, ResourceManager.splitter_tex),
            variantTexture(ModBlocks.crashed_bomb, ResourceManager.dud_balefire_tex, "variant=bale"),
            variantTexture(ModBlocks.crashed_bomb, ResourceManager.dud_conventional_tex, "variant=n2"),
            variantTexture(ModBlocks.crashed_bomb, ResourceManager.dud_nuke_tex, "variant=nuke"),
            variantTexture(ModBlocks.crashed_bomb, ResourceManager.dud_salted_tex, "variant=salt"),
            normalTexture(ModBlocks.fraction_spacer, ResourceManager.fraction_spacer_tex),
            facingTexture(ModBlocks.geiger, ResourceManager.geiger_tex),
            normalTexture(ModBlocks.heater_electric, ResourceManager.heater_electric_tex),
            normalTexture(ModBlocks.heater_heatex, ResourceManager.heater_heatex_tex),
            normalTexture(ModBlocks.heater_oilburner, ResourceManager.heater_oilburner_tex),
            normalTexture(ModBlocks.machine_catalytic_cracker, ResourceManager.cracking_tower_tex),
            normalTexture(ModBlocks.machine_centrifuge, ResourceManager.centrifuge_new_tex),
            normalTexture(ModBlocks.machine_coker, ResourceManager.coker_tex),
            normalTexture(ModBlocks.machine_deuterium_tower, ResourceManager.deuterium_tower_tex),
            normalTexture(ModBlocks.machine_flare, ResourceManager.oilflare_tex),
            normalTexture(ModBlocks.machine_fracking_tower, ResourceManager.fracking_tower_tex),
            normalTexture(ModBlocks.machine_fraction_tower, ResourceManager.fraction_tower_tex),
            normalTexture(ModBlocks.machine_gascent, ResourceManager.centrifuge_gas_tex),
            normalTexture(ModBlocks.machine_hydrotreater, ResourceManager.hydrotreater_tex),
            normalTexture(ModBlocks.machine_refinery, ResourceManager.refinery_tex),
            normalTexture(ModBlocks.machine_silex, ResourceManager.silex_tex),
            normalTexture(ModBlocks.machine_solar_boiler, ResourceManager.solar_tex),
            normalTexture(ModBlocks.machine_storage_drum, ResourceManager.waste_drum_tex),
            normalTexture(ModBlocks.machine_tower_small, ResourceManager.tower_small_tex),
            normalTexture(ModBlocks.machine_tower_large, ResourceManager.tower_large_tex),
            normalTexture(ModBlocks.machine_vacuum_distill, ResourceManager.vacuum_distill_tex),
            normalTexture(ModBlocks.machine_well, ResourceManager.derrick_tex),
            normalTexture(ModBlocks.mine_ap, ResourceManager.mine_ap_grass_tex),
            normalTexture(ModBlocks.mine_fat, ResourceManager.mine_fat_tex),
            normalTexture(ModBlocks.mine_he, ResourceManager.mine_he_tex),
            normalTexture(ModBlocks.mine_shrap, ResourceManager.mine_shrap_tex),
            facingTexture(ModBlocks.nuke_boy, ResourceManager.bomb_boy_tex),
            facingTexture(ModBlocks.nuke_custom, ResourceManager.bomb_custom_tex),
            metaFacingTexture(ModBlocks.nuke_fleija, ResourceManager.bomb_fleija_tex),
            facingTexture(ModBlocks.nuke_fstbmb, ResourceManager.bomb_fstbmb_tex),
            facingTexture(ModBlocks.nuke_gadget, ResourceManager.bomb_gadget_tex),
            metaFacingTexture(ModBlocks.nuke_man, ResourceManager.bomb_man_tex),
            facingTexture(ModBlocks.nuke_mike, ResourceManager.bomb_mike_tex),
            facingTexture(ModBlocks.nuke_n2, ResourceManager.bomb_n2_tex),
            facingTexture(ModBlocks.nuke_prototype, ResourceManager.bomb_prototype_tex),
            facingTexture(ModBlocks.nuke_solinium, ResourceManager.bomb_solinium_tex),
            facingTexture(ModBlocks.nuke_tsar, ResourceManager.bomb_tsar_tex),
            normalTexture(ModBlocks.sat_dock, ResourceManager.satdock_tex),
            variantTexture(ModBlocks.soyuz_capsule, ResourceManager.soyuz_lander_tex, "rusty=false"),
            variantTexture(ModBlocks.soyuz_capsule, ResourceManager.soyuz_lander_rust_tex, "rusty=true"),
            normalTexture(ModBlocks.watz, ResourceManager.watz_tex),
            normalTexture(ModBlocks.watz_pump, ResourceManager.watz_pump_tex)
    );

    private static ParticleTexture facingTexture(Block block, ResourceLocation texture) {
        return new ParticleTexture(texture,
                new ModelResourceLocation(block.getRegistryName(), "facing=north"),
                new ModelResourceLocation(block.getRegistryName(), "facing=south"),
                new ModelResourceLocation(block.getRegistryName(), "facing=west"),
                new ModelResourceLocation(block.getRegistryName(), "facing=east"));
    }

    private static ParticleTexture metaFacingTexture(Block block, ResourceLocation texture) {
        return new ParticleTexture(texture,
                new ModelResourceLocation(block.getRegistryName(), "facing=2"),
                new ModelResourceLocation(block.getRegistryName(), "facing=3"),
                new ModelResourceLocation(block.getRegistryName(), "facing=4"),
                new ModelResourceLocation(block.getRegistryName(), "facing=5"));
    }

    private static ParticleTexture normalTexture(Block block, ResourceLocation texture) {
        return new ParticleTexture(texture, new ModelResourceLocation(block.getRegistryName(), "normal"));
    }

    private static ParticleTexture variantTexture(Block block, ResourceLocation texture, String... variants) {
        ModelResourceLocation[] locations = new ModelResourceLocation[variants.length];
        for (int i = 0; i < variants.length; i++) {
            locations[i] = new ModelResourceLocation(block.getRegistryName(), variants[i]);
        }
        return new ParticleTexture(texture, locations);
    }

    public static void registerSprites(TextureMap atlas) {
        for (ParticleTexture particleTexture : PARTICLE_TEXTURES) {
            registerSprite(atlas, resolveSprite(particleTexture.textureLocation));
        }
    }

    public static void bakeModels(IRegistry<ModelResourceLocation, IBakedModel> registry) {
        TextureMap atlas = Minecraft.getMinecraft().getTextureMapBlocks();

        for (ParticleTexture particleTexture : PARTICLE_TEXTURES) {
            SpriteInfo resolveSpriteInfo = resolveSprite(particleTexture.textureLocation);
            TextureAtlasSprite sprite = findSprite(atlas, resolveSpriteInfo);

            for (ModelResourceLocation location : particleTexture.modelLocations) {
                IBakedModel original = registry.getObject(location);
                if (original != null) {
                    registry.putObject(location, new ParticleModel(original, sprite));
                }
            }
        }
    }

    private static SpriteInfo resolveSprite(ResourceLocation textureLocation) {
        try {
            BufferedImage image = ImageIO.read(Minecraft.getMinecraft().getResourceManager().getResource(textureLocation).getInputStream());
            if (image == null) return SpriteInfo.unpadded(textureLocation);

            int size = TextureAtlasSpritePadded.paddedSize(image.getWidth(), image.getHeight());
            if (image.getWidth() == size && image.getHeight() == size) return SpriteInfo.unpadded(textureLocation);

            return new SpriteInfo(
                    textureLocation,
                    new ResourceLocation(textureLocation.getNamespace(), "generated_atlas/" + textureLocation.getPath()),
                    true
            );
        } catch (IOException e) {
            return SpriteInfo.unpadded(textureLocation);
        }
    }

    private static void registerSprite(TextureMap atlas, SpriteInfo spriteInfo) {
        if (spriteInfo.padded) {
            atlas.setTextureEntry(new TextureAtlasSpritePadded(
                    spriteInfo.spriteLocation.toString(), spriteInfo.textureLocation.getPath()));
        } else {
            atlas.registerSprite(spriteInfo.spriteLocation);
        }
    }

    private static TextureAtlasSprite findSprite(TextureMap atlas, SpriteInfo spriteInfo) {
        String spriteName = spriteInfo.spriteLocation.toString();
        TextureAtlasSprite sprite = atlas.getTextureExtry(spriteName);
        return sprite != null ? sprite : atlas.getAtlasSprite(spriteName);
    }

    private static final class ParticleTexture {
        private final ResourceLocation textureLocation;
        private final ModelResourceLocation[] modelLocations;

        private ParticleTexture(ResourceLocation textureLocation, ModelResourceLocation... modelLocations) {
            this.textureLocation = textureLocation;
            this.modelLocations = modelLocations;
        }
    }

    private static final class SpriteInfo {
        private final ResourceLocation textureLocation;
        private final ResourceLocation spriteLocation;
        private final boolean padded;

        private SpriteInfo(ResourceLocation textureLocation, ResourceLocation spriteLocation, boolean padded) {
            this.textureLocation = textureLocation;
            this.spriteLocation = spriteLocation;
            this.padded = padded;
        }

        private static SpriteInfo unpadded(ResourceLocation textureLocation) {
            String path = textureLocation.getPath();
            return new SpriteInfo(textureLocation, new ResourceLocation(textureLocation.getNamespace(),
                    path.substring("textures/".length(), path.length() - ".png".length())), false);
        }
    }

    private static final class ParticleModel implements IBakedModel {
        private final IBakedModel delegate;
        private final TextureAtlasSprite particleSprite;

        private ParticleModel(IBakedModel delegate, TextureAtlasSprite particleSprite) {
            this.delegate = delegate;
            this.particleSprite = particleSprite;
        }

        @Override
        public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand) {
            return delegate.getQuads(state, side, rand);
        }

        @Override
        public boolean isAmbientOcclusion() {
            return delegate.isAmbientOcclusion();
        }

        @Override
        public boolean isGui3d() {
            return delegate.isGui3d();
        }

        @Override
        public boolean isBuiltInRenderer() {
            return delegate.isBuiltInRenderer();
        }

        @Override
        public TextureAtlasSprite getParticleTexture() {
            return particleSprite;
        }

        @Override
        public ItemOverrideList getOverrides() {
            return delegate.getOverrides();
        }

        @Override
        public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType cameraTransformType) {
            return delegate.handlePerspective(cameraTransformType);
        }
    }
}
