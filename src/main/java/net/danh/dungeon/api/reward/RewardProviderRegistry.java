package net.danh.dungeon.api.reward;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

public final class RewardProviderRegistry {

    private final Dungeon plugin;
    private final Map<String, RewardProvider> providers = new ConcurrentHashMap<>();

    public RewardProviderRegistry(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    public void register(@NotNull RewardProvider provider) {
        String id = provider.getId().toUpperCase();
        providers.put(id, provider);
        provider.onRegister(plugin);
        plugin.getComponentLogger().info(Component.text("Registered RewardProvider: " + id));
    }

    public void unregister(@NotNull String id) {
        providers.remove(id.toUpperCase());
    }

    @NotNull
    public Optional<RewardProvider> getProvider(@NotNull String id) {
        return Optional.ofNullable(providers.get(id.toUpperCase()));
    }

    @NotNull
    public Collection<RewardProvider> getAllProviders() {
        return providers.values();
    }
}
