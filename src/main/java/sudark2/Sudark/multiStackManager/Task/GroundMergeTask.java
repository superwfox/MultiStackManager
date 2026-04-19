package sudark2.Sudark.multiStackManager.Task;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import sudark2.Sudark.multiStackManager.AmountUtil;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

public class GroundMergeTask extends BukkitRunnable {

    @Override
    public void run() {
        HashSet<UUID> handled = new HashSet<>();
        for (World w : Bukkit.getWorlds()) {
            for (Item item : w.getEntitiesByClass(Item.class)) {
                if (!item.isValid() || item.isDead()) continue;
                if (handled.contains(item.getUniqueId())) continue;
                ItemStack s = item.getItemStack();
                if (!AmountUtil.hasAmount(s)) continue;
                List<org.bukkit.entity.Entity> nearby = item.getNearbyEntities(0.5, 0.5, 0.5);
                for (org.bukkit.entity.Entity e : nearby) {
                    if (!(e instanceof Item other)) continue;
                    if (other.getUniqueId().equals(item.getUniqueId())) continue;
                    if (handled.contains(other.getUniqueId())) continue;
                    if (!other.isValid() || other.isDead()) continue;
                    ItemStack os = other.getItemStack();
                    if (!AmountUtil.hasAmount(os)) continue;
                    if (!AmountUtil.similarIgnoringAmount(s, os)) continue;

                    Item keep;
                    Item remove;
                    if (item.getTicksLived() >= other.getTicksLived()) {
                        keep = item;
                        remove = other;
                    } else {
                        keep = other;
                        remove = item;
                    }
                    long total = AmountUtil.addClamp(AmountUtil.getAmount(keep.getItemStack()), AmountUtil.getAmount(remove.getItemStack()));
                    ItemStack ks = keep.getItemStack();
                    AmountUtil.setAmount(ks, total);
                    keep.setItemStack(ks);
                    remove.remove();
                    handled.add(remove.getUniqueId());
                    handled.add(keep.getUniqueId());
                    if (remove == item) break;
                }
            }
        }
    }
}
