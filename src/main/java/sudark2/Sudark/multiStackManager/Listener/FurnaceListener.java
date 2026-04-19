package sudark2.Sudark.multiStackManager.Listener;

import org.bukkit.Bukkit;
import org.bukkit.block.Block;
import org.bukkit.block.Furnace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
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
        ItemStack resultTemplate = e.getResult() == null ? null : e.getResult().clone();

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!(block.getState() instanceof Furnace f)) return;
            FurnaceInventory fi = f.getInventory();

            if (inputSnapshot != null && AmountUtil.hasAmount(inputSnapshot)) {
                int prev = AmountUtil.getAmount(inputSnapshot);
                long next = (long) prev - 1L;
                ItemStack cur = fi.getSmelting();
                if (next > 0) {
                    ItemStack rebuilt = inputSnapshot.clone();
                    AmountUtil.setAmount(rebuilt, next);
                    fi.setSmelting(rebuilt);
                } else if (cur != null && AmountUtil.hasAmount(cur)) {
                    fi.setSmelting(null);
                }
            }

            ItemStack result = fi.getResult();
            if (result != null && !result.getType().isAir() && resultTemplate != null) {
                if (AmountUtil.hasAmount(result)) return;
                int stackAmt = result.getAmount();
                ItemStack promoted = result.clone();
                promoted.setAmount(1);
                AmountUtil.setAmount(promoted, stackAmt);
                fi.setResult(promoted);
            }
        });
    }
}
