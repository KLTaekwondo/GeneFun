package com.koole.geneFun;

import com.koole.geneFun.command.GeneCommand;
import com.koole.geneFun.crop.CropListener;
import com.koole.geneFun.crop.CropStore;
import com.koole.geneFun.crop.GrowthTask;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class GeneFun extends JavaPlugin {

    private CropStore store;

    @Override
    public void onEnable() {
        this.store = new CropStore(this);

        getServer().getPluginManager().registerEvents(new CropListener(this, store), this);
        new GrowthTask(store).runTaskTimer(this, GrowthTask.intervalTicks(), GrowthTask.intervalTicks());

        PluginCommand command = getCommand("genefun");
        if (command != null) {
            GeneCommand executor = new GeneCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }

        getLogger().info("GeneFun 已启用");
    }

    @Override
    public void onDisable() {
        getLogger().info("GeneFun 已关闭");
    }
}
