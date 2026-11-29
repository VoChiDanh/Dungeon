package net.danh.dungeon.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ComponentUtil {

    private ComponentUtil() {
        // Utility class
    }

    @NotNull
    public static List<Component> parseList(@Nullable List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return List.of();
        }
        List<Component> components = new ArrayList<>();
        for (String line : lines) {
            components.add(TextUtil.parse(line));
        }
        return components;
    }

    @NotNull
    public static List<Component> parseList(@Nullable List<String> lines, @NotNull Map<String, String> placeholders) {
        if (lines == null || lines.isEmpty()) {
            return List.of();
        }
        List<Component> components = new ArrayList<>();
        for (String line : lines) {
            components.add(TextUtil.parse(line, placeholders));
        }
        return components;
    }
}
