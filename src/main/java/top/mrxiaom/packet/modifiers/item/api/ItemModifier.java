package top.mrxiaom.packet.modifiers.item.api;

import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import org.jetbrains.annotations.Nullable;

public interface ItemModifier {
    @Nullable
    default ItemStack applyToClient(User user, PacketWrapper<?> wrapper, ItemStack serverItem) {
        return null;
    }

    @Nullable
    default ItemStack restoreToServer(User user, PacketWrapper<?> wrapper, ItemStack clientItem) {
        return null;
    }
}
