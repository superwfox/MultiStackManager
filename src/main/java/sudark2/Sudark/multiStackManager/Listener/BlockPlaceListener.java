package sudark2.Sudark.multiStackManager.Listener;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.Plugin;
import sudark2.Sudark.multiStackManager.AmountUtil;

public class BlockPlaceListener implements Listener {

    private final Plugin plugin;

    public BlockPlaceListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent e) {
        Player p = e.getPlayer();
        EquipmentSlot hand = e.getHand();
        ItemStack handItem = e.getItemInHand();
        if (!AmountUtil.hasAmount(handItem)) return;
        int oldAmount = AmountUtil.getAmount(handItem);
        long newAmount = (long) oldAmount - 1L;

        Bukkit.getScheduler().runTask(plugin, () -> {
            PlayerInventory inv = p.getInventory();
            ItemStack current = hand == EquipmentSlot.OFF_HAND ? inv.getItemInOffHand() : inv.getItemInMainHand();
            if (current == null || current.getType().isAir()) {
                if (newAmount > 0) {
                    ItemStack rebuilt = handItem.clone();
                    AmountUtil.setAmount(rebuilt, newAmount);
                    if (hand == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(rebuilt);
                    else inv.setItemInMainHand(rebuilt);
                }
                return;
            }
            if (!AmountUtil.hasAmount(current)) return;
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
}
