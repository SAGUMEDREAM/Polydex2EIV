package cc.thonly.polydex2eiv.mixin;

import de.crafty.eiv.common.network.payload.mode.ServerboundPickCheatmodeItemPayload;
import io.netty.channel.ChannelFutureListener;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.PacketCallbacks;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import net.minecraft.server.network.ServerCommonNetworkHandler;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerCommonNetworkHandler.class)
public class ServerCommonNetworkHandlerMixin {
    @Inject(method = "sendPacket", at = @At("HEAD"), cancellable = true)
    public void cancelPacket(Packet<?> packet, CallbackInfo ci) {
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

    @Inject(method = "send", at = @At("HEAD"), cancellable = true)
    public void cancelSend(Packet<?> packet, PacketCallbacks callbacks, CallbackInfo ci) {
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


    @Inject(method = "send", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/util/crash/CrashReportSection;add(Ljava/lang/String;Lnet/minecraft/util/crash/CrashCallable;)Lnet/minecraft/util/crash/CrashReportSection;"), cancellable = true)
    public void cancelCatch(Packet<?> packet, @Nullable ChannelFutureListener channelFutureListener, CallbackInfo ci) {
        ci.cancel();
    }
}
