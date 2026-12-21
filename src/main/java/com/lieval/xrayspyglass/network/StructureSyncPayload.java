package com.lieval.xrayspyglass.network;

import com.lieval.xrayspyglass.XRaySpyglassMod;
import io.netty.handler.codec.DecoderException;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public record StructureSyncPayload(ResourceKey<Level> dimension, List<Entry> entries) implements CustomPacketPayload {
    public static final int MAX_ENTRIES = 4096;
    public static final Type<StructureSyncPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(XRaySpyglassMod.MOD_ID, "structure_pieces"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StructureSyncPayload> CODEC =
            StreamCodec.of(StructureSyncPayload::write, StructureSyncPayload::read);

    public record Entry(Identifier structure, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        public boolean contains(int x, int y, int z) {
            return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static void write(RegistryFriendlyByteBuf buf, StructureSyncPayload payload) {
        buf.writeResourceKey(payload.dimension());
        buf.writeVarInt(payload.entries().size());
        for (Entry entry : payload.entries()) {
            buf.writeIdentifier(entry.structure());
            buf.writeVarInt(entry.minX());
            buf.writeVarInt(entry.minY());
            buf.writeVarInt(entry.minZ());
            buf.writeVarInt(entry.maxX());
            buf.writeVarInt(entry.maxY());
            buf.writeVarInt(entry.maxZ());
        }
    }

    private static StructureSyncPayload read(RegistryFriendlyByteBuf buf) {
        ResourceKey<Level> dimension = buf.readResourceKey(Registries.DIMENSION);
        int size = buf.readVarInt();
        if (size < 0 || size > MAX_ENTRIES) {
            throw new DecoderException("X-Ray Spyglass: the server sent too many structure pieces.");
        }
        List<Entry> entries = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            Entry entry = new Entry(buf.readIdentifier(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
            if (entry.minX() > entry.maxX() || entry.minY() > entry.maxY() || entry.minZ() > entry.maxZ()
                    || (long) entry.maxX() - entry.minX() > 512 || (long) entry.maxZ() - entry.minZ() > 512) {
                throw new DecoderException("X-Ray Spyglass: the server sent invalid structure boundaries.");
            }
            entries.add(entry);
        }
        return new StructureSyncPayload(dimension, List.copyOf(entries));
    }
}
