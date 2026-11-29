package net.danh.dungeon.api.mob;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

public final class MobProviderRegistry {

    private final Dungeon plugin;
    private final Map<String, MobProvider> providers = new ConcurrentHashMap<>();

    public MobProviderRegistry(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    public void register(@NotNull MobProvider provider) {
        String id = provider.getId().toUpperCase();
        providers.put(id, provider);
        provider.onRegister(plugin);
        plugin.getComponentLogger().info(Component.text("Registered MobProvider: " + id));
    }

    public void unregister(@NotNull String id) {
        providers.remove(id.toUpperCase());
    }

    @NotNull
    public Optional<MobProvider> getProvider(@NotNull String id) {
        return Optional.ofNullable(providers.get(id.toUpperCase()));
    }

    @NotNull
    public Collection<MobProvider> getAllProviders() {
        return providers.values();
    }
}
