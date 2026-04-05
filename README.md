# ItemPacketModifier

想要临时添加 Lore 到物品中，使其仅在客户端显示吗？临时修改物品发包来实现这个功能！

使用这个依赖库，可以监听发送的网络包和接收的网络包中的物品，并对其进行修改，一些使用场景如下：
+ 灵魂绑定插件，需要在物品上显示绑定 Lore，但是一些信息可能会经常变动，比如解绑等等。如果直接添加真实的 Lore 到物品中，会出现后期难以对其修改的问题。
+ 物品属性插件，需要再物品上显示自定义属性的描述。同上，如果直接添加真实的 Lore，在不重建 Lore 的情况下，会出现属性变动后，后期难以对其修改的问题。

## 快速开始

> 暂未正式发布，请先自行克隆仓库，发布到本地仓库使用。尽请期待。

```kotlin
repositories {
    mavenCentral()
}
dependencies {
    implementation("top.mrxiaom.packets:item-modifier:${VERSION}")
}
// 可选: 将这个依赖库打包到你的插件里面
tasks {
    shadowJar {
        configurations.add(project.configurations.runtimeClasspath.get())
        mapOf(
            "top.mrxiaom.packet" to "packet",
        ).forEach { (original, target) ->
            relocate(original, "your.package.here.libs.$target")
        }
    }
}
```

## 增加虚拟 Lore 示例

```java
import com.github.retrooper.packetevents.PacketEventsAPI;
import com.github.retrooper.packetevents.protocol.item.ItemStack;
import com.github.retrooper.packetevents.protocol.nbt.NBTCompound;
import com.github.retrooper.packetevents.protocol.player.User;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.Nullable;
import top.mrxiaom.packet.modifiers.item.ItemPacketModifier;
import top.mrxiaom.packet.modifiers.item.api.ItemModifier;
import top.mrxiaom.packet.modifiers.item.utils.ItemPacketUtils;

import java.util.ArrayList;
import java.util.List;

public class ItemModifierExample implements ItemModifier {
    private static final String ADDED_FLAG = "MyCustomLoreFlag";
    private final ItemPacketModifier modifier;
    public ItemModifierExample(PacketEventsAPI<?> api) {
        this.modifier = ItemPacketModifier
                .register(api)
                .setItemModifier(this);
    }

    public void dispose() {
        // 插件卸载之前，需要调用 dispose 注销网络包监听器
        modifier.dispose();
    }

    @Override
    public @Nullable ItemStack applyToClient(User user, PacketWrapper<?> wrapper, ItemStack serverItem) {
        // applyToClient 会在服务端发送物品给客户端时调用
        // 返回 null 代表不修改这个物品
        // 返回 serverItem 代表修改这个物品
        NBTCompound nbt = ItemPacketUtils.getCustomData(serverItem).orElse(null);
        if (nbt == null) {
            return null;
        }
        // TODO: 获取需要的 nbt，在条件满足时，读取 Lore，然后对 Lore 进行修改
        List<Component> lore = ItemPacketUtils.getLore(wrapper, serverItem);

        // 对额外添加的 Lore 行，最外层添加 insertion 字段，用于在后续恢复时删除
        lore.add(Component.text("example").insertion(ADDED_FLAG));

        ItemPacketUtils.setLore(wrapper, serverItem, lore);
        return serverItem;
    }

    @Override
    public @Nullable ItemStack restoreToServer(User user, PacketWrapper<?> wrapper, ItemStack clientItem) {
        // restoreToServer 会在客户端发送物品给服务端时调用，用于兼容客户端 创造模式 将物品发送回来的情况
        List<Component> lore = ItemPacketUtils.getLore(wrapper, clientItem);
        if (lore.isEmpty()) {
            return null;
        }
        List<Component> newLore = new ArrayList<>();
        for (Component component : lore) {
            if (ADDED_FLAG.equals(component.insertion())) {
                // 如果某 Lore 行的 insertion 符合我们之前添加的标记，则删除这一行
                continue;
            }
            newLore.add(component);
        }
        ItemPacketUtils.setLore(wrapper, clientItem, newLore);
        return clientItem;
    }
}
```
