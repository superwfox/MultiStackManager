package sudark2.Sudark.multiStackManager.Listener;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import sudark2.Sudark.multiStackManager.AmountUtil;

public class PickupListener implements Listener {

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        Item itemEntity = e.getItem();
        ItemStack ground = itemEntity.getItemStack();
        if (!AmountUtil.hasAmount(ground)) return;
        if (!AmountUtil.canAutoMergeOnPickup(ground)) return;

        e.setCancelled(true);

        long remaining = AmountUtil.getAmount(ground);
        Inventory inv = p.getInventory();
        ItemStack[] contents = inv.getContents();
        for (int i = 0; i < contents.length; i++) {
            if (remaining <= 0) break;
            ItemStack slot = contents[i];
            if (slot == null || slot.getType().isAir()) continue;
            if (!AmountUtil.hasAmount(slot)) continue;
            if (!AmountUtil.similarIgnoringAmount(slot, ground)) continue;
            long cur = AmountUtil.getAmount(slot);
            long space = (long) Integer.MAX_VALUE - cur;
            if (space <= 0) continue;
            long move = Math.min(space, remaining);
            AmountUtil.setAmount(slot, cur + move);
            inv.setItem(i, slot);
            remaining -= move;
        }

        if (remaining > 0) {
            int empty = inv.firstEmpty();
            if (empty != -1) {
                ItemStack place = ground.clone();
                AmountUtil.setAmount(place, remaining);
                inv.setItem(empty, place);
                remaining = 0;
            }
        }

        if (remaining <= 0) {
            itemEntity.remove();
        } else {
            ItemStack leftover = ground.clone();
            AmountUtil.setAmount(leftover, remaining);
            itemEntity.setItemStack(leftover);
        }

        ItemStack main = p.getInventory().getItemInMainHand();
        if (AmountUtil.hasAmount(main)) {
            p.sendActionBar(Component.text("§e数量: §f" + AmountUtil.getAmount(main)));
        }
    }
}
