package net.danh.dungeon.api.affix;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

public final class AffixRegistry {

    private final Dungeon plugin;
    private final Map<String, AffixProvider> providers = new ConcurrentHashMap<>();

    public AffixRegistry(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    public void register(@NotNull AffixProvider provider) {
        String id = provider.getId().toUpperCase();
        providers.put(id, provider);
        plugin.getComponentLogger().info(Component.text("Registered affix provider: " + id));
    }

    @NotNull
    public Optional<AffixProvider> getProvider(@NotNull String id) {
        return Optional.ofNullable(providers.get(id.toUpperCase()));
    }

    @NotNull
    public Collection<String> getRegisteredIds() {
        return Collections.unmodifiableSet(providers.keySet());
    }
}
