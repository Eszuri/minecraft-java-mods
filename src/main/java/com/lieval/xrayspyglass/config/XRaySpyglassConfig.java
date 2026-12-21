package com.lieval.xrayspyglass.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Path;

public class XRaySpyglassConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("xray_spyglass");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("xray_spyglass.json");

    private static XRaySpyglassConfig INSTANCE;

    // Master toggle
    public boolean enabled = true;

    // Full brightness (Night Vision) while scoping
    public boolean fullbright = true;

    // Disable spyglass FOV zoom (keeps normal wide view while scoping)
    public boolean noZoom = true;

    // Remove black vignette / circular frame from spyglass
    public boolean clearSpyglassOverlay = true;

    public boolean showEntities = true;

    // Mobs, players, and items glow through walls
    public boolean glowEntities = true;

    // Highlight ores (Diamond, Ancient Debris, Gold, Iron, etc.)
    public boolean showOres = true;

    // Highlight chests, barrels, and shulker boxes
    public boolean showChests = true;

    // Highlight generated world structures (villages, temples, strongholds, etc.)
    public boolean showStructures = false;

    // Highlight monster spawners (Always ON)
    public boolean showSpawners = true;

    // Permanent defaults (Real Block Appearance, follows render distance)
    public boolean classicXRay = true;
    public boolean xrayOres = true;
    public boolean wireframe = false;
    public boolean showRealOreLabel = false;

    public static XRaySpyglassConfig getInstance() {
        if (INSTANCE == null) {
            INSTANCE = load();
        }
        return INSTANCE;
    }

    public static XRaySpyglassConfig load() {
        File file = CONFIG_PATH.toFile();
        if (file.exists()) {
            try (FileReader reader = new FileReader(file)) {
                XRaySpyglassConfig config = GSON.fromJson(reader, XRaySpyglassConfig.class);
                if (config != null) {
                    config.classicXRay = true;
                    config.wireframe = false;
                    config.showRealOreLabel = false;
                    config.showSpawners = true;
                    INSTANCE = config;
                    return config;
                }
            } catch (Exception e) {
                LOGGER.error("Failed to load X-Ray Spyglass configuration! Using default settings.", e);
            }
        }
        XRaySpyglassConfig defaultConfig = new XRaySpyglassConfig();
        defaultConfig.save();
        INSTANCE = defaultConfig;
        return defaultConfig;
    }

    public void save() {
        try {
            File file = CONFIG_PATH.toFile();
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (FileWriter writer = new FileWriter(file)) {
                GSON.toJson(this, writer);
            }
        } catch (Exception e) {
            LOGGER.error("Failed to save X-Ray Spyglass configuration!", e);
        }
    }
}
