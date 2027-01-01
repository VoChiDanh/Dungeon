package net.danh.dungeon.util;

import java.io.File;
import java.io.IOException;
import net.danh.dungeon.Dungeon;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;

public final class SinceDungeonImporter {

    private SinceDungeonImporter() {
    }

    public static int importFromFolder(@NotNull Dungeon plugin, @NotNull File sourceDir) {
        if (!sourceDir.exists() || !sourceDir.isDirectory()) {
            return 0;
        }
        File[] files = sourceDir.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null || files.length == 0) {
            return 0;
        }

        File targetDir = new File(plugin.getDataFolder(), "arenas");
        if (!targetDir.exists()) {
            targetDir.mkdirs();
        }

        int count = 0;
        for (File srcFile : files) {
            YamlConfiguration src = YamlConfiguration.loadConfiguration(srcFile);
            String id = srcFile.getName().replace(".yml", "").toLowerCase();
            YamlConfiguration dst = new YamlConfiguration();

            dst.set("id", id);
            dst.set("display-name", "<gold>" + id + "</gold>");
            dst.set("icon", "IRON_SWORD");
            dst.set("enabled", true);
            dst.set("public", src.getBoolean("public", true));

            String templateWorld = src.getString("template-world", "");
            if (!templateWorld.isEmpty()) {
                dst.set("instance-mode", "WORLD_BASED");
                dst.set("world-template", templateWorld);
            } else {
                dst.set("instance-mode", "SCHEMATIC_BASED");
                dst.set("schematic-file", id + ".schem");
            }

            ConfigurationSection srcSettings = src.getConfigurationSection("settings");
            ConfigurationSection dstSettings = dst.createSection("settings");
            ConfigurationSection dstRules = dst.createSection("rules");

            if (srcSettings != null) {
                dstSettings.set("min-players", 1);
                dstSettings.set("max-players", srcSettings.getInt("max-players", 4));
                dstSettings.set("time-limit-seconds", 600);
                dstSettings.set("lives-per-player", 3);
                dstSettings.set("cooldown-seconds", srcSettings.getInt("cooldown-seconds", 0));
                dstSettings.set("required-lives-to-join", srcSettings.getInt("required-lives-to-join", 0));
                dstSettings.set("lives-deducted-per-death", srcSettings.getInt("lives-deducted-per-death", 1));
                dstSettings.set("lives-deducted-on-leave", srcSettings.getInt("lives-deducted-on-leave", 0));
                dstSettings.set("lives-deducted-on-fail", srcSettings.getInt("lives-deducted-on-fail", 0));
                dstSettings.set("lives-deducted-on-clear", srcSettings.getInt("lives-deducted-on-clear", 0));
                dstSettings.set("death-action", srcSettings.getString("death-action", "RESPAWN"));
                dstSettings.set("kick-delay-after-finish", srcSettings.getInt("kick-delay-after-finish", 10));
                dstSettings.set("force-daylight-and-clear-weather", srcSettings.getBoolean("force-daylight-and-clear-weather", true));
                dstSettings.set("randomize-stages", srcSettings.getBoolean("randomize-stages", false));
                dstSettings.set("cooldown-on-leave", srcSettings.getBoolean("cooldown-on-leave", false));

                if (srcSettings.isConfigurationSection("commands")) {
                    dstSettings.set("commands", srcSettings.getConfigurationSection("commands"));
                }

                dstRules.set("allow-block-break", false);
                dstRules.set("allow-block-place", false);
                dstRules.set("allow-pvp", false);
                dstRules.set("keep-inventory-on-death", srcSettings.getBoolean("keep-inventory-on-death", true));
                dstRules.set("allow-hunger", true);
                dstRules.set("save-and-restore-inventory", srcSettings.getBoolean("save-and-restore-stats", false));
                dstRules.set("block-ender-pearls", srcSettings.getBoolean("block-ender-pearls", true));
                dstRules.set("prevent-item-dropping", srcSettings.getBoolean("prevent-item-dropping", true));
                dstRules.set("clear-mob-drops", srcSettings.getBoolean("clear-mob-drops", true));
            }

            if (src.isConfigurationSection("conditions")) {
                ConfigurationSection reqs = dst.createSection("requirements");
                ConfigurationSection srcConds = src.getConfigurationSection("conditions");
                if (srcConds != null) {
                    for (String key : srcConds.getKeys(false)) {
                        ConfigurationSection c = srcConds.getConfigurationSection(key);
                        if (c == null) continue;
                        ConfigurationSection r = reqs.createSection(key);
                        r.set("provider", "PLACEHOLDER");
                        r.set("check", c.getString("check", ""));
                        r.set("message", c.getString("msg", ""));
                    }
                }
            }

            if (src.isConfigurationSection("rewards")) {
                dst.set("rewards", src.getConfigurationSection("rewards"));
            }

            if (src.isConfigurationSection("stages")) {
                dst.set("stages", src.getConfigurationSection("stages"));
            }

            try {
                dst.save(new File(targetDir, id + ".yml"));
                count++;
            } catch (IOException ignored) {
            }
        }
        return count;
    }
}
