package com.strongerscouts;

import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class CloakRenderer extends GeoArmorRenderer<CloakItem> {
    public CloakRenderer() {
        super(new CloakModel());
    }
}
