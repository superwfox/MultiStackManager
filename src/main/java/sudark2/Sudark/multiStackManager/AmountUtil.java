package sudark2.Sudark.multiStackManager;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class AmountUtil {

    public static final NamespacedKey AMOUNT_KEY = new NamespacedKey("MultiStack", "amount");
    public static final String LORE_SIGNATURE = "§0§k§r§r";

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
        meta.getPersistentDataContainer().set(AMOUNT_KEY, PersistentDataType.INTEGER, real);
        List<String> lore = meta.hasLore() ? new ArrayList<>(meta.getLore()) : new ArrayList<>();
        lore.removeIf(l -> l != null && l.startsWith(LORE_SIGNATURE));
        if (real > 64) {
            lore.add(LORE_SIGNATURE + "§7数量: §f" + real);
        }
        meta.setLore(lore.isEmpty() ? null : lore);
        stack.setItemMeta(meta);
        if (real > 64) {
            stack.setAmount(1);
        } else {
            stack.setAmount(real);
        }
    }

    public static void clearAmount(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) return;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return;
        meta.getPersistentDataContainer().remove(AMOUNT_KEY);
        if (meta.hasLore()) {
            List<String> lore = new ArrayList<>(meta.getLore());
            lore.removeIf(l -> l != null && l.startsWith(LORE_SIGNATURE));
            meta.setLore(lore.isEmpty() ? null : lore);
        }
        stack.setItemMeta(meta);
    }

    public static boolean isEligible(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) return false;
        Material m = stack.getType();
        if (m == Material.PLAYER_HEAD) return false;
        String n = m.name();
        if (n.endsWith("_BOAT") || n.endsWith("_CHEST_BOAT") || n.endsWith("_RAFT") || n.endsWith("_CHEST_RAFT")) return true;
        if (n.contains("MINECART")) return true;
        if (n.contains("BUCKET")) return true;
        if (m == Material.TOTEM_OF_UNDYING) return true;
        return m.getMaxStackSize() > 2;
    }

    public static boolean canAutoMergeOnPickup(ItemStack stack) {
        if (stack == null || stack.getType().isAir()) return false;
        Map<Enchantment, Integer> ench = stack.getEnchantments();
        if (ench != null && !ench.isEmpty()) return false;
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) return true;
        if (meta instanceof EnchantmentStorageMeta esm) {
            if (!esm.getStoredEnchants().isEmpty()) return false;
        }
        if (meta.hasLore()) {
            List<String> lore = meta.getLore();
            for (String l : lore) {
                if (l == null) continue;
                if (!l.startsWith(LORE_SIGNATURE)) return false;
            }
        }
        return true;
    }

    public static boolean similarIgnoringAmount(ItemStack a, ItemStack b) {
        if (a == null || b == null) return false;
        if (a.getType() != b.getType()) return false;
        ItemStack ca = a.clone();
        ItemStack cb = b.clone();
        ca.setAmount(1);
        cb.setAmount(1);
        stripOurLore(ca);
        stripOurLore(cb);
        clearPdcAmount(ca);
        clearPdcAmount(cb);
        return ca.isSimilar(cb);
    }

    private static void stripOurLore(ItemStack s) {
        ItemMeta m = s.getItemMeta();
        if (m == null) return;
        if (m.hasLore()) {
            List<String> lore = new ArrayList<>(m.getLore());
            lore.removeIf(l -> l != null && l.startsWith(LORE_SIGNATURE));
            m.setLore(lore.isEmpty() ? null : lore);
            s.setItemMeta(m);
        }
    }

    private static void clearPdcAmount(ItemStack s) {
        ItemMeta m = s.getItemMeta();
        if (m == null) return;
        m.getPersistentDataContainer().remove(AMOUNT_KEY);
        s.setItemMeta(m);
    }

    public static long addClamp(long a, long b) {
        long s = a + b;
        if (s > Integer.MAX_VALUE) return Integer.MAX_VALUE;
        if (s < 0) return Integer.MAX_VALUE;
        return s;
    }

    public static ItemStack makeWithAmount(Material material, int amount) {
        ItemStack s = new ItemStack(material, 1);
        setAmount(s, amount);
        return s;
    }
}
