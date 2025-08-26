package cc.thonly.polydex2eiv.mixin;

import eu.pb4.polymer.core.impl.networking.entry.PolymerItemEntry;
import eu.pb4.polymer.networking.api.ContextByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PolymerItemEntry.class, remap = false)
public class PolymerItemEntryMixin {
    @Inject(method = "read", at = @At("HEAD"))
    private static void test(ContextByteBuf buf, CallbackInfoReturnable<PolymerItemEntry> cir) {
//        System.out.println(buf.readVarInt());;
//        System.out.println(buf.readIdentifier());;
    }
}
