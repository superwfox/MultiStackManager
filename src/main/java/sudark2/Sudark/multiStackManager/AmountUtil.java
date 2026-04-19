package sudark2.Sudark.multiStackManager;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class AmountUtil {

    public static final NamespacedKey AMOUNT_KEY = new NamespacedKey("multistack", "amount");
    private static final String LORE_PREFIX = "§7数量: §f";

    private AmountUtil() {}

    public static boolean hasAmount(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) return false;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return false;
        return meta.getPersistentDataContainer().has(AMOUNT_KEY, PersistentDataType.INTEGER);
    }

    public static int getAmount(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) return 0;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return stack.getAmount();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        if (pdc.has(AMOUNT_KEY, PersistentDataType.INTEGER)) {
            Integer v = pdc.get(AMOUNT_KEY, PersistentDataType.INTEGER);
            return v == null ? stack.getAmount() : v;
        }
        return stack.getAmount();
    }

    public static void setAmount(ItemStack stack, long amount) {
        if (stack == null || stack.getType().isAir()) return;
        if (amount <= 0) {
            stack.setAmount(0);
            return;
        }
        int real = (int) Math.min(amount, Integer.MAX_VALUE);
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            stack.setAmount(Math.min(real, 64));
            return;
        }
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        boolean hadOurLore = lore.removeIf(AmountUtil::isOurLoreLine);
        if (real > 64) {
            pdc.set(AMOUNT_KEY, PersistentDataType.INTEGER, real);
            lore.add(LORE_PREFIX + real);
            meta.setLore(lore);
            stack.setItemMeta(meta);
            stack.setAmount(1);
        } else {
            pdc.remove(AMOUNT_KEY);
            if (lore.isEmpty()) {
                if (meta.hasLore()) meta.setLore(null);
            } else if (hadOurLore) {
                meta.setLore(lore);
            }
            stack.setItemMeta(meta);
            stack.setAmount(real);
        }
    }

    public static boolean isOurLoreLine(String line) {
        return line != null && line.contains("数量:");
    }

    public static boolean canAutoMergeOnPickup(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) return false;
        if (!stack.getEnchantments().isEmpty()) return false;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return true;
        if (meta instanceof EnchantmentStorageMeta esm && !esm.getStoredEnchants().isEmpty()) return false;
        if (meta.hasLore()) {
            for (String l : meta.getLore()) {
                if (l == null) continue;
                if (!isOurLoreLine(l)) return false;
            }
        }
        return true;
    }

    public static boolean similarIgnoringAmount(ItemStack a, ItemStack b) {
        if (a == null || b == null) return false;
        if (a.getType() != b.getType()) return false;
        ItemMeta ma = a.getItemMeta();
        ItemMeta mb = b.getItemMeta();
        if (ma == null && mb == null) return true;
        if (ma == null || mb == null) return false;
        if (!Objects.equals(ma.displayName(), mb.displayName())) return false;
        if (!ma.getEnchants().equals(mb.getEnchants())) return false;
        if (ma instanceof EnchantmentStorageMeta esa && mb instanceof EnchantmentStorageMeta esb) {
            if (!esa.getStoredEnchants().equals(esb.getStoredEnchants())) return false;
        }
        if (!userLore(ma).equals(userLore(mb))) return false;
        if (ma.hasCustomModelData() != mb.hasCustomModelData()) return false;
        if (ma.hasCustomModelData() && ma.getCustomModelData() != mb.getCustomModelData()) return false;
        if (ma instanceof Damageable da && mb instanceof Damageable db) {
            if (da.getDamage() != db.getDamage()) return false;
        }
        return true;
    }

    private static List<String> userLore(ItemMeta m) {
        if (!m.hasLore()) return Collections.emptyList();
        List<String> r = new ArrayList<>();
        for (String l : m.getLore()) {
            if (l == null || isOurLoreLine(l)) continue;
            r.add(l);
        }
        return r;
    }

    public static long addClamp(long a, long b) {
        long s = a + b;
        if (s > Integer.MAX_VALUE || s < 0) return Integer.MAX_VALUE;
        return s;
    }
}
