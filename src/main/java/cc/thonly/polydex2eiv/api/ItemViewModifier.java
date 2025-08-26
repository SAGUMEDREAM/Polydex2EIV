package cc.thonly.polydex2eiv.api;

import cc.thonly.polydex2eiv.util.ClientPolymerItemUtils;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public interface ItemViewModifier {
    Event<ItemViewModifier> MODIFIER = EventFactory.createArrayBacked(
            ItemViewModifier.class,
            (listeners)->() ->{
                List<ItemStack> stacks = new ArrayList<>();
                for (ItemViewModifier callback : listeners) {
                    stacks.addAll(callback.get());
                }
                return stacks;
            }
    );

    List<ItemStack> get();
}
