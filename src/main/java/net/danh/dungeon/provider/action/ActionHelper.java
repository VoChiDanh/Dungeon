package net.danh.dungeon.provider.action;

import io.lumine.mythic.bukkit.MythicBukkit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ThreadLocalRandom;
import net.danh.dungeon.Dungeon;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.mob.DungeonMobSpec;
import net.danh.dungeon.util.SoundUtil;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ActionHelper {

    private ActionHelper() {
    }

    public static void sendStartMessages(@NotNull StageActionContext context, @NotNull ConfigurationSection config) {
        if (config.isList("start_message")) {
            List<String> lines = config.getStringList("start_message");
            for (Player p : context.getAllOnlinePlayers()) {
                for (String line : lines) {
                    p.sendMessage(TextUtil.parse(line));
                }
            }
        } else {
            String single = config.getString("start_message", "");
            if (!single.isEmpty()) {
                for (Player p : context.getAllOnlinePlayers()) {
                    p.sendMessage(TextUtil.parse(single));
                }
            }
        }
    }

    public static int computeScaledAmount(@NotNull StageActionContext context, int baseAmount, boolean scaleWithParty) {
        if (!scaleWithParty || !context.getPlugin().getConfigManager().isPartyMobScalingEnabled()) {
            return Math.max(1, baseAmount);
        }
        int players = Math.max(1, context.getOnlineAlivePlayers().size());
        double extra = (players - 1) * context.getPlugin().getConfigManager().getPartyMobScalingPerPlayer();
        return Math.max(1, (int) Math.round(baseAmount * (1.0 + extra)));
    }

    public static void spawnMobOrMythic(
            @NotNull StageActionContext context,
            @NotNull Location loc,
            @NotNull String mobSpec,
            @Nullable String customName,
            boolean isBaby,
            @NotNull List<String> attributes,
            @NotNull List<String> equipment
    ) {
        if (mobSpec.toUpperCase().startsWith("MYTHIC:")) {
            String[] parts = mobSpec.split(":");
            String id = parts.length >= 2 ? parts[1].trim() : "";
            int level = parts.length >= 3 ? parseAmount(parts[2]) : 1;
            if (!id.isEmpty()) {
                spawnMythicMob(context, loc, id, level);
            }
            return;
        }
        spawnVanillaMob(context, loc, mobSpec, customName, isBaby, attributes, equipment);
    }

    @Nullable
    public static Entity spawnVanillaMob(
            @NotNull StageActionContext context,
            @NotNull Location loc,
            @NotNull String mobTypeName,
            @Nullable String customName,
            boolean isBaby,
            @NotNull List<String> attributes,
            @NotNull List<String> equipment
    ) {
        EntityType type;
        try {
            type = EntityType.valueOf(mobTypeName.toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
        if (loc.getWorld() == null) {
            return null;
        }
        Entity entity = loc.getWorld().spawnEntity(loc, type);
        if (customName != null && !customName.isEmpty()) {
            entity.customName(TextUtil.parse(customName));
            entity.setCustomNameVisible(true);
        }
        if (entity instanceof Ageable ageable && isBaby) {
            ageable.setBaby();
        }
        if (entity instanceof LivingEntity living) {
            applyAttributes(living, attributes);
            applyEquipment(living, equipment);
        }
        context.getSession().addAliveMob(entity.getUniqueId());
        return entity;
    }

    @NotNull
    public static CompletableFuture<Optional<Entity>> spawnMythicMob(
            @NotNull StageActionContext context,
            @NotNull Location loc,
            @NotNull String mythicId,
            int level
    ) {
        var providerOpt = context.getPlugin().getMobProviderRegistry().getProvider("MYTHICMOBS")
                .or(() -> context.getPlugin().getMobProviderRegistry().getProvider("MYTHIC"));
        if (providerOpt.isEmpty()) {
            return CompletableFuture.completedFuture(Optional.empty());
        }
        DungeonMobSpec spec = new DungeonMobSpec("MYTHICMOBS", null, null, mythicId,
                0.0, 0.0, 0.0, 1, null, null, null, null, null, null);
        return providerOpt.get().spawnMob(loc, spec, level).thenApply(opt -> {
            opt.ifPresent(e -> context.getSession().addAliveMob(e.getUniqueId()));
            return opt;
        });
    }

    public static void markProtectedNpc(@NotNull Dungeon plugin, @NotNull Entity entity) {
        NamespacedKey key = new NamespacedKey(plugin, "dungeon_protected_npc");
        entity.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
    }

    public static boolean isProtectedNpc(@NotNull Dungeon plugin, @NotNull Entity entity) {
        NamespacedKey key = new NamespacedKey(plugin, "dungeon_protected_npc");
        return entity.getPersistentDataContainer().has(key, PersistentDataType.BYTE);
    }

    public static void applyAttributes(@NotNull LivingEntity living, @NotNull List<String> attributes) {
        for (String entry : attributes) {
            String[] parts = entry.split(":", 2);
            if (parts.length < 2) {
                continue;
            }
            String attrKey = parts[0].trim().toLowerCase().replace("generic.", "");
            double value;
            try {
                value = Double.parseDouble(parts[1].trim());
            } catch (NumberFormatException ignored) {
                continue;
            }
            Attribute attr = Registry.ATTRIBUTE.get(NamespacedKey.minecraft(attrKey));
            if (attr != null) {
                AttributeInstance inst = living.getAttribute(attr);
                if (inst != null) {
                    inst.setBaseValue(value);
                    if ("max_health".equals(attrKey)) {
                        living.setHealth(value);
                    }
                }
            }
        }
    }

    public static void applyEquipment(@NotNull LivingEntity living, @NotNull List<String> equipment) {
        EntityEquipment eq = living.getEquipment();
        if (eq == null) {
            return;
        }
        for (String entry : equipment) {
            String[] parts = entry.split(":", 2);
            if (parts.length < 2) {
                continue;
            }
            String slotName = parts[0].trim().toUpperCase();
            Material mat = Material.matchMaterial(parts[1].trim());
            if (mat == null) {
                continue;
            }
            ItemStack item = new ItemStack(mat);
            switch (slotName) {
                case "HAND", "MAINHAND" -> eq.setItemInMainHand(item);
                case "OFFHAND" -> eq.setItemInOffHand(item);
                case "HEAD", "HELMET" -> eq.setHelmet(item);
                case "CHEST", "CHESTPLATE" -> eq.setChestplate(item);
                case "LEGS", "LEGGINGS" -> eq.setLeggings(item);
                case "FEET", "BOOTS" -> eq.setBoots(item);
                default -> {
                    try {
                        eq.setItem(EquipmentSlot.valueOf(slotName), item);
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        }
    }

    @NotNull
    public static Map<Location, BlockData> applySeal(@NotNull StageActionContext context, @Nullable ConfigurationSection sealSec) {
        Map<Location, BlockData> saved = new HashMap<>();
        if (sealSec == null || !sealSec.getBoolean("enabled", false)) {
            return saved;
        }
        Material mat = Material.matchMaterial(sealSec.getString("material", "BARRIER"));
        if (mat == null) {
            mat = Material.BARRIER;
        }
        List<Map<?, ?>> regions = sealSec.getMapList("regions");
        for (Map<?, ?> reg : regions) {
            Object c1Obj = reg.get("corner1");
            Object c2Obj = reg.get("corner2");
            if (c1Obj == null || c2Obj == null) {
                continue;
            }
            Location l1 = context.resolveLocation(String.valueOf(c1Obj));
            Location l2 = context.resolveLocation(String.valueOf(c2Obj));
            if (l1 == null || l2 == null || l1.getWorld() == null) {
                continue;
            }
            int minX = Math.min(l1.getBlockX(), l2.getBlockX());
            int maxX = Math.max(l1.getBlockX(), l2.getBlockX());
            int minY = Math.min(l1.getBlockY(), l2.getBlockY());
            int maxY = Math.max(l1.getBlockY(), l2.getBlockY());
            int minZ = Math.min(l1.getBlockZ(), l2.getBlockZ());
            int maxZ = Math.max(l1.getBlockZ(), l2.getBlockZ());
            int volume = (maxX - minX + 1) * (maxY - minY + 1) * (maxZ - minZ + 1);
            if (volume > 5000) {
                continue;
            }
            for (int x = minX; x <= maxX; x++) {
                for (int y = minY; y <= maxY; y++) {
                    for (int z = minZ; z <= maxZ; z++) {
                        Block b = l1.getWorld().getBlockAt(x, y, z);
                        saved.put(b.getLocation(), b.getBlockData());
                        b.setType(mat, false);
                    }
                }
            }
        }
        return saved;
    }

    public static void restoreBlocks(@NotNull Map<Location, BlockData> saved) {
        for (Map.Entry<Location, BlockData> entry : saved.entrySet()) {
            entry.getKey().getBlock().setBlockData(entry.getValue(), false);
        }
        saved.clear();
    }

    @Nullable
    public static ItemStack parseItemData(@NotNull Dungeon plugin, @NotNull String data) {
        ItemStack custom = plugin.getItemProviderRegistry().resolveItem(data);
        if (custom != null) {
            return custom;
        }
        String[] parts = data.split(":");
        if (parts.length == 0) {
            return null;
        }
        String head = parts[0].toUpperCase();
        if ("KEY".equals(head) && parts.length >= 2) {
            int amount = parts.length >= 3 ? parseAmount(parts[2]) : 1;
            return plugin.getItemFactory().createDungeonKey(parts[1], amount);
        }
        if ("LIFE_ITEM".equals(head)) {
            int amount = parts.length >= 2 ? parseAmount(parts[1]) : 1;
            return plugin.getItemFactory().createLifeCrystal(amount);
        }
        if ("COOLDOWN_RESET".equals(head)) {
            int amount = parts.length >= 2 ? parseAmount(parts[1]) : 1;
            return plugin.getItemFactory().createCooldownResetTicket(amount);
        }
        if ("COOLDOWN_REDUCE".equals(head) && parts.length >= 2) {
            int seconds = parseAmount(parts[1]);
            int amount = parts.length >= 3 ? parseAmount(parts[2]) : 1;
            return plugin.getItemFactory().createCooldownReduceTicket(seconds, amount);
        }
        if ("MYTHIC_ITEM".equals(head) && parts.length >= 2 && plugin.getMythicMobsHook().isHooked()) {
            String mythicItemId = parts[1].trim();
            int amount = parts.length >= 3 ? parseAmount(parts[2]) : 1;
            ItemStack mythicStack = MythicBukkit.inst().getItemManager().getItemStack(mythicItemId);
            if (mythicStack != null) {
                mythicStack.setAmount(amount);
                return mythicStack;
            }
            return null;
        }
        Material mat = Material.matchMaterial(head);
        if (mat == null) {
            return null;
        }
        int amount = parts.length >= 2 ? parseAmount(parts[1]) : 1;
        return new ItemStack(mat, amount);
    }

    public static int parseAmount(@NotNull String raw) {
        if (raw.contains("-")) {
            String[] range = raw.split("-", 2);
            try {
                int min = Integer.parseInt(range[0].trim());
                int max = Integer.parseInt(range[1].trim());
                if (max <= min) {
                    return Math.max(1, min);
                }
                return ThreadLocalRandom.current().nextInt(min, max + 1);
            } catch (NumberFormatException ignored) {
                return 1;
            }
        }
        try {
            return Math.max(1, Integer.parseInt(raw.trim()));
        } catch (NumberFormatException ignored) {
            return 1;
        }
    }

    public static void playSoundAll(@NotNull StageActionContext context, @Nullable String soundKey) {
        if (soundKey == null || soundKey.isEmpty()) {
            return;
        }
        for (Player p : context.getAllOnlinePlayers()) {
            SoundUtil.playSound(p, soundKey);
        }
    }

    public static boolean allTrackedMobsDead(@NotNull List<UUID> spawnedMobs, @NotNull StageActionContext context) {
        spawnedMobs.removeIf(uuid -> !context.getSession().getAliveMobUuids().contains(uuid));
        return spawnedMobs.isEmpty();
    }
}
