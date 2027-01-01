package net.danh.dungeon.model;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DungeonStage {

    private final int stageNumber;
    private final double chance;
    private final List<ActionDefinition> actions;

    public DungeonStage(int stageNumber, double chance, @NotNull List<ActionDefinition> actions) {
        this.stageNumber = stageNumber;
        this.chance = chance;
        this.actions = actions;
    }

    public int getStageNumber() {
        return stageNumber;
    }

    public double getChance() {
        return chance;
    }

    @NotNull
    public List<ActionDefinition> getActions() {
        return actions;
    }

    @Nullable
    public static DungeonStage fromSection(int stageNumber, @Nullable ConfigurationSection section) {
        if (section == null) {
            return null;
        }
        double chance = section.getDouble("chance", 100.0);
        List<ActionDefinition> actions = new ArrayList<>();
        ConfigurationSection actionsSec = section.getConfigurationSection("actions");
        if (actionsSec != null) {
            for (String actionId : actionsSec.getKeys(false)) {
                ConfigurationSection actionCfg = actionsSec.getConfigurationSection(actionId);
                if (actionCfg == null) {
                    continue;
                }
                String type = actionCfg.getString("type", "");
                if (!type.isEmpty()) {
                    actions.add(new ActionDefinition(actionId, type.toUpperCase(), actionCfg));
                }
            }
        }
        return new DungeonStage(stageNumber, chance, actions);
    }
}
