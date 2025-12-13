package cc.thonly.polydex2eiv;

import cc.thonly.polydex2eiv.api.ItemViewRemoveModifier;
import cc.thonly.polydex2eiv.api.ItemViewServerModifier;
import cc.thonly.polydex2eiv.compat.Polydex2EIVCompatInit;
import cc.thonly.polydex2eiv.network.*;
import de.crafty.eiv.common.CommonEIVClient;
import de.crafty.eiv.common.recipe.ItemViewRecipes;
import eu.pb4.polydex.api.v1.recipe.PolydexEntry;
import eu.pb4.polydex.api.v1.recipe.PolydexPageUtils;
import eu.pb4.polydex.impl.PolydexImpl;
import eu.pb4.polymer.core.api.other.PolymerScreenHandlerUtils;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import eu.pb4.polymer.rsm.api.RegistrySyncUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import lombok.extern.slf4j.Slf4j;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.fluid.Fluid;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.*;

@Slf4j
@SuppressWarnings("unchecked")
public class Polydex2EIV implements ModInitializer {
    public static final String MOD_ID = "polydex2eiv";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static boolean FORCE_MODE = true;
    public static List<ItemStack> ITEM_STACKS = new ArrayList<>();
    public static List<ItemStack> REMOVED_ITEM_STACKS = new ArrayList<>();
    public static List<ItemStack> POLY_MC_STACKS = new ArrayList<>();
    private static MinecraftServer server;
    public static boolean JOINED_MODDED_SERVER = false;

    @Override
    public void onInitialize() {
        ItemViewRecipes instance = ItemViewRecipes.INSTANCE;
        try {
            Class<ItemViewRecipes> clazz = ItemViewRecipes.class;
            Field field = clazz.getDeclaredField("fluidItemMap");
            field.setAccessible(true);
            Object object = field.get(instance);
            HashMap<Fluid, Item> fluidItemMap = (HashMap<Fluid, Item>) object;
            for (Map.Entry<Fluid, Item> entry : fluidItemMap.entrySet()) {
                Item item = entry.getValue();
                RegistrySyncUtils.setServerEntry(Registries.ITEM, item);
            }
            ScreenHandlerType<?> screenHandlerType = Registries.SCREEN_HANDLER.get(Identifier.of("eiv:recipe_view"));
            if (screenHandlerType != null) {
                RegistrySyncUtils.setServerEntry(Registries.SCREEN_HANDLER, screenHandlerType);
            }
            if (FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT) {
                PolymerScreenHandlerUtils.registerType(CommonEIVClient.RECIPE_VIEW_MENU);
            }
            PolymerResourcePackUtils.addModAssets("eiv");
        } catch (Exception e) {
            log.error("Can't make reflection for EIV");
        }

        ServerLifecycleEvents.SERVER_STARTING.register(Polydex2EIV::setServer);

        PayloadTypeRegistry.playS2C().register(StackActionPayload.PACKET_ID, StackActionPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(StackActionPayload.PACKET_ID, StackActionPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(StackActionPayload.PACKET_ID, (payload, context) -> {
            ServerPlayerEntity player = context.player();
            Action action = payload.action();
            String stringId = payload.id();
            Identifier id = Identifier.of(stringId);
            Item item = Registries.ITEM.get(id);
            if (item == Items.AIR) {
                return;
            }
            ItemStack itemStack = item.getDefaultStack();
            PolydexEntry entry = PolydexImpl.getEntry(itemStack);
            if (entry == null) {
                entry = PolydexImpl.ITEM_ENTRIES.nonEmptyById().get(id);
            }
            if (entry != null) {
                if (action == Action.INPUT) {
                    PolydexPageUtils.openUsagesListUi(player, entry, null);
                } else if (action == Action.RESULT) {
                    PolydexPageUtils.openRecipeListUi(player, entry, null);
                }
            }
        });

        PayloadTypeRegistry.playS2C().register(ItemStackRemoverSetPayload.PACKET_ID, ItemStackRemoverSetPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(ItemStackRemoverSetPayload.PACKET_ID, ItemStackRemoverSetPayload.CODEC);

        PayloadTypeRegistry.playS2C().register(PolyMcItemStackSetPayload.PACKET_ID, PolyMcItemStackSetPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(PolyMcItemStackSetPayload.PACKET_ID, PolyMcItemStackSetPayload.CODEC);

        PayloadTypeRegistry.playC2S().register(ItemStackModifierSetPayload.PACKET_ID, ItemStackModifierSetPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(ItemStackModifierSetPayload.PACKET_ID, ItemStackModifierSetPayload.CODEC);

        PayloadTypeRegistry.playC2S().register(JoinPayload.PACKET_ID, JoinPayload.CODEC);
        PayloadTypeRegistry.playS2C().register(JoinPayload.PACKET_ID, JoinPayload.CODEC);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();

            if (ServerPlayNetworking.canSend(player, JoinPayload.PACKET_ID)) {
                ServerPlayNetworking.send(player, new JoinPayload());
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();

            if (ServerPlayNetworking.canSend(player, ItemStackModifierSetPayload.PACKET_ID)) {
                var stacks = ItemViewServerModifier.MODIFIER.invoker().get();
                ItemStackModifierSetPayload payload = new ItemStackModifierSetPayload(stacks);
                ServerPlayNetworking.send(player, payload);
            }
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();

            if (ServerPlayNetworking.canSend(player, ItemStackRemoverSetPayload.PACKET_ID)) {
                List<ItemStack> stacks = ItemViewRemoveModifier.ITEM_STACK_REMOVER.invoker().get();
                ItemStackRemoverSetPayload payload = new ItemStackRemoverSetPayload(stacks);
                ServerPlayNetworking.send(player, payload);
            }
        });
        PolydexRecipeViewImpl.bootstrap();
        Polydex2EIVCompatInit.bootstrap();

    }

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    public static void setServer(MinecraftServer server) {
        Polydex2EIV.server = server;
    }

    @Nullable
    public static MinecraftServer getServer() {
        return server;
    }
}