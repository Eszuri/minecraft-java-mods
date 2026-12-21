package com.lieval.xrayspyglass.client;

import com.lieval.xrayspyglass.client.gui.XRaySpyglassConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

public class XRaySpyglassModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return XRaySpyglassConfigScreen::new;
    }
}
