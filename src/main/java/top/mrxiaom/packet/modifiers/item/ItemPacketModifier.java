package top.mrxiaom.packet.modifiers.item;

import com.github.retrooper.packetevents.PacketEventsAPI;
import com.github.retrooper.packetevents.event.*;
import com.github.retrooper.packetevents.protocol.entity.data.EntityData;
import com.github.retrooper.packetevents.protocol.entity.data.EntityDataTypes;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.protocol.packettype.PacketTypeCommon;
import com.github.retrooper.packetevents.protocol.player.Equipment;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.client.WrapperPlayClientCreativeInventoryAction;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityEquipment;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerEntityMetadata;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerSetSlot;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerWindowItems;
import org.jetbrains.annotations.NotNull;
import top.mrxiaom.packet.modifiers.item.api.ItemModifier;

import java.util.List;
import java.util.Optional;

public class ItemPacketModifier implements PacketListener {
    private final PacketEventsAPI<?> api;
    private final PacketListenerCommon listener;
    private ItemModifier itemModifier;
    private ItemPacketModifier(PacketEventsAPI<?> api, PacketListenerPriority priority) {
        this.api = api;
        listener = api.getEventManager().registerListener(this, priority);
    }

    public void dispose() {
        api.getEventManager().unregisterListener(listener);
    }

    public ItemModifier getItemModifier() {
        return itemModifier;
    }

    public ItemPacketModifier setItemModifier(ItemModifier itemModifier) {
        this.itemModifier = itemModifier;
        return this;
    }

    @Override
    public void onPacketReceive(@NotNull PacketReceiveEvent event) {
        if (itemModifier == null) return;
        User user = event.getUser();
        PacketTypeCommon type = event.getPacketType();
        if (type.equals(PacketType.Play.Client.CREATIVE_INVENTORY_ACTION)) {
            WrapperPlayClientCreativeInventoryAction packet = new WrapperPlayClientCreativeInventoryAction(event);
            ItemStack itemStack = packet.getItemStack();
            ItemStack newItem = itemModifier.restoreToServer(user, packet, itemStack);
            if (newItem != null) {
                packet.setItemStack(newItem);
                event.markForReEncode(true);
            }
        }
    }

    @Override
    public void onPacketSend(@NotNull PacketSendEvent event) {
        if (itemModifier == null) return;
        User user = event.getUser();
        PacketTypeCommon type = event.getPacketType();
        if (type.equals(PacketType.Play.Server.ENTITY_EQUIPMENT)) {
            WrapperPlayServerEntityEquipment packet = new WrapperPlayServerEntityEquipment(event);
            for (Equipment equipment : packet.getEquipment()) {
                ItemStack itemStack = equipment.getItem();
                if (itemStack.isEmpty()) continue;
                ItemStack newItem = itemModifier.applyToClient(user, packet, itemStack);
                if (newItem != null) {
                    equipment.setItem(newItem);
                    event.markForReEncode(true);
                }
            }
            return;
        }
        if (type.equals(PacketType.Play.Server.ENTITY_METADATA)) {
            WrapperPlayServerEntityMetadata packet = new WrapperPlayServerEntityMetadata(event);
            for (EntityData<?> obj : packet.getEntityMetadata()) {
                if (modifyEntityMetadata(obj, user, packet)) {
                    event.markForReEncode(true);
                }
            }
            return;
        }
        if (type.equals(PacketType.Play.Server.WINDOW_ITEMS)) {
            WrapperPlayServerWindowItems packet = new WrapperPlayServerWindowItems(event);
            List<ItemStack> items = packet.getItems();
            for (int i = 0; i < items.size(); i++) {
                ItemStack itemStack = items.get(i);
                if (itemStack.isEmpty()) continue;
                ItemStack newItem = itemModifier.applyToClient(user, packet, itemStack);
                if (newItem != null) {
                    items.set(i, newItem);
                    event.markForReEncode(true);
                }
            }
            ItemStack carriedItem = packet.getCarriedItem().orElse(null);
            if (carriedItem != null && !carriedItem.isEmpty()) {
                ItemStack newItem = itemModifier.applyToClient(user, packet, carriedItem);
                if (newItem != null) {
                    packet.setCarriedItem(newItem);
                    event.markForReEncode(true);
                }
            }
            return;
        }
        if (type.equals(PacketType.Play.Server.SET_SLOT)) {
            WrapperPlayServerSetSlot packet = new WrapperPlayServerSetSlot(event);
            ItemStack itemStack = packet.getItem();
            if (itemStack.isEmpty()) return;
            ItemStack newItem = itemModifier.applyToClient(user, packet, itemStack);
            if (newItem != null) {
                packet.setItem(newItem);
                event.markForReEncode(true);
            }
        }
    }

    @SuppressWarnings({"unchecked"})
    private boolean modifyEntityMetadata(EntityData<?> obj, User user, PacketWrapper<?> packet) {
        if (obj.getType().equals(EntityDataTypes.ITEMSTACK)) {
            EntityData<ItemStack> metadata = (EntityData<ItemStack>) obj;
            ItemStack itemStack = metadata.getValue();
            if (itemStack.isEmpty()) return false;
            ItemStack newItem = itemModifier.applyToClient(user, packet, itemStack);
            if (newItem != null) {
                metadata.setValue(newItem);
                return true;
            }
            return false;
        }
        if (obj.getType().equals(EntityDataTypes.OPTIONAL_ITEMSTACK)) {
            EntityData<Optional<ItemStack>> metadata = (EntityData<Optional<ItemStack>>) obj;
            ItemStack itemStack = metadata.getValue().orElse(null);
            if (itemStack == null || itemStack.isEmpty()) return false;
            ItemStack newItem = itemModifier.applyToClient(user, packet, itemStack);
            if (newItem != null) {
                metadata.setValue(Optional.of(newItem));
                return true;
            }
            return false;
        }
        return false;
    }

    public static ItemPacketModifier register(PacketEventsAPI<?> api) {
        return register(api, PacketListenerPriority.NORMAL);
    }

    public static ItemPacketModifier register(PacketEventsAPI<?> api, PacketListenerPriority priority) {
        return new ItemPacketModifier(api, priority);
    }
}
