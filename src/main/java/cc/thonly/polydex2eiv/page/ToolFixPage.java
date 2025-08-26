package cc.thonly.polydex2eiv.page;

import cc.thonly.polydex2eiv.Polydex2EIV;
import eu.pb4.polydex.api.v1.recipe.*;
import lombok.Getter;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.RepairableComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.Ingredient;
import net.minecraft.registry.Registries;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ToolFixPage implements PolydexPage {
    public static final Identifier id = Polydex2EIV.id("tool_fix");
    public static final PolydexCategory CATEGORY = PolydexCategory.of(id);

    private final Identifier key;
    private final ItemStack stack;
    private final ItemStack material;
    private final ItemStack outputStack;
    private final List<PolydexIngredient<?>> ingredients;
    private final PolydexStack<?> output;

    public ToolFixPage(Identifier key, ItemStack stack, ItemStack material) {
        this.key = key.withPrefixedPath("tool_fix/%s/".formatted(Registries.ITEM.getId(material.getItem()).getPath()));
        this.stack = stack.copy();
        this.stack.setDamage(this.stack.getMaxDamage() / 5);
        this.material = material;
        this.output = PolydexStack.of(stack.copy());
        this.outputStack = stack.copy();
        List<PolydexIngredient<?>> list = new ArrayList<>();
        for (var x : List.of(this.stack, material.copy())) {
            list.add(PolydexIngredient.of(Ingredient.ofItem(x.getItem()), x.getCount()));
        }
        this.ingredients = list;
    }

    @Override
    public Identifier identifier() {
        return this.key;
    }

    @Override
    public ItemStack typeIcon(ServerPlayerEntity serverPlayerEntity) {
        return Items.ANVIL.getDefaultStack();
    }

    @Override
    public ItemStack entryIcon(@Nullable PolydexEntry polydexEntry, ServerPlayerEntity serverPlayerEntity) {
        return this.stack.copy();
    }

    @Override
    public void createPage(@Nullable PolydexEntry polydexEntry, ServerPlayerEntity serverPlayerEntity, PageBuilder layout) {
        String[][] views = {
                {"X", "X", "X", "X", "X", "X", "X", "X", "X"},
                {"X", "X", "X", "X", "X", "X", "X", "X", "X"},
                {"X", "X", "A", "X", "B", "X", "C", "X", "X"},
                {"X", "X", "X", "X", "X", "X", "X", "X", "X"},
                {"X", "X", "X", "X", "X", "X", "X", "X", "X"},
        };
        for (int row = 0; row < views.length; row++) {
            for (int col = 0; col < views[row].length; col++) {
                layout.set(col, row, getViewStack(views[row][col]));
            }
        }
    }

    private ItemStack getViewStack(String s) {
        if (s.equals("X")) {
            return Items.WHITE_STAINED_GLASS_PANE.getDefaultStack();
        } else if (s.equals("A")) {
            return this.stack;
        } else if (s.equals("B")) {
            return this.material;
        } else if (s.equals("C")) {
            return this.outputStack;
        }
        return Items.BARRIER.getDefaultStack();
    }

    @Override
    public List<PolydexIngredient<?>> ingredients() {
        return this.ingredients;
    }

    @Override
    public List<PolydexCategory> categories() {
        return List.of(CATEGORY);
    }

    @Override
    public boolean isOwner(MinecraftServer minecraftServer, PolydexEntry polydexEntry) {
        return polydexEntry.isPartOf(this.output);
    }
}
