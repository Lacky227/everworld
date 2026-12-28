package dev.everworld;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record Report(int season, int day, int hour, int temperature, int warmth, boolean coat,
                     long wallet, long bank, int population, int grain, int bread, int price,
                     String leader, int sales, String news, int reputation, String order,
                     int x, int z, int present, int cargo, String phase, int placed, int wetness,
                     boolean owner,int debt,long remaining,DistrictView district) implements CustomPacketPayload {
    public static final Type<Report> TYPE = new Type<>(Identifier.fromNamespaceAndPath("everworld","report_v4"));
    public static final StreamCodec<RegistryFriendlyByteBuf,Report> CODEC = StreamCodec.of(
        (b,r) -> {
            b.writeInt(r.season); b.writeInt(r.day); b.writeInt(r.hour);
            b.writeInt(r.temperature); b.writeInt(r.warmth); b.writeBoolean(r.coat);
            b.writeLong(r.wallet); b.writeLong(r.bank); b.writeInt(r.population);
            b.writeInt(r.grain); b.writeInt(r.bread); b.writeInt(r.price);
            b.writeUtf(r.leader,64); b.writeInt(r.sales); b.writeUtf(r.news,32); b.writeInt(r.reputation); b.writeUtf(r.order,16);
            b.writeInt(r.x); b.writeInt(r.z); b.writeInt(r.present); b.writeInt(r.cargo);
            b.writeUtf(r.phase,16); b.writeInt(r.placed); b.writeInt(r.wetness); b.writeBoolean(r.owner); b.writeInt(r.debt); b.writeLong(r.remaining); r.district.write(b);
        },
        b -> new Report(b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readBoolean(),
            b.readLong(),b.readLong(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),
            b.readUtf(64),b.readInt(),b.readUtf(32),b.readInt(),b.readUtf(16),
            b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readUtf(16),b.readInt(),b.readInt(),b.readBoolean(),b.readInt(),b.readLong(),DistrictView.read(b)));
    public Type<Report> type() { return TYPE; }
}
