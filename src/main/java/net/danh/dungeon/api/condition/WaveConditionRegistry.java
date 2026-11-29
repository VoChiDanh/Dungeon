package net.danh.dungeon.api.condition;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

public final class WaveConditionRegistry {

    private final Dungeon plugin;
    private final Map<String, WaveConditionProvider> providers = new ConcurrentHashMap<>();

    public WaveConditionRegistry(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    public void register(@NotNull WaveConditionProvider provider) {
        String id = provider.getId().toUpperCase();
        providers.put(id, provider);
        plugin.getComponentLogger().info(Component.text("Registered WaveConditionProvider: " + id));
    }

    public void unregister(@NotNull String id) {
        providers.remove(id.toUpperCase());
    }

    @NotNull
    public Optional<WaveConditionProvider> getProvider(@NotNull String id) {
        return Optional.ofNullable(providers.get(id.toUpperCase()));
    }

    @NotNull
    public Collection<WaveConditionProvider> getAllProviders() {
        return providers.values();
    }
}
