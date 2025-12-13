package cc.thonly.polydex2eiv.mixin;

import de.crafty.eiv.common.network.payload.mode.ServerboundPickCheatmodeItemPayload;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworking.class)
public class ServerPlayNetworkingMixin {
    @Inject(method = "send", at = @At("HEAD"), cancellable = true)
    private static void cancelPayload(ServerPlayerEntity player, CustomPayload payload, CallbackInfo ci) {
        if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
            return;
        }
        if (payload instanceof ServerboundPickCheatmodeItemPayload) {
            return;
        }
        if (payload.getId().id().toString().startsWith("eiv:")) {
            ci.cancel();
        }
    }
}
