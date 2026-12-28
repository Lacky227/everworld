package dev.everworld;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record Report(int season, int day, int hour, int temperature, int warmth, boolean coat,
                     long wallet, long bank, int population, int grain, int bread, int price,
                     String leader, int sales, String news, int reputation, String order) implements CustomPacketPayload {
    public static final Type<Report> TYPE = new Type<>(Identifier.fromNamespaceAndPath("everworld","report_v2"));
    public static final StreamCodec<RegistryFriendlyByteBuf,Report> CODEC = StreamCodec.of(
        (b,r) -> {
            b.writeInt(r.season); b.writeInt(r.day); b.writeInt(r.hour);
            b.writeInt(r.temperature); b.writeInt(r.warmth); b.writeBoolean(r.coat);
            b.writeLong(r.wallet); b.writeLong(r.bank); b.writeInt(r.population);
            b.writeInt(r.grain); b.writeInt(r.bread); b.writeInt(r.price);
            b.writeUtf(r.leader,64); b.writeInt(r.sales); b.writeUtf(r.news,32); b.writeInt(r.reputation); b.writeUtf(r.order,16);
        },
        b -> new Report(b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readBoolean(),
            b.readLong(),b.readLong(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),
            b.readUtf(64),b.readInt(),b.readUtf(32),b.readInt(),b.readUtf(16)));
    public Type<Report> type() { return TYPE; }
}
