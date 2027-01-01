package net.danh.dungeon.provider.action;

import java.util.List;
import java.util.UUID;
import net.danh.dungeon.api.action.StageAction;
import net.danh.dungeon.api.action.StageActionContext;
import net.danh.dungeon.api.action.StageActionProvider;
import net.danh.dungeon.util.TextUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public final class NpcInteractionAction implements StageActionProvider {

    @Override
    @NotNull
    public String getType() {
        return "NPC_INTERACTION";
    }

    @Override
    @NotNull
    public StageAction create(@NotNull String actionId, @NotNull ConfigurationSection config) {
        return new Instance(config);
    }

    private static final class Instance implements StageAction {
        private final ConfigurationSection config;
        private UUID npcUuid;
        private boolean talked;
        private boolean failed;
        private boolean completed;

        private Instance(@NotNull ConfigurationSection config) {
            this.config = config;
        }

        @Override
        public void start(@NotNull StageActionContext context) {
            ActionHelper.sendStartMessages(context, config);
            Location loc = context.resolveLocation(config.getString("npc_location", "0,64,0"));
            if (loc == null) {
                completed = true;
                return;
            }
            Entity ent = ActionHelper.spawnVanillaMob(context, loc,
                    config.getString("entity_type", "VILLAGER"),
                    config.getString("custom_name", "<yellow>Dungeon Guide</yellow>"),
                    config.getBoolean("npc_is_baby", false),
                    config.getStringList("npc_attributes"),
                    config.getStringList("npc_equipment"));
            if (ent instanceof Mob npc) {
                context.getSession().removeAliveMob(npc.getUniqueId());
                ActionHelper.markProtectedNpc(context.getPlugin(), npc);
                npc.setAI(false);
                this.npcUuid = npc.getUniqueId();
            } else {
                completed = true;
            }
        }

        @Override
        public void tick(@NotNull StageActionContext context) {
            if (completed || failed) {
                return;
            }
            Entity ent = npcUuid != null ? Bukkit.getEntity(npcUuid) : null;
            if ((ent == null || ent.isDead() || !ent.isValid()) && config.getBoolean("fail_on_npc_death", true)) {
                failed = true;
            }
        }

        @Override
        public void onPlayerInteractEntity(@NotNull StageActionContext context, @NotNull PlayerInteractEntityEvent event) {
            if (completed || talked || event.getHand() != EquipmentSlot.HAND) {
                return;
            }
            if (npcUuid == null || !event.getRightClicked().getUniqueId().equals(npcUuid)) {
                return;
            }
            event.setCancelled(true);
            Player player = event.getPlayer();
            String requiredItem = config.getString("required_item", "NONE");
            if (!"NONE".equalsIgnoreCase(requiredItem)) {
                ItemStack needed = ActionHelper.parseItemData(context.getPlugin(), requiredItem);
                ItemStack hand = player.getInventory().getItemInMainHand();
                if (needed == null || hand.getType() != needed.getType() || hand.getAmount() < needed.getAmount()) {
                    ActionHelper.playSoundAll(context, "entity.villager.no");
                    return;
                }
                if (config.getBoolean("consume_required_item", true)) {
                    hand.setAmount(hand.getAmount() - needed.getAmount());
                }
            }

            List<String> lines = config.getStringList("dialogue_lines");
            String scope = config.getString("message_scope", "PLAYER");
            for (String line : lines) {
                String formatted = line.replace("<player>", player.getName());
                if ("PARTY".equalsIgnoreCase(scope)) {
                    for (Player p : context.getAllOnlinePlayers()) {
                        p.sendMessage(TextUtil.parse(formatted));
                    }
                } else {
                    player.sendMessage(TextUtil.parse(formatted));
                }
            }

            String rewardItem = config.getString("reward_item", "NONE");
            if (!"NONE".equalsIgnoreCase(rewardItem)) {
                ItemStack reward = ActionHelper.parseItemData(context.getPlugin(), rewardItem);
                if (reward != null) {
                    player.getInventory().addItem(reward);
                }
            }
            ActionHelper.playSoundAll(context, "entity.villager.yes");
            talked = true;
            cleanup(context);
            completed = true;
        }

        @Override
        public void cleanup(@NotNull StageActionContext context) {
            Entity ent = npcUuid != null ? Bukkit.getEntity(npcUuid) : null;
            if (ent != null) {
                ent.remove();
            }
        }

        @Override
        public boolean isCompleted() {
            return completed;
        }

        @Override
        public boolean isFailed() {
            return failed;
        }
    }
}
