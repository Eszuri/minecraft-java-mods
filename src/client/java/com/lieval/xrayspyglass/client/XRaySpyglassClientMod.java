package com.lieval.xrayspyglass.client;

import com.lieval.xrayspyglass.config.XRaySpyglassConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;

public class XRaySpyglassClientMod implements ClientModInitializer {
    private static boolean lastClassicXRayState = false;
    private static boolean lastFullbrightState = false;

    public static volatile int playerX = 0;
    public static volatile int playerY = 0;
    public static volatile int playerZ = 0;
    public static volatile boolean hasPlayerPos = false;

    // Options.save() reads values via OptionInstance.get(); the fullbright gamma override must not be persisted.
    public static volatile Thread optionsSavingThread = null;

    @Override
    public void onInitializeClient() {
        XRaySpyglassConfig.getInstance();

        ClientTickEvents.END_CLIENT_TICK.register(XRaySpyglassClientMod::updateXRayState);
    }

    public static void updatePlayerPosition(Minecraft mc) {
        if (mc != null && mc.player != null) {
            playerX = mc.player.getBlockX();
            playerY = mc.player.getBlockY();
            playerZ = mc.player.getBlockZ();
            hasPlayerPos = true;
        }
    }

    public static void updateXRayState(Minecraft mc) {
        if (mc == null || mc.level == null || mc.player == null) {
            return;
        }
        updatePlayerPosition(mc);

        boolean current = isClassicXRayActive();
        boolean fullbright = isFullbrightActive();
        if (current != lastClassicXRayState || fullbright != lastFullbrightState) {
            lastClassicXRayState = current;
            lastFullbrightState = fullbright;
            if (mc.levelExtractor != null) {
                mc.levelExtractor.allChanged();
            }
        }
    }

    public static boolean isWithinRadius(BlockPos pos) {
        return true; // Follows the player's configured render distance setting
    }

    public static boolean isScopingWithSpyglass() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return false;
        }
        XRaySpyglassConfig config = XRaySpyglassConfig.getInstance();
        if (!config.enabled) {
            return false;
        }
        return mc.player.isScoping() || (mc.player.isUsingItem() && mc.player.getUseItem().is(Items.SPYGLASS));
    }

    public static boolean isClassicXRayActive() {
        return isScopingWithSpyglass() && XRaySpyglassConfig.getInstance().classicXRay;
    }

    public static boolean isFullbrightActive() {
        return isScopingWithSpyglass() && XRaySpyglassConfig.getInstance().fullbright;
    }

    public static boolean isXRayActive() {
        return isScopingWithSpyglass() && XRaySpyglassConfig.getInstance().xrayOres;
    }

    public static boolean isGlowingActive() {
        XRaySpyglassConfig config = XRaySpyglassConfig.getInstance();
        return isScopingWithSpyglass() && config.showEntities && config.glowEntities;
    }
}
