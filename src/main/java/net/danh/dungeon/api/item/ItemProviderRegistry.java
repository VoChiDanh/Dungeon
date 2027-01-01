package net.danh.dungeon.api.item;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ItemProviderRegistry {

    private final Dungeon plugin;
    private final Map<String, CustomItemProvider> providers = new ConcurrentHashMap<>();

    public ItemProviderRegistry(@NotNull Dungeon plugin) {
        this.plugin = plugin;
    }

    public void register(@NotNull CustomItemProvider provider) {
        String key = provider.getPrefix().toUpperCase();
        providers.put(key, provider);
        plugin.getComponentLogger().info(Component.text("Registered custom item provider: " + key));
    }

    public void unregister(@NotNull String prefix) {
        providers.remove(prefix.toUpperCase());
    }

    @NotNull
    public Optional<CustomItemProvider> getProvider(@NotNull String prefix) {
        return Optional.ofNullable(providers.get(prefix.toUpperCase()));
    }

    @Nullable
    public ItemStack resolveItem(@NotNull String rawData) {
        String[] parts = rawData.split(":", 2);
        if (parts.length == 0) {
            return null;
        }
        CustomItemProvider provider = providers.get(parts[0].trim().toUpperCase());
        return provider != null ? provider.createItem(rawData) : null;
    }

    @NotNull
    public Collection<String> getRegisteredPrefixes() {
        return Collections.unmodifiableSet(providers.keySet());
    }
}
