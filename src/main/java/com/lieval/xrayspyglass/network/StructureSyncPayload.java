package com.lieval.xrayspyglass.network;

import com.lieval.xrayspyglass.XRaySpyglassMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;

public record StructureSyncPayload(List<Entry> entries) implements CustomPacketPayload {

    public static final Type<StructureSyncPayload> TYPE =
            new Type<>(Identifier.fromNamespaceAndPath(XRaySpyglassMod.MOD_ID, "structure_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StructureSyncPayload> CODEC =
            StreamCodec.of(StructureSyncPayload::write, StructureSyncPayload::read);

    public record Entry(Identifier structure, int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {}

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static void write(RegistryFriendlyByteBuf buf, StructureSyncPayload payload) {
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
        int size = buf.readVarInt();
        List<Entry> entries = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            entries.add(new Entry(
                    buf.readIdentifier(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt(),
                    buf.readVarInt()));
        }
        return new StructureSyncPayload(List.copyOf(entries));
    }
}
