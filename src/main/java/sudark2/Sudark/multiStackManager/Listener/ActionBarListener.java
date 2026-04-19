package sudark2.Sudark.multiStackManager.Listener;

import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.inventory.ItemStack;
import sudark2.Sudark.multiStackManager.AmountUtil;

public class ActionBarListener implements Listener {

    @EventHandler
    public void onHeld(PlayerItemHeldEvent e) {
        Player p = e.getPlayer();
        ItemStack s = p.getInventory().getItem(e.getNewSlot());
        if (AmountUtil.hasAmount(s)) {
            p.sendActionBar(Component.text("§e数量: §f" + AmountUtil.getAmount(s)));
        }
    }
}
