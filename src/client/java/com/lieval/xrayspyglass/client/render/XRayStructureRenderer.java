package com.lieval.xrayspyglass.client.render;

import com.lieval.xrayspyglass.client.XRaySpyglassClientMod;
import com.lieval.xrayspyglass.config.XRaySpyglassConfig;
import com.lieval.xrayspyglass.network.StructureSyncPayload;
import com.lieval.xrayspyglass.network.StructureSyncPayload.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class XRayStructureRenderer {
    private record Snapshot(ResourceKey<Level> dimension, Set<Entry> entries, Map<Long, List<Entry>> chunks) {}

    private static volatile Snapshot snapshot = new Snapshot(null, Set.of(), Map.of());
    private static boolean serverSupported;

    private XRayStructureRenderer() {
    }

    public static void accept(StructureSyncPayload payload) {
        serverSupported = true;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || !mc.level.dimension().equals(payload.dimension())) {
            return;
        }

        Set<Entry> entries = Set.copyOf(payload.entries());
        Snapshot previous = snapshot;
        if (payload.dimension().equals(previous.dimension()) && entries.equals(previous.entries())) {
            return;
        }

        Map<Long, List<Entry>> chunks = new HashMap<>();
        for (Entry entry : entries) {
            for (int x = entry.minX() >> 4; x <= entry.maxX() >> 4; x++) {
                for (int z = entry.minZ() >> 4; z <= entry.maxZ() >> 4; z++) {
                    chunks.computeIfAbsent(ChunkPos.pack(x, z), key -> new ArrayList<>()).add(entry);
                }
            }
        }
        chunks.replaceAll((key, values) -> List.copyOf(values));
        snapshot = new Snapshot(payload.dimension(), entries, Map.copyOf(chunks));

        if (XRaySpyglassConfig.getInstance().showStructures && XRaySpyglassClientMod.isClassicXRayActive()
                && mc.levelExtractor != null) {
            Set<Entry> changed = new HashSet<>(entries);
            changed.removeAll(previous.entries());
            Set<Entry> removed = new HashSet<>(previous.entries());
            removed.removeAll(entries);
            changed.addAll(removed);
            for (Entry entry : changed) {
                mc.levelExtractor.setBlocksDirty(entry.minX() - 1, entry.minY() - 1, entry.minZ() - 1,
                        entry.maxX() + 1, entry.maxY() + 1, entry.maxZ() + 1);
            }
        }
    }

    public static boolean contains(BlockPos pos) {
        if (!XRaySpyglassConfig.getInstance().showStructures) {
            return false;
        }
        List<Entry> pieces = snapshot.chunks().get(ChunkPos.pack(pos.getX() >> 4, pos.getZ() >> 4));
        if (pieces != null) {
            for (Entry piece : pieces) {
                if (piece.contains(pos.getX(), pos.getY(), pos.getZ())) {
                    return true;
                }
            }
        }
        return false;
    }

    public static void reset() {
        snapshot = new Snapshot(null, Set.of(), Map.of());
        serverSupported = false;
    }

    public static void updateDimension(ResourceKey<Level> dimension) {
        if (!dimension.equals(snapshot.dimension())) {
            snapshot = new Snapshot(dimension, Set.of(), Map.of());
        }
    }

    public static boolean isServerSupported() {
        return serverSupported;
    }
}
