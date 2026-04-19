package sudark2.Sudark.multiStackManager.Listener;

import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.Furnace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.FurnaceBurnEvent;
import org.bukkit.event.inventory.FurnaceSmeltEvent;
import org.bukkit.inventory.FurnaceInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import sudark2.Sudark.multiStackManager.AmountUtil;

public class FurnaceListener implements Listener {

    private final Plugin plugin;

    public FurnaceListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onSmelt(FurnaceSmeltEvent e) {
        Block block = e.getBlock();
        if (!(block.getState() instanceof Furnace furnace)) return;
        FurnaceInventory inv = furnace.getInventory();
        ItemStack inputSnapshot = inv.getSmelting() == null ? null : inv.getSmelting().clone();

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!(block.getState() instanceof Furnace f)) return;
            FurnaceInventory fi = f.getInventory();

            if (inputSnapshot != null && AmountUtil.hasAmount(inputSnapshot)) {
                long next = (long) AmountUtil.getAmount(inputSnapshot) - 1L;
                if (next > 0) {
                    ItemStack rebuilt = inputSnapshot.clone();
                    rebuilt.setAmount(1);
                    AmountUtil.setAmount(rebuilt, next);
                    fi.setSmelting(rebuilt);
                } else {
                    fi.setSmelting(null);
                }
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBurn(FurnaceBurnEvent e) {
        ItemStack live = e.getFuel();
        if (!AmountUtil.hasAmount(live)) return;
        final ItemStack snapshot = live.clone();
        final long next = (long) AmountUtil.getAmount(snapshot) - 1L;
        final Block block = e.getBlock();

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!(block.getState() instanceof Furnace f)) return;
            FurnaceInventory fi = f.getInventory();
            if (next > 0) {
                ItemStack rebuilt = snapshot.clone();
                rebuilt.setAmount(1);
                AmountUtil.setAmount(rebuilt, next);
                fi.setFuel(rebuilt);
            } else {
                fi.setFuel(null);
            }
        });
    }
}
