package cc.thonly.polydex2eiv;

import cc.thonly.polydex2eiv.page.ToolFixPage;
import eu.pb4.polydex.api.v1.recipe.PolydexEntry;
import eu.pb4.polydex.api.v1.recipe.PolydexPage;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.RepairableComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Identifier;

import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class PolydexRecipeViewImpl {
    public static void bootstrap(
    ) {
        PolydexPage.register(PolydexRecipeViewImpl::createPages);
    }

    private static void createPages(MinecraftServer minecraftServer, Consumer<PolydexPage> pageConsumer) {
        Set<Map.Entry<RegistryKey<Item>, Item>> entrySet = Registries.ITEM.getEntrySet();
        for (Map.Entry<RegistryKey<Item>, Item> registryKeyItemEntry : entrySet) {
            RegistryKey<Item> key = registryKeyItemEntry.getKey();
            Identifier id = key.getValue();
            Item item = registryKeyItemEntry.getValue();
            ItemStack defaultStack = item.getDefaultStack();
            RepairableComponent repairableComponent = defaultStack.get(DataComponentTypes.REPAIRABLE);
            if (repairableComponent != null) {
                RegistryEntryList<Item> items = repairableComponent.items();
                for (RegistryEntry<Item> repairEntry : items) {
                    Item material = repairEntry.value();
                    pageConsumer.accept(new ToolFixPage(Identifier.of(id.getNamespace(), "fix_" + id.getPath()), defaultStack, material.getDefaultStack()));
                }
            }
        }
    }


    private static PolydexEntry ofEntry(Identifier id, ItemStack stack) {
        return PolydexEntry.of(id, stack);
    }
}
