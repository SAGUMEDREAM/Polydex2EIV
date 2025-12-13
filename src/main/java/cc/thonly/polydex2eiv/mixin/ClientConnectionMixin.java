package cc.thonly.polydex2eiv.mixin;

import de.crafty.eiv.common.network.payload.mode.ServerboundPickCheatmodeItemPayload;
import io.netty.channel.ChannelFutureListener;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.CustomPayloadC2SPacket;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientConnection.class)
public class ClientConnectionMixin {
    @Inject(method = "send(Lnet/minecraft/network/packet/Packet;Lio/netty/channel/ChannelFutureListener;Z)V", at = @At("HEAD"), cancellable = true)
    public void cancelSend(Packet<?> packet, @Nullable ChannelFutureListener channelFutureListener, boolean flush, CallbackInfo ci) {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            return;
        }
        if (packet instanceof CustomPayloadS2CPacket payloadS2CPacket) {
            if (payloadS2CPacket.payload() instanceof ServerboundPickCheatmodeItemPayload) {
                return;
            }
            if (payloadS2CPacket.payload().getId().id().toString().startsWith("eiv:")) {
                ci.cancel();
            }
        }
    }

    @Inject(method = "sendInternal", at = @At("HEAD"), cancellable = true)
    public void cancelSendInternal(Packet<?> packet, @Nullable ChannelFutureListener channelFutureListener, boolean flush, CallbackInfo ci) {
        if (packet instanceof CustomPayloadS2CPacket payloadS2CPacket) {
            if (payloadS2CPacket.payload() instanceof ServerboundPickCheatmodeItemPayload) {
                return;
            }
            if (payloadS2CPacket.payload().getId().id().toString().startsWith("eiv:")) {
                ci.cancel();
            }
        }
    }
}
