package sudark2.Sudark.multiStackManager.Listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemMergeEvent;
import sudark2.Sudark.multiStackManager.AmountUtil;

public class ItemMergeListener implements Listener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMerge(ItemMergeEvent e) {
        if (AmountUtil.hasAmount(e.getEntity().getItemStack())
                || AmountUtil.hasAmount(e.getTarget().getItemStack())) {
            e.setCancelled(true);
        }
    }
}
