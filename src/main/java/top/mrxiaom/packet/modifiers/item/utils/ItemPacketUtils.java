package top.mrxiaom.packet.modifiers.item.utils;

import com.github.retrooper.packetevents.protocol.component.ComponentTypes;
import com.github.retrooper.packetevents.protocol.component.builtin.item.ItemLore;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.nbt.*;
import com.github.retrooper.packetevents.protocol.player.ClientVersion;
import com.github.retrooper.packetevents.util.adventure.AdventureSerializer;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ItemPacketUtils {

    public static boolean isUseComponent(@NotNull ItemStack itemStack) {
        return itemStack.getVersion().isNewerThanOrEquals(ClientVersion.V_1_20_5);
    }

    @NotNull
    public static List<Component> getLore(
            @NotNull PacketWrapper<?> wrapper,
            @NotNull ItemStack itemStack
    ) {
        if (isUseComponent(itemStack)) {
            ItemLore itemLore = itemStack.getComponent(ComponentTypes.LORE).orElse(null);
            if (itemLore != null) {
                return itemLore.getLines();
            } else {
                return new ArrayList<>();
            }
        } else {
            NBTCompound nbt = itemStack.getNBT();
            NBTCompound display = nbt == null ? null : nbt.getCompoundTagOrNull("display");
            NBTList<NBTString> loreNbtList = display == null ? null : display.getStringListTagOrNull("Lore");
            if (loreNbtList != null) {
                AdventureSerializer serializer = AdventureSerializer.serializer(wrapper);
                List<Component> lore = new ArrayList<>();
                for (NBTString tag : loreNbtList.getTags()) {
                    lore.add(serializer.fromJson(tag.getValue()));
                }
                return lore;
            } else {
                return new ArrayList<>();
            }
        }
    }

    public static void setLore(
            @NotNull PacketWrapper<?> wrapper,
            @NotNull ItemStack itemStack,
            @NotNull List<Component> lore
    ) {
        if (isUseComponent(itemStack)) {
            itemStack.setComponent(ComponentTypes.LORE, new ItemLore(lore));
        } else {
            NBTCompound nbt = itemStack.getOrCreateTag();
            NBTCompound display = nbt.getCompoundTagOrNull("display");
            if (display == null) {
                display = new NBTCompound();
                nbt.setTag("display", display);
            }
            NBTList<NBTString> loreNbtList = new NBTList<>(NBTType.STRING);
            AdventureSerializer serializer = AdventureSerializer.serializer(wrapper);
            for (Component component : lore) {
                String tag = serializer.asJson(component);
                loreNbtList.addTag(new NBTString(tag));
            }
            display.setTag("Lore", loreNbtList);
        }
    }

    @Nullable
    public static Component getDisplayName(
            @NotNull PacketWrapper<?> wrapper,
            @NotNull ItemStack itemStack
    ) {
        if (isUseComponent(itemStack)) {
            return itemStack.getComponent(ComponentTypes.CUSTOM_NAME).orElse(null);
        } else {
            NBTCompound nbt = itemStack.getNBT();
            NBTCompound display = nbt == null ? null : nbt.getCompoundTagOrNull("display");
            NBTString nameNbt = display == null ? null : display.getStringTagOrNull("Name");
            if (nameNbt != null) {
                AdventureSerializer serializer = AdventureSerializer.serializer(wrapper);
                return serializer.fromJson(nameNbt.getValue());
            }
            return null;
        }
    }

    public static void setDisplayName(
            @NotNull PacketWrapper<?> wrapper,
            @NotNull ItemStack itemStack,
            @Nullable Component displayName
    ) {
        if (isUseComponent(itemStack)) {
            if (displayName != null) {
                itemStack.setComponent(ComponentTypes.CUSTOM_NAME, displayName);
            } else {
                itemStack.unsetComponent(ComponentTypes.CUSTOM_NAME);
            }
        } else {
            if (displayName != null) {
                NBTCompound nbt = itemStack.getOrCreateTag();
                NBTCompound display = nbt.getCompoundTagOrNull("display");
                if (display == null) {
                    display = new NBTCompound();
                    nbt.setTag("display", display);
                }
                AdventureSerializer serializer = AdventureSerializer.serializer(wrapper);
                display.setTag("Name", new NBTString(serializer.asJson(displayName)));
            } else {
                NBTCompound nbt = itemStack.getNBT();
                if (nbt == null) return;
                NBTCompound display = nbt.getCompoundTagOrNull("display");
                if (display == null) return;
                display.removeTag("Name");
            }
        }
    }

    public static Optional<NBTCompound> getCustomData(
            @NotNull PacketWrapper<?> wrapper,
            @NotNull ItemStack itemStack
    ) {
        if (isUseComponent(itemStack)) {
            return itemStack.getComponent(ComponentTypes.CUSTOM_DATA);
        } else {
            return Optional.ofNullable(itemStack.getNBT());
        }
    }

}
