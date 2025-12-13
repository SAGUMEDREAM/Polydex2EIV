package cc.thonly.polydex2eiv.mixin;

import cc.thonly.polydex2eiv.Polydex2EIV;
import cc.thonly.polydex2eiv.network.Action;
import cc.thonly.polydex2eiv.network.StackActionPayload;
import cc.thonly.polydex2eiv.util.ClientPolymerItemUtils;
import de.crafty.eiv.common.overlay.itemlist.view.ItemViewOverlay;
import eu.pb4.polymer.core.api.item.PolymerItemUtils;
import lombok.extern.slf4j.Slf4j;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Pseudo
@Slf4j
@Mixin(
        value = ItemViewOverlay.class
)
public class ItemViewOverlayMixin {

    @ModifyVariable(
            method = "openRecipeView",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    public ItemStack modifyStack(ItemStack stack) {
        MinecraftServer server = Polydex2EIV.getServer();
        if (server != null) {
            DynamicRegistryManager.Immutable registryManager = server.getRegistryManager();
            return PolymerItemUtils.getRealItemStack(stack, registryManager);
        }
        return stack;
    }

    @Inject(method = "openRecipeView", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/MinecraftClient;getInstance()Lnet/minecraft/client/MinecraftClient;"),
            cancellable = true
    )
    private static void invokeItemStack(ItemStack stack, ItemViewOverlay.ItemViewOpenType openType, CallbackInfo ci) {
        if ((ClientPolymerItemUtils.isPolyItem(stack) || Polydex2EIV.FORCE_MODE)) {
            Optional<String> polymerStackIdOptional = ClientPolymerItemUtils.getPolymerStackId(stack);
            if (polymerStackIdOptional.isPresent()) {
                String itemId = polymerStackIdOptional.get();
                tryOpen(openType, itemId);
                ci.cancel();
            }
            if (Polydex2EIV.FORCE_MODE) {
                tryOpen(openType, stack);
                ci.cancel();
            }
        }
    }

    @Inject(method = "openRecipeView",
            at = @At(
                    value = "INVOKE",
                    target = "Lde/crafty/eiv/common/overlay/itemlist/view/ItemViewOverlay$ItemViewOpenType$RecipeProvider;retrieveRecipes(Lnet/minecraft/item/ItemStack;)Ljava/util/List;"
            ),
            cancellable = true
    )
    public void beforeFound(ItemStack stack, ItemViewOverlay.ItemViewOpenType openType, CallbackInfo ci) {
        if (PolymerItemUtils.isPolymerServerItem(stack)) {
            tryOpen(openType, stack);
            ci.cancel();
        }
    }

    @Inject(
            method = "openRecipeView",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/MinecraftClient;setScreen(Lnet/minecraft/client/gui/screen/Screen;)V"
            ),
            cancellable = true
    )
    public void beforeSetScreen(ItemStack stack, ItemViewOverlay.ItemViewOpenType openType, CallbackInfo ci) {
        if (PolymerItemUtils.isPolymerServerItem(stack)) {
            tryOpen(openType, stack);
            ci.cancel();
        }
    }

    @Unique
    private static void tryOpen(ItemViewOverlay.ItemViewOpenType type, String stringId) {
        Action action = Action.ENUM_MAP.getOrDefault(type, Action.INPUT);
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.getNetworkHandler() == null) {
            log.warn("Cannot send payload: client not connected.");
            return;
        }
        StackActionPayload payload = new StackActionPayload(action, stringId);
        ClientPlayNetworking.send(payload);
    }

    @Unique
    private static void tryOpen(ItemViewOverlay.ItemViewOpenType type, ItemStack stack) {
        String stringId = ClientPolymerItemUtils.getRealItemId(stack);
        tryOpen(type, stringId);
    }

}
