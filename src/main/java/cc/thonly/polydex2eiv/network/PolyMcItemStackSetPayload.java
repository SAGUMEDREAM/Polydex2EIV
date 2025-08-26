package cc.thonly.polydex2eiv.network;

import cc.thonly.polydex2eiv.Polydex2EIV;
import cc.thonly.polydex2eiv.api.ItemViewServerModifier;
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
public class PolyMcItemStackSetPayload implements CustomPayload {
    public static final Identifier ID = Polydex2EIV.id("polymc_itemstack_set");
    public static final Id<PolyMcItemStackSetPayload> PACKET_ID = new Id<>(ID);
    public static final PacketCodec<RegistryByteBuf, PolyMcItemStackSetPayload> CODEC = PacketCodec.of(
            PolyMcItemStackSetPayload::write,
            PolyMcItemStackSetPayload::read
    );
    private final List<ItemStack> itemStacks;

    public PolyMcItemStackSetPayload(List<ItemStack> itemStacks) {
        this.itemStacks = itemStacks;
    }

    public static PolyMcItemStackSetPayload read(RegistryByteBuf buf) {
        try {
            List<ItemStack> dataResult = ItemStack.OPTIONAL_LIST_PACKET_CODEC.decode(buf);
            return new PolyMcItemStackSetPayload(dataResult);
        } catch (Exception e) {
            Polydex2EIV.LOGGER.error("Failed to decode ItemStackModifierSetPayload: ", e);
            return new PolyMcItemStackSetPayload(List.of());
        }
    }

    public void write(RegistryByteBuf buf) {
        try {
            ItemStack.OPTIONAL_LIST_PACKET_CODEC.encode(buf, this.itemStacks);
        } catch (Exception e) {
            Polydex2EIV.LOGGER.error("Failed to encode ItemStackModifierSetPayload: ", e);
        }
    }

    @Override
    public Id<? extends CustomPayload> getId() {
        return new Id<>(ID);
    }
}
