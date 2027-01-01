package net.danh.dungeon.api.action;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

public final class StageActionRegistry {

    private final Dungeon plugin;
    private final Map<String, StageActionProvider> providers = new ConcurrentHashMap<>();

    public StageActionRegistry(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    public void register(@NotNull StageActionProvider provider) {
        String key = provider.getType().toUpperCase();
        providers.put(key, provider);
        plugin.getComponentLogger().info(Component.text("Registered stage action provider: " + key));
    }

    @NotNull
    public Optional<StageActionProvider> getProvider(@NotNull String type) {
        return Optional.ofNullable(providers.get(type.toUpperCase()));
    }

    @NotNull
    public Collection<String> getRegisteredTypes() {
        return Collections.unmodifiableSet(providers.keySet());
    }
}
