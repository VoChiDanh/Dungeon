package net.danh.dungeon.provider.action;

import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class GiveItemAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "GIVE_ITEM";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            String itemData = config.getString("item_data", "");
            String msg = config.getString("receive_message", "");
            ItemStack item = ActionHelper.parseItemData(context.getPlugin(), itemData);
            if (item != null) {
                for (Player p : context.getOnlineAlivePlayers()) {
                    p.getInventory().addItem(item.clone()).values()
                            .forEach(leftover -> p.getWorld().dropItemNaturally(p.getLocation(), leftover));
                    if (!msg.isEmpty()) {
                        p.sendMessage(TextUtil.parse(msg));
                    }
                }
            }
            completed = true;
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }
    }
}
