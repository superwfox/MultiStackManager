package sudark2.Sudark.multiStackManager.Listener;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.Plugin;
import sudark2.Sudark.multiStackManager.AmountUtil;

public class FoodListener implements Listener {

    private final Plugin plugin;

    public FoodListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent e) {
        ItemStack live = e.getItem();
        if (!AmountUtil.hasAmount(live)) return;

        final Player p = e.getPlayer();
        final EquipmentSlot hand = e.getHand();
        final ItemStack snapshot = live.clone();
        final long next = (long) AmountUtil.getAmount(snapshot) - 1L;

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (next <= 0) return;
            PlayerInventory inv = p.getInventory();
            ItemStack rebuilt = snapshot.clone();
            rebuilt.setAmount(1);
            AmountUtil.setAmount(rebuilt, next);
            if (hand == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(rebuilt);
            else inv.setItemInMainHand(rebuilt);
        });
    }
}
