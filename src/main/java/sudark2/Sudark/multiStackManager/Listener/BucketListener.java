package sudark2.Sudark.multiStackManager.Listener;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerBucketEmptyEvent;
import org.bukkit.event.player.PlayerBucketFillEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.Plugin;
import sudark2.Sudark.multiStackManager.AmountUtil;

public class BucketListener implements Listener {

    private final Plugin plugin;

    public BucketListener(Plugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEmpty(PlayerBucketEmptyEvent e) {
        Player p = e.getPlayer();
        EquipmentSlot hand = e.getHand();
        ItemStack original = e.getBucket() == null ? null : new ItemStack(e.getBucket());
        ItemStack handItem = hand == EquipmentSlot.OFF_HAND ? p.getInventory().getItemInOffHand() : p.getInventory().getItemInMainHand();
        if (!AmountUtil.hasAmount(handItem)) return;
        ItemStack snapshot = handItem.clone();
        int amt = AmountUtil.getAmount(snapshot);
        long next = (long) amt - 1L;

        Bukkit.getScheduler().runTask(plugin, () -> {
            PlayerInventory inv = p.getInventory();
            if (next > 0) {
                ItemStack rebuilt = snapshot.clone();
                AmountUtil.setAmount(rebuilt, next);
                if (hand == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(rebuilt);
                else inv.setItemInMainHand(rebuilt);
            } else {
                if (hand == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(null);
                else inv.setItemInMainHand(null);
            }
            giveOrDrop(p, AmountUtil.makeWithAmount(Material.BUCKET, 1));
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFill(PlayerBucketFillEvent e) {
        Player p = e.getPlayer();
        EquipmentSlot hand = e.getHand();
        ItemStack handItem = hand == EquipmentSlot.OFF_HAND ? p.getInventory().getItemInOffHand() : p.getInventory().getItemInMainHand();
        if (!AmountUtil.hasAmount(handItem)) return;
        if (handItem.getType() != Material.BUCKET) return;
        ItemStack snapshot = handItem.clone();
        Material filled = e.getItemStack() == null ? null : e.getItemStack().getType();
        int amt = AmountUtil.getAmount(snapshot);
        long next = (long) amt - 1L;

        Bukkit.getScheduler().runTask(plugin, () -> {
            PlayerInventory inv = p.getInventory();
            if (next > 0) {
                ItemStack rebuilt = snapshot.clone();
                AmountUtil.setAmount(rebuilt, next);
                if (hand == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(rebuilt);
                else inv.setItemInMainHand(rebuilt);
            } else {
                if (hand == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(null);
                else inv.setItemInMainHand(null);
            }
            if (filled != null && filled != Material.BUCKET) {
                giveOrDrop(p, AmountUtil.makeWithAmount(filled, 1));
            }
        });
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onConsume(PlayerItemConsumeEvent e) {
        ItemStack consumed = e.getItem();
        if (consumed == null) return;
        if (consumed.getType() != Material.MILK_BUCKET) return;
        if (!AmountUtil.hasAmount(consumed)) return;
        Player p = e.getPlayer();
        EquipmentSlot hand = e.getHand();
        ItemStack snapshot = consumed.clone();
        int amt = AmountUtil.getAmount(snapshot);
        long next = (long) amt - 1L;

        Bukkit.getScheduler().runTask(plugin, () -> {
            PlayerInventory inv = p.getInventory();
            if (next > 0) {
                ItemStack rebuilt = snapshot.clone();
                AmountUtil.setAmount(rebuilt, next);
                if (hand == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(rebuilt);
                else inv.setItemInMainHand(rebuilt);
            } else {
                if (hand == EquipmentSlot.OFF_HAND) inv.setItemInOffHand(null);
                else inv.setItemInMainHand(null);
            }
            giveOrDrop(p, AmountUtil.makeWithAmount(Material.BUCKET, 1));
        });
    }

    private void giveOrDrop(Player p, ItemStack incoming) {
        if (incoming == null || incoming.getType().isAir()) return;
        long remaining = AmountUtil.getAmount(incoming);
        Inventory inv = p.getInventory();
        ItemStack[] contents = inv.getContents();
        for (int i = 0; i < contents.length; i++) {
            if (remaining <= 0) break;
            ItemStack slot = contents[i];
            if (slot == null || slot.getType().isAir()) continue;
            if (!AmountUtil.hasAmount(slot)) continue;
            if (!AmountUtil.similarIgnoringAmount(slot, incoming)) continue;
            long cur = AmountUtil.getAmount(slot);
            long space = (long) Integer.MAX_VALUE - cur;
            if (space <= 0) continue;
            long move = Math.min(space, remaining);
            AmountUtil.setAmount(slot, cur + move);
            inv.setItem(i, slot);
            remaining -= move;
        }
        if (remaining > 0) {
            int empty = inv.firstEmpty();
            if (empty != -1) {
                ItemStack place = incoming.clone();
                AmountUtil.setAmount(place, remaining);
                inv.setItem(empty, place);
                remaining = 0;
            }
        }
        if (remaining > 0) {
            Location loc = p.getLocation();
            ItemStack drop = incoming.clone();
            AmountUtil.setAmount(drop, remaining);
            Item dropped = p.getWorld().dropItem(loc, drop);
            dropped.setPickupDelay(20);
        }
    }
}
