package cc.thonly.polydex2eiv.mixin;

import cc.thonly.polydex2eiv.Polydex2EIV;
import cc.thonly.polydex2eiv.api.ItemViewModifier;
import cc.thonly.polydex2eiv.api.ItemViewRemoveModifier;
import cc.thonly.polydex2eiv.util.ClientPolymerItemUtils;
import de.crafty.eiv.common.overlay.itemlist.view.ItemFilters;
import eu.pb4.polymer.core.api.client.ClientPolymerItem;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Mixin(ItemFilters.class)
public class ItemFiltersMixin {
    @Inject(method = "fullStackList", at = @At("RETURN"), cancellable = true, remap = false)
    private static void modifyItemStacks(CallbackInfoReturnable<List<ItemStack>> cir) {
        List<ItemStack> list = cir.getReturnValue();
        Iterator<ClientPolymerItem> iterator = ClientPolymerItem.REGISTRY.stream().iterator();
        Map<ItemStack, ClientPolymerItem> registry = new Object2ObjectOpenHashMap<>();
        while (iterator.hasNext()) {
            ClientPolymerItem next = iterator.next();
            ItemStack itemStack = next.visualStack();
            if (!ClientPolymerItemUtils.isPolyItem(itemStack)) {
                continue;
            }
            Optional<String> polymerStackId = ClientPolymerItemUtils.getPolymerStackId(itemStack);
            if (polymerStackId.isEmpty()) {
                continue;
            }
            if (Registries.ITEM.get(Identifier.of(polymerStackId.get())) != Items.AIR) {
                continue;
            }
            registry.put(itemStack, next);
            list.add(itemStack);
        }
        List<ItemStack> modifierStacks = ItemViewModifier.MODIFIER.invoker().get();
        list.addAll(modifierStacks);
        list.addAll(Polydex2EIV.ITEM_STACKS);
        list.addAll(Polydex2EIV.POLY_MC_STACKS);

        List<ItemStack> removeItemStacks = ItemViewRemoveModifier.ITEM_STACK_REMOVER.invoker().get();
        removeItemStacks.addAll(Polydex2EIV.REMOVED_ITEM_STACKS);
        Iterator<ItemStack> itemStackIterator = removeItemStacks.iterator();
        while (itemStackIterator.hasNext()) {
            ItemStack next = itemStackIterator.next();
            for (ItemStack stack : list) {
                boolean b = ItemStack.areItemsAndComponentsEqual(next, stack);
                if (b) itemStackIterator.remove();
            }
        }

        cir.setReturnValue(list);
    }
}
