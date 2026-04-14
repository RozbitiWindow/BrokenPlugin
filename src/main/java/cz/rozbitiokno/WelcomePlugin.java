package cz.rozbitiokno;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.ScoreboardManager;

public class WelcomePlugin extends JavaPlugin implements Listener, CommandExecutor {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getCommand("gmc").setExecutor(this);
        getCommand("gmsp").setExecutor(this);
        getCommand("gma").setExecutor(this);
        getCommand("gms").setExecutor(this);
        getCommand("sethome").setExecutor(this);
        getCommand("home").setExecutor(this);
        getServer().getScheduler().scheduleSyncRepeatingTask(this, () -> {
            for (Player p : getServer().getOnlinePlayers()) {
                Location loc = p.getLocation();
                p.sendActionBar("§eX: §f" + loc.getBlockX() + " §eY: §f" + loc.getBlockY() + " §eZ: §f" + loc.getBlockZ());
                updateScoreboard(p);
            }
        }, 0L, 5L);
    }

    @EventHandler
    public void JoinMessage(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        event.setJoinMessage(null);
        player.sendMessage("§eWelcome §f§l" + player.getName() + " §rto server!");
        for (Player p : getServer().getOnlinePlayers()) {
            if (!p.equals(player)) {
                p.sendMessage("§a+ §f§l" + player.getName() + " §rjoin!");
            }
        }
    }

    @EventHandler
    public void QuitMessage(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        event.setQuitMessage(null);
        for (Player p : getServer().getOnlinePlayers()) {
            if (!p.equals(player)) {
                p.sendMessage("§c- §f§l" + player.getName() + " §rleft");
            }
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Players only!");
            return true;
        }

        if (command.getName().equalsIgnoreCase("sethome")) {
            Location loc = player.getLocation();
            getConfig().set("homes." + player.getUniqueId() + ".world", loc.getWorld().getName());
            getConfig().set("homes." + player.getUniqueId() + ".x", loc.getX());
            getConfig().set("homes." + player.getUniqueId() + ".y", loc.getY());
            getConfig().set("homes." + player.getUniqueId() + ".z", loc.getZ());
            getConfig().set("homes." + player.getUniqueId() + ".yaw", (double) loc.getYaw());
            getConfig().set("homes." + player.getUniqueId() + ".pitch", (double) loc.getPitch());
            saveConfig();
            player.sendMessage("§aHome nastaven!");
            return true;
        }

        if (command.getName().equalsIgnoreCase("home")) {
            String path = "homes." + player.getUniqueId();
            if (!getConfig().contains(path)) {
                player.sendMessage("§cNemáš nastavený home! Použij /sethome");
                return true;
            }
            String worldName = getConfig().getString(path + ".world");
            double x = getConfig().getDouble(path + ".x");
            double y = getConfig().getDouble(path + ".y");
            double z = getConfig().getDouble(path + ".z");
            float yaw = (float) getConfig().getDouble(path + ".yaw");
            float pitch = (float) getConfig().getDouble(path + ".pitch");
            Location home = new Location(getServer().getWorld(worldName), x, y, z, yaw, pitch);
            player.teleport(home);
            player.sendMessage("§aTeleported to home");
            return true;
        }

        if (!player.isOp()) {
            player.sendMessage("§cOnly operators, fool!");
            return true;
        }

        if (command.getName().equalsIgnoreCase("gmc")) {
            player.setGameMode(GameMode.CREATIVE);
            player.sendMessage("§eCreative mode set!");
        }
        if (command.getName().equalsIgnoreCase("gmsp")) {
            player.setGameMode(GameMode.SPECTATOR);
            player.sendMessage("§eSpectator mode set!");
        }
        if (command.getName().equalsIgnoreCase("gma")) {
            player.setGameMode(GameMode.ADVENTURE);
            player.sendMessage("§eAdventure mode set! (used by no one)");
        }
        if (command.getName().equalsIgnoreCase("gms")) {
            player.setGameMode(GameMode.SURVIVAL);
            player.sendMessage("§eSurvival mode set!");
        }
        return true;
    }

    private void updateScoreboard(Player p) {
        ScoreboardManager manager = getServer().getScoreboardManager();
        Scoreboard board = manager.getNewScoreboard();

        // sidebar
        Objective obj = board.registerNewObjective("main", "dummy", "§6§lBroken Craft");
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        int ticks = p.getStatistic(Statistic.PLAY_ONE_MINUTE);
        int minutes = (ticks / 20) / 60;
        int hours = minutes / 60;
        int mins = minutes % 60;

        obj.getScore("§7-----------").setScore(7);
        obj.getScore("§ePlayer: §f" + p.getName()).setScore(6);
        obj.getScore("§eHealth: §c" + (int) p.getHealth() + "❤").setScore(5);
        obj.getScore("§eGameMode: §f" + p.getGameMode()).setScore(4);
        obj.getScore("§eOnline: §f" + getServer().getOnlinePlayers().size()).setScore(3);
        obj.getScore("§eTime: §f" + hours + "h " + mins + "m").setScore(2);
        obj.getScore(" ").setScore(1);

        // tab list header/footer
        p.setPlayerListHeaderFooter("§6§lBroken Craft", "§eHealth: §c" + (int) p.getHealth() + "❤");

        // hp za jménem v tabu
        Objective tabObj = board.registerNewObjective("health", "dummy", "❤");
        tabObj.setDisplaySlot(DisplaySlot.PLAYER_LIST);
        for (Player online : getServer().getOnlinePlayers()) {
            tabObj.getScore(online.getName()).setScore((int) online.getHealth());
        }

        p.setScoreboard(board);
    }
}