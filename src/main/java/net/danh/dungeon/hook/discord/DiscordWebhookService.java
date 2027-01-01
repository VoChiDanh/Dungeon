package net.danh.dungeon.hook.discord;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import net.danh.dungeon.Dungeon;
import net.kyori.adventure.text.Component;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;

public final class DiscordWebhookService {

    private final Dungeon plugin;
    private final HttpClient httpClient;

    public DiscordWebhookService(@NotNull Dungeon plugin) {
        this.plugin = plugin;
        long connectMs = Math.max(1000L, plugin.getConfigManager().getRawConfig().getLong("webhooks.connect-timeout-ms", 5000L));
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(connectMs))
                .build();
    }

    public void sendVictoryNotification(
            @NotNull String dungeonName,
            @NotNull String formattedTime,
            @NotNull String rankPlain,
            @NotNull String playersCsv
    ) {
        ConfigurationSection sec = plugin.getConfigManager().getRawConfig().getConfigurationSection("webhooks");
        if (sec == null || !sec.getBoolean("enabled", false)) {
            return;
        }
        String url = sec.getString("url", "");
        if (url.isEmpty() || url.contains("YOUR_DISCORD_WEBHOOK_URL")) {
            return;
        }

        String title = sec.getString("embed-title", "Dungeon Cleared!");
        int color = sec.getInt("embed-color", 5814783);
        String descTemplate = sec.getString("embed-description", "Map: **%dungeon%**\nTime: **%time%**\nPlayers: **%players%**");
        String desc = descTemplate
                .replace("%dungeon%", dungeonName)
                .replace("%time%", formattedTime)
                .replace("%rank%", rankPlain)
                .replace("%players%", playersCsv);

        String payload = """
                {
                  "embeds": [
                    {
                      "title": "%s",
                      "description": "%s",
                      "color": %d
                    }
                  ]
                }
                """.formatted(escapeJson(title), escapeJson(desc), color);

        long readMs = Math.max(1000L, sec.getLong("read-timeout-ms", 5000L));
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofMillis(readMs))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build();

        httpClient.sendAsync(request, HttpResponse.BodyHandlers.discarding())
                .exceptionally(ex -> {
                    plugin.getComponentLogger().warn(Component.text("Discord webhook failed: " + ex.getMessage()));
                    return null;
                });
    }

    @NotNull
    private String escapeJson(@NotNull String input) {
        return input.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "");
    }
}
