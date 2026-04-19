package sudark2.Sudark.multiStackManager.Listener;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.Plugin;
import sudark2.Sudark.multiStackManager.AmountUtil;

public class TotemListener implements Listener {

    private final Plugin plugin;

    public TotemListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onResurrect(EntityResurrectEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        EquipmentSlot slot = e.getHand();
        if (slot == null) return;

        PlayerInventory inv = p.getInventory();
        ItemStack check = slot == EquipmentSlot.OFF_HAND ? inv.getItemInOffHand() : inv.getItemInMainHand();
        if (check == null || check.getType() != Material.TOTEM_OF_UNDYING) return;
        if (!AmountUtil.hasAmount(check)) return;
        int amt = AmountUtil.getAmount(check);
        if (amt <= 1) return;
        ItemStack snapshot = check.clone();
        long next = (long) amt - 1L;

        Bukkit.getScheduler().runTask(plugin, () -> {
            ItemStack rebuilt = snapshot.clone();
            AmountUtil.setAmount(rebuilt, next);
            if (slot == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(rebuilt);
            else inv.setItemInMainHand(rebuilt);
        });
    }
}
