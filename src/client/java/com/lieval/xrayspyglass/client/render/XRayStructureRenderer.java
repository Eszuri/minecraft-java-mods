package com.lieval.xrayspyglass.client.render;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import com.lieval.xrayspyglass.config.XRaySpyglassConfig;
import com.lieval.xrayspyglass.network.StructureSyncPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;

import java.util.List;

public final class XRayStructureRenderer {

    private static final int COLOR = 0xFFFF00FF;

    private static volatile List<StructureSyncPayload.Entry> entries = List.of();
    private static volatile boolean serverSupported = false;

    private XRayStructureRenderer() {
    }

    public static void accept(StructureSyncPayload payload) {
        entries = payload.entries();
        serverSupported = true;
    }

    public static void reset() {
        entries = List.of();
        serverSupported = false;
    }

    public static void clearEntries() {
        entries = List.of();
    }

    public static boolean isServerSupported() {
        return serverSupported;
    }

    public static void render(Frustum frustum) {
        XRaySpyglassConfig config = XRaySpyglassConfig.getInstance();
        if (!config.showStructures || !XRaySpyglassClientMod.isScopingWithSpyglass()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }

        BlockPos playerPos = mc.player.blockPosition();
        for (StructureSyncPayload.Entry entry : entries) {
            AABB box = new AABB(
                    entry.minX(), entry.minY(), entry.minZ(),
                    entry.maxX() + 1.0, entry.maxY() + 1.0, entry.maxZ() + 1.0);

            if (frustum != null && !frustum.isVisible(box)) {
                continue;
            }

            Gizmos.cuboid(box, GizmoStyle.stroke(COLOR, 2.0f)).setAlwaysOnTop();

            BlockPos center = BlockPos.containing(box.getCenter());
            int dist = (int) Math.round(Math.sqrt(center.distSqr(playerPos)));
            Gizmos.billboardTextOverBlock(label(entry.structure()) + " • " + dist + "m", center, 0, COLOR, 0.015f);
        }
    }

    private static String label(Identifier id) {
        String path = id.getPath().replace('_', ' ');
        StringBuilder name = new StringBuilder(path.length());
        boolean capitalize = true;
        for (int i = 0; i < path.length(); i++) {
            char c = path.charAt(i);
            name.append(capitalize ? Character.toUpperCase(c) : c);
            capitalize = c == ' ';
        }

        return "minecraft".equals(id.getNamespace())
                ? name.toString()
                : id.getNamespace() + ": " + name;
    }
}
