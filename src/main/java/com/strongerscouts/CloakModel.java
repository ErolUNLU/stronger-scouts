package com.strongerscouts;

import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class CloakModel extends GeoModel<CloakItem> {
    /** Çizilmeden hemen önce CloakItem tarafından ayarlanır. */
    public static volatile boolean hoodUp;

    @Override
    public ResourceLocation getModelResource(CloakItem item) {
        return new ResourceLocation(StrongerScouts.MODID, hoodUp ? "geo/cloak_hood.geo.json" : "geo/cloak_hood_down.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(CloakItem item) {
        String name = (item.gold ? "cloak_gold" : "cloak_green") + (hoodUp ? "" : "_down");
        return new ResourceLocation(StrongerScouts.MODID, "textures/armor/" + name + ".png");
    }

    @Override
    public ResourceLocation getAnimationResource(CloakItem item) {
        return new ResourceLocation(StrongerScouts.MODID, "animations/cloak.animation.json");
    }
}
