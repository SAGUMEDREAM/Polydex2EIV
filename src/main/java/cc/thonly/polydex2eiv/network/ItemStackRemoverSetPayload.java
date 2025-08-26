package cc.thonly.polydex2eiv.network;

import cc.thonly.polydex2eiv.Polydex2EIV;
import cc.thonly.polydex2eiv.api.ItemViewRemoveModifier;
import eu.pb4.polymer.core.api.item.PolymerItemUtils;
import lombok.Getter;
import net.minecraft.item.ItemStack;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import xyz.nucleoid.packettweaker.PacketContext;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ItemStackRemoverSetPayload implements CustomPayload {
    public static final Identifier ID = Polydex2EIV.id("itemstack_remover_set");
    public static final Id<ItemStackRemoverSetPayload> PACKET_ID = new Id<>(ID);
    public static final PacketCodec<RegistryByteBuf, ItemStackRemoverSetPayload> CODEC = PacketCodec.of(
            ItemStackRemoverSetPayload::write,
            ItemStackRemoverSetPayload::read
    );
    private final List<ItemStack> itemStacks;

    public ItemStackRemoverSetPayload(List<ItemStack> itemStacks) {
        this.itemStacks = itemStacks;
    }

    public static ItemStackRemoverSetPayload read(RegistryByteBuf buf) {
        try {
            List<ItemStack> dataResult = ItemStack.OPTIONAL_LIST_PACKET_CODEC.decode(buf);
            return new ItemStackRemoverSetPayload(dataResult);
        } catch (Exception e) {
            Polydex2EIV.LOGGER.error("Failed to decode ItemStackModifierSetPayload: ", e);
            return new ItemStackRemoverSetPayload(List.of());
        }
    }

    public void write(RegistryByteBuf buf) {
        List<ItemStack> stacks = ItemViewRemoveModifier.ITEM_STACK_REMOVER.invoker().get();
        List<ItemStack> modifiedStacks = new ArrayList<>();
        PacketContext ctx = PacketContext.create(buf.getRegistryManager());
        for (ItemStack stack : stacks) {
            if (PolymerItemUtils.isPolymerServerItem(stack, ctx)) {
                modifiedStacks.add(PolymerItemUtils.getClientItemStack(stack, ctx));
            }
        }
        try {
            ItemStack.OPTIONAL_LIST_PACKET_CODEC.encode(buf, modifiedStacks);
        } catch (Exception e) {
            Polydex2EIV.LOGGER.error("Failed to encode ItemStackModifierSetPayload: ", e);
        }
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return new Id<>(ID);
    }
}
