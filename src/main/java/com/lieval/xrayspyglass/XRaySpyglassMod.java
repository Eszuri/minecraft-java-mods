package com.lieval.xrayspyglass;

import com.lieval.xrayspyglass.config.XRaySpyglassConfig;
import com.lieval.xrayspyglass.network.StructureSyncPayload;
import com.lieval.xrayspyglass.network.StructureSyncServer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class XRaySpyglassMod implements ModInitializer {
    public static final String MOD_ID = "xray_spyglass";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static XRaySpyglassConfig CONFIG;

    @Override
    public void onInitialize() {
        CONFIG = XRaySpyglassConfig.load();
        PayloadTypeRegistry.clientboundPlay().register(StructureSyncPayload.TYPE, StructureSyncPayload.CODEC);
        StructureSyncServer.register();
        LOGGER.info("X-Ray Spyglass loaded successfully! (Enabled: {}, Fullbright: {})",
                CONFIG.enabled, CONFIG.fullbright);
    }
}
