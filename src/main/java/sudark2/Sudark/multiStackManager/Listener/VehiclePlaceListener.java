package sudark2.Sudark.multiStackManager.Listener;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.Plugin;
import sudark2.Sudark.multiStackManager.AmountUtil;

public class VehiclePlaceListener implements Listener {

    private final Plugin plugin;

    public VehiclePlaceListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (e.useItemInHand() == org.bukkit.event.Event.Result.DENY) return;
        ItemStack item = e.getItem();
        if (item == null) return;
        if (!AmountUtil.hasAmount(item)) return;
        if (!isVehicle(item.getType())) return;

        Player p = e.getPlayer();
        EquipmentSlot hand = e.getHand();
        if (hand == null) return;
        int oldAmount = AmountUtil.getAmount(item);
        long newAmount = (long) oldAmount - 1L;

        Bukkit.getScheduler().runTask(plugin, () -> {
            PlayerInventory inv = p.getInventory();
            ItemStack current = hand == EquipmentSlot.OFF_HAND ? inv.getItemInOffHand() : inv.getItemInMainHand();
            if (current == null || current.getType().isAir()) {
                if (newAmount > 0) {
                    ItemStack rebuilt = item.clone();
                    AmountUtil.setAmount(rebuilt, newAmount);
                    if (hand == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(rebuilt);
                    else inv.setItemInMainHand(rebuilt);
                }
                return;
            }
            if (!AmountUtil.hasAmount(current)) return;
            if (current.getType() != item.getType()) return;
            AmountUtil.setAmount(current, newAmount);
            if (newAmount <= 0) {
                if (hand == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(null);
                else inv.setItemInMainHand(null);
            } else {
                if (hand == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(current);
                else inv.setItemInMainHand(current);
            }
        });
    }

    private boolean isVehicle(Material m) {
        String n = m.name();
        if (n.endsWith("_BOAT") || n.endsWith("_CHEST_BOAT") || n.endsWith("_RAFT") || n.endsWith("_CHEST_RAFT")) return true;
        return n.contains("MINECART");
    }
}
