package com.lieval.xrayspyglass.network;

import com.lieval.xrayspyglass.network.StructureSyncPayload.Entry;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class StructureSyncServer {

    private static final int SYNC_INTERVAL_TICKS = 20;
    private static final int SYNC_RADIUS = 256;

    private StructureSyncServer() {
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(StructureSyncServer::onEndTick);
        ServerPlayConnectionEvents.JOIN.register((listener, sender, server) -> {
            if (ServerPlayNetworking.canSend(listener.player, StructureSyncPayload.TYPE)) {
                ServerPlayNetworking.send(listener.player,
                        new StructureSyncPayload(listener.player.level().dimension(), List.of()));
            }
        });
    }

    private static void onEndTick(MinecraftServer server) {
        if (server.getTickCount() % SYNC_INTERVAL_TICKS != 0) {
            return;
        }

        for (ServerLevel level : server.getAllLevels()) {
            List<ServerPlayer> players = level.players().stream()
                    .filter(player -> ServerPlayNetworking.canSend(player, StructureSyncPayload.TYPE))
                    .toList();
            if (players.isEmpty()) {
                continue;
            }

            List<Entry> found = collectStructures(level);
            for (ServerPlayer player : players) {
                ServerPlayNetworking.send(player, new StructureSyncPayload(level.dimension(), entriesNear(player, found)));
            }
        }
    }

    private static List<Entry> collectStructures(ServerLevel level) {
        Registry<Structure> registry = level.registryAccess().lookupOrThrow(Registries.STRUCTURE);
        Map<String, Entry> found = new LinkedHashMap<>();

        level.getChunkSource().chunkMap.forEachReadyToSendChunk(chunk -> {
            for (StructureStart start : chunk.getAllStarts().values()) {
                if (start.getPieces().isEmpty()) {
                    continue;
                }

                Optional<ResourceKey<Structure>> key = registry.getResourceKey(start.getStructure());
                if (key.isEmpty()) {
                    continue;
                }

                Identifier id = key.get().identifier();
                for (var piece : start.getPieces()) {
                    BoundingBox box = piece.getBoundingBox();
                    Entry entry = new Entry(id, box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ());
                    String dedupeKey = id + "|" + box.minX() + "," + box.minY() + "," + box.minZ()
                            + "," + box.maxX() + "," + box.maxY() + "," + box.maxZ();
                    found.putIfAbsent(dedupeKey, entry);
                }
            }
        });

        return List.copyOf(found.values());
    }

    private static List<Entry> entriesNear(ServerPlayer player, List<Entry> found) {
        int playerX = player.getBlockX();
        int playerZ = player.getBlockZ();
        int limit = SYNC_RADIUS * SYNC_RADIUS;

        List<Entry> result = new ArrayList<>();
        for (Entry entry : found) {
            double dx = Math.max(Math.max((double) entry.minX() - playerX, (double) playerX - entry.maxX()), 0);
            double dz = Math.max(Math.max((double) entry.minZ() - playerZ, (double) playerZ - entry.maxZ()), 0);
            if (dx * dx + dz * dz > limit) {
                continue;
            }

            result.add(new Entry(entry.structure(),
                    Math.max(entry.minX(), playerX - SYNC_RADIUS), entry.minY(), Math.max(entry.minZ(), playerZ - SYNC_RADIUS),
                    Math.min(entry.maxX(), playerX + SYNC_RADIUS), entry.maxY(), Math.min(entry.maxZ(), playerZ + SYNC_RADIUS)));
            if (result.size() >= StructureSyncPayload.MAX_ENTRIES) {
                break;
            }
        }
        return result;
    }
}
