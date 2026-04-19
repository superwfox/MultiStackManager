package sudark2.Sudark.multiStackManager.Task;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import sudark2.Sudark.multiStackManager.AmountUtil;

public class ActionBarTask extends BukkitRunnable {

    @Override
    public void run() {
        for (Player p : Bukkit.getOnlinePlayers()) {
            ItemStack main = p.getInventory().getItemInMainHand();
            if (AmountUtil.hasAmount(main)) {
                int amt = AmountUtil.getAmount(main);
                p.sendActionBar(Component.text("§e数量: §f" + amt));
            }
        }
    }
}
