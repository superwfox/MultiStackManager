package sudark2.Sudark.multiStackManager;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import sudark2.Sudark.multiStackManager.Listener.ActionBarListener;
import sudark2.Sudark.multiStackManager.Listener.BlockPlaceListener;
import sudark2.Sudark.multiStackManager.Listener.BucketListener;
import sudark2.Sudark.multiStackManager.Listener.FurnaceListener;
import sudark2.Sudark.multiStackManager.Listener.ItemMergeListener;
import sudark2.Sudark.multiStackManager.Listener.PickupListener;
import sudark2.Sudark.multiStackManager.Listener.TotemListener;
import sudark2.Sudark.multiStackManager.Listener.VehiclePlaceListener;
import sudark2.Sudark.multiStackManager.Task.ActionBarTask;
import sudark2.Sudark.multiStackManager.Task.GroundMergeTask;

public final class MultiStackManager extends JavaPlugin {

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(new PickupListener(), this);
        Bukkit.getPluginManager().registerEvents(new ItemMergeListener(), this);
        Bukkit.getPluginManager().registerEvents(new BlockPlaceListener(this), this);
        Bukkit.getPluginManager().registerEvents(new VehiclePlaceListener(this), this);
        Bukkit.getPluginManager().registerEvents(new FurnaceListener(this), this);
        Bukkit.getPluginManager().registerEvents(new TotemListener(this), this);
        Bukkit.getPluginManager().registerEvents(new BucketListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ActionBarListener(), this);

        new GroundMergeTask().runTaskTimer(this, 5L, 5L);
        new ActionBarTask().runTaskTimer(this, 10L, 10L);
    }
}
