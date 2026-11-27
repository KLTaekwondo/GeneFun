package com.koole.geneFun.command;

import com.koole.geneFun.gene.Gene;
import com.koole.geneFun.gene.GeneRegistry;
import com.koole.geneFun.gene.Genome;
import com.koole.geneFun.item.GeneItems;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.List;

/** /genefun give [基因] [数量] */
public final class GeneCommand implements CommandExecutor, TabCompleter {

    private final Plugin plugin;

    public GeneCommand(Plugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("只能由玩家执行");
            return true;
        }
        if (args.length == 0 || !args[0].equalsIgnoreCase("give")) {
            player.sendMessage("用法：/genefun give <基因> [数量]");
            player.sendMessage("可用基因：" + ids());
            return true;
        }

        String geneId = args.length > 1 ? args[1] : "toxic";
        int index = GeneRegistry.indexOf(geneId);
        if (index < 0) {
            player.sendMessage("未知基因：" + geneId + "，可用：" + ids());
            return true;
        }

        int count = 1;
        if (args.length > 2) {
            try {
                count = Math.clamp(Integer.parseInt(args[2]), 1, 64);
            } catch (NumberFormatException e) {
                player.sendMessage("数量必须是数字");
                return true;
            }
        }

        int normal = GeneRegistry.indexOf("normal");
        Genome genome = new Genome(new int[]{index, index, normal, normal, normal, normal});
        for (int i = 0; i < count; i++) {
            player.getInventory().addItem(GeneItems.carrot(plugin, genome));
        }
        player.sendMessage("已获得 " + count + " 个基因胡萝卜（" + genome.describe() + "）");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("give");
        }
        if (args.length == 2) {
            List<String> result = new ArrayList<>();
            for (Gene gene : GeneRegistry.all()) {
                if (gene.id().startsWith(args[1])) {
                    result.add(gene.id());
                }
            }
            return result;
        }
        return List.of();
    }

    private String ids() {
        List<String> list = new ArrayList<>();
        for (Gene gene : GeneRegistry.all()) {
            list.add(gene.id());
        }
        return String.join(", ", list);
    }
}
