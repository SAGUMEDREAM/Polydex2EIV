package cc.thonly.polydex2eiv.compat;

import cc.thonly.polydex2eiv.network.PolyMcItemStackSetPayload;
import eu.pb4.polymer.core.api.item.PolymerItem;
import eu.pb4.polymer.core.api.item.PolymerItemUtils;
import io.github.theepicblock.polymc.PolyMc;
import io.github.theepicblock.polymc.api.PolyMap;
import io.github.theepicblock.polymc.api.item.ItemLocation;
import io.github.theepicblock.polymc.api.item.ItemPoly;
import lombok.extern.slf4j.Slf4j;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.stream.Stream;

@Slf4j
@SuppressWarnings("deprecation")
public class PolyMcCompatInit {
    public static void bootstrap() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            if (FabricLoader.getInstance().isModLoaded("polymc-extra")) {
                return;
            }

            if (ServerPlayNetworking.canSend(player, PolyMcItemStackSetPayload.PACKET_ID)) {
                try {
                    CompletableFuture.supplyAsync(()-> {
                        PolyMap polyMap = PolyMc.getMainMap();
                        Stream<Item> stream = Registries.ITEM.stream();
                        List<ItemStack> results = new ArrayList<>();
                        List<Item> polyMcItems = stream
                                .filter(item -> !(item instanceof PolymerItem))
                                .toList();
                        for (Item polyMcItem : polyMcItems) {
                            Identifier strId = Registries.ITEM.getId(polyMcItem);
                            ItemPoly itemPoly = polyMap.getItemPoly(polyMcItem);
                            if (itemPoly == null) continue;
                            ItemStack clientItem = itemPoly.getClientItem(polyMcItem.getDefaultStack(), player, ItemLocation.INVENTORY);
                            if (clientItem == null) continue;
                            NbtComponent nbtComponent = clientItem.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(new NbtCompound()));
                            NbtComponent apply = nbtComponent.apply(nbtCompound -> {
                                NbtCompound polyMcCompound = new NbtCompound();
                                polyMcCompound.putString("id", strId.toString());
                                nbtCompound.put("PolyMcOriginal", polyMcCompound);
                            });
                            clientItem.set(DataComponentTypes.CUSTOM_DATA, apply);
                            results.add(clientItem);
                        }
                        return results;
                    }).thenAccept(results -> {
                        server.execute(() -> {
                            ServerPlayNetworking.send(player, new PolyMcItemStackSetPayload(results));
                        });
                    });
                } catch (Exception e) {
                    log.error("Can't send polymc packet to client");
                }

            }
        });
    }
}
