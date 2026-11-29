package net.danh.dungeon.api.requirement;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class RequirementRegistry {

    private final Dungeon plugin;
    private final Map<String, RequirementProvider> providers = new ConcurrentHashMap<>();

    public RequirementRegistry(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    public void register(@NotNull RequirementProvider provider) {
        String id = provider.getId().toUpperCase();
        providers.put(id, provider);
        provider.onRegister(plugin);
        plugin.getComponentLogger().info(Component.text("Registered RequirementProvider: " + id));
    }

    public void unregister(@NotNull String id) {
        providers.remove(id.toUpperCase());
    }

    @NotNull
    public Optional<RequirementProvider> getProvider(@NotNull String id) {
        return Optional.ofNullable(providers.get(id.toUpperCase()));
    }

    @NotNull
    public Collection<RequirementProvider> getAllProviders() {
        return providers.values();
    }

    public boolean checkRequirements(@NotNull Player player, @Nullable ConfigurationSection requirementsSection) {
        if (requirementsSection == null) {
            return true;
        }
        for (String key : requirementsSection.getKeys(false)) {
            ConfigurationSection reqSec = requirementsSection.getConfigurationSection(key);
            if (reqSec == null) continue;

            String providerId = reqSec.getString("provider", key).toUpperCase();
            Optional<RequirementProvider> opt = getProvider(providerId);
            if (opt.isPresent()) {
                if (!opt.get().hasRequirement(player, reqSec)) {
                    Component failure = opt.get().getFailureMessage(reqSec);
                    player.sendMessage(failure);
                    return false;
                }
            }
        }
        return true;
    }

    public void consumeRequirements(@NotNull Player player, @Nullable ConfigurationSection requirementsSection) {
        if (requirementsSection == null) {
            return;
        }
        for (String key : requirementsSection.getKeys(false)) {
            ConfigurationSection reqSec = requirementsSection.getConfigurationSection(key);
            if (reqSec == null) continue;

            String providerId = reqSec.getString("provider", key).toUpperCase();
            Optional<RequirementProvider> opt = getProvider(providerId);
            opt.ifPresent(provider -> provider.consumeRequirement(player, reqSec));
        }
    }
}
