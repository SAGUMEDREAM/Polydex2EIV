package cc.thonly.polydex2eiv.network;

import cc.thonly.polydex2eiv.Polydex2EIV;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public class JoinPayload implements CustomPayload {
    public static final Identifier ID = Polydex2EIV.id("join_payload");
    public static final Id<JoinPayload> PACKET_ID = new Id<>(ID);

    public static final PacketCodec<RegistryByteBuf, JoinPayload> CODEC = PacketCodec.of(
            JoinPayload::write,
            JoinPayload::read
    );

    private static JoinPayload read(RegistryByteBuf buf) {
        return new JoinPayload();
    }

    private void write(RegistryByteBuf buf) {

    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return PACKET_ID;
    }
}
