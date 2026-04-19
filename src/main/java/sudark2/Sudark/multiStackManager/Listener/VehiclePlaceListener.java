package sudark2.Sudark.multiStackManager.Listener;

import net.kyori.adventure.text.Component;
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
        ItemStack live = e.getItem();
        if (live == null) return;
        if (!AmountUtil.hasAmount(live)) return;
        if (!isVehicle(live.getType())) return;

        final Player p = e.getPlayer();
        final EquipmentSlot hand = e.getHand();
        if (hand == null) return;
        final ItemStack snapshot = live.clone();
        final long oldAmount = AmountUtil.getAmount(snapshot);
        final long newAmount = oldAmount - 1L;

        Bukkit.getScheduler().runTask(plugin, () -> {
            PlayerInventory inv = p.getInventory();
            if (newAmount <= 0) {
                if (hand == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(null);
                else inv.setItemInMainHand(null);
                return;
            }
            ItemStack rebuilt = snapshot.clone();
            rebuilt.setAmount(1);
            AmountUtil.setAmount(rebuilt, newAmount);
            if (hand == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(rebuilt);
            else inv.setItemInMainHand(rebuilt);
            p.sendActionBar(Component.text("§e数量: §f" + newAmount));
        });
    }

    private boolean isVehicle(Material m) {
        String n = m.name();
        if (n.endsWith("_BOAT") || n.endsWith("_CHEST_BOAT") || n.endsWith("_RAFT") || n.endsWith("_CHEST_RAFT")) return true;
        return n.contains("MINECART");
    }
}
