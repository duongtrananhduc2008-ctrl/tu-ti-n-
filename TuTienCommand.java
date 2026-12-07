package com.tutien;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class TuTienCommand implements CommandExecutor, TabCompleter {
    private final TuTienPlugin plugin;
    private final CultivationManager mgr;

    public TuTienCommand(TuTienPlugin plugin) {
        this.plugin = plugin;
        this.mgr = plugin.manager();
    }

    private void msg(CommandSender s, String text, NamedTextColor c) {
        s.sendMessage(Component.text(text, c));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] a) {
        String sub = a.length == 0 ? "info" : a[0].toLowerCase();

        // --- lệnh admin ---
        if (sub.equals("set") || sub.equals("addexp")) {
            if (!sender.hasPermission("tutien.admin")) { msg(sender, "Không có quyền.", NamedTextColor.RED); return true; }
            if (a.length < 3) { msg(sender, "Dùng: /tutien set <người> <cảnh 1-20> <kỳ 1-4> | /tutien addexp <người> <số>", NamedTextColor.RED); return true; }
            Player t = Bukkit.getPlayerExact(a[1]);
            if (t == null) { msg(sender, "Người chơi không online.", NamedTextColor.RED); return true; }
            try {
                if (sub.equals("set")) {
                    CultivationManager.Data d = mgr.get(t);
                    d.realm = Math.max(1, Math.min(20, Integer.parseInt(a[2]))) - 1;
                    d.stage = a.length > 3 ? Math.max(1, Math.min(4, Integer.parseInt(a[3]))) - 1 : 0;
                    d.exp = 0;
                    mgr.save(t, d);
                    mgr.applyStats(t, true);
                    msg(sender, "Đã đặt " + t.getName() + " thành " + mgr.title(d), NamedTextColor.GREEN);
                } else {
                    mgr.addExp(t, Long.parseLong(a[2]));
                    msg(sender, "Đã cộng tu vi.", NamedTextColor.GREEN);
                }
            } catch (NumberFormatException ex) {
                msg(sender, "Số không hợp lệ.", NamedTextColor.RED);
            }
            return true;
        }

        if (!(sender instanceof Player p)) { msg(sender, "Lệnh này chỉ dành cho người chơi.", NamedTextColor.RED); return true; }

        switch (sub) {
            case "info" -> {
                CultivationManager.Data d = mgr.get(p);
                msg(p, "===== Tu Tiên =====", NamedTextColor.GOLD);
                msg(p, "Cảnh giới: " + mgr.title(d), NamedTextColor.YELLOW);
                msg(p, "Tu vi: " + d.exp + "/" + mgr.expNeeded(d.realm, d.stage), NamedTextColor.YELLOW);
                msg(p, "Giới có thể đến: " + mgr.worldName(d) + " trở xuống", NamedTextColor.YELLOW);
                msg(p, "Ngồi thiền: giữ Shift để hấp thu linh khí.", NamedTextColor.GRAY);
            }
            case "dotpha" -> mgr.breakthrough(p);
            case "gioi" -> {
                if (a.length < 2) { msg(p, "Dùng: /tutien gioi <hagioi|thuonggioi|tiengioi>", NamedTextColor.RED); return true; }
                World target = switch (a[1].toLowerCase()) {
                    case "hagioi" -> plugin.haGioi();
                    case "thuonggioi" -> Bukkit.getWorld(TuTienPlugin.THUONG_GIOI);
                    case "tiengioi" -> Bukkit.getWorld(TuTienPlugin.TIEN_GIOI);
                    default -> null;
                };
                if (target == null) { msg(p, "Giới không tồn tại.", NamedTextColor.RED); return true; }
                if (!plugin.canEnter(p, target.getName()) && !p.hasPermission("tutien.admin")) {
                    msg(p, "Cảnh giới chưa đủ để phi thăng lên giới này!", NamedTextColor.RED);
                    return true;
                }
                p.teleport(target.getSpawnLocation());
                msg(p, "Ngươi đã đến " + a[1] + ".", NamedTextColor.GREEN);
            }
            default -> msg(p, "Lệnh: info, dotpha, gioi", NamedTextColor.RED);
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender s, Command c, String l, String[] a) {
        List<String> out = new ArrayList<>();
        if (a.length == 1) {
            out.addAll(List.of("info", "dotpha", "gioi"));
            if (s.hasPermission("tutien.admin")) out.addAll(List.of("set", "addexp"));
        } else if (a.length == 2 && a[0].equalsIgnoreCase("gioi")) {
            out.addAll(List.of("hagioi", "thuonggioi", "tiengioi"));
        } else if (a.length == 2 && (a[0].equalsIgnoreCase("set") || a[0].equalsIgnoreCase("addexp"))) {
            Bukkit.getOnlinePlayers().forEach(p -> out.add(p.getName()));
        }
        return out;
    }
}
