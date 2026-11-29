package net.danh.dungeon.model;

public record DungeonRules(
        boolean allowBlockBreak,
        boolean allowBlockPlace,
        boolean allowPvP,
        boolean keepInventoryOnDeath,
        boolean allowHunger,
        boolean saveAndRestoreInventory,
        boolean blockEnderPearls,
        boolean preventItemDropping,
        boolean clearMobDrops
) {
    public static DungeonRules defaults() {
        return new DungeonRules(false, false, false, true, true, false, true, true, true);
    }
}
