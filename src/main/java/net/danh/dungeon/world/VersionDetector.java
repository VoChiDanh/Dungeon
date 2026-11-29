package net.danh.dungeon.world;

import org.bukkit.Bukkit;
import org.jetbrains.annotations.Nullable;

public final class VersionDetector {

    public static final int MAJOR_VERSION;
    public static final int MINOR_VERSION;
    public static final int PATCH_VERSION;

    static {
        String rawBukkit = null;
        try {
            rawBukkit = Bukkit.getBukkitVersion();
        } catch (Throwable ignored) {
        }
        String versionStr = getVersionString(rawBukkit);
        MAJOR_VERSION = parseMajorVersion(versionStr);
        MINOR_VERSION = parseMinorVersion(versionStr);
        PATCH_VERSION = parsePatchVersion(versionStr);
    }

    private VersionDetector() {
        // Utility class
    }

    public static boolean isAtLeast(int majorReq) {
        return MAJOR_VERSION >= majorReq;
    }

    public static boolean isAtLeast(int majorReq, int minorReq) {
        if (MAJOR_VERSION > majorReq) {
            return true;
        } else if (MAJOR_VERSION == majorReq) {
            return MINOR_VERSION >= minorReq;
        }
        return false;
    }

    public static boolean isLegacyWorldLayout() {
        // Versions prior to 26.1 (such as 1.21.11, 1.20, etc.) use legacy world layout
        return MAJOR_VERSION < 26;
    }

    public static int parseMajorVersion(@Nullable String rawVersion) {
        String version = getVersionString(rawVersion);
        if (version == null || version.isEmpty()) {
            return 20;
        }
        try {
            int firstDot = version.indexOf(".");
            if (version.startsWith("1.")) {
                int lastDot = version.lastIndexOf(".");
                if (firstDot != lastDot) {
                    return Integer.parseInt(version.substring(firstDot + 1, lastDot));
                } else {
                    return Integer.parseInt(version.substring(firstDot + 1));
                }
            } else if (firstDot != -1) {
                // Modern versioning starting from 26.1
                return Integer.parseInt(version.substring(0, firstDot));
            } else {
                return Integer.parseInt(version);
            }
        } catch (Exception ignored) {
            return 20;
        }
    }

    public static int parseMinorVersion(@Nullable String rawVersion) {
        String version = getVersionString(rawVersion);
        if (version == null || version.isEmpty()) {
            return 0;
        }
        try {
            if (version.startsWith("1.")) {
                int lastDot = version.lastIndexOf('.');
                if (version.indexOf('.') != lastDot) {
                    return Integer.parseInt(version.substring(lastDot + 1));
                }
                return 0;
            } else {
                int firstDot = version.indexOf(".");
                int lastDot = version.lastIndexOf(".");
                if (firstDot != -1 && firstDot != lastDot) {
                    return Integer.parseInt(version.substring(firstDot + 1, lastDot));
                } else if (firstDot != -1) {
                    return Integer.parseInt(version.substring(firstDot + 1));
                }
                return 0;
            }
        } catch (Exception ignored) {
            return 0;
        }
    }

    public static int parsePatchVersion(@Nullable String rawVersion) {
        String version = getVersionString(rawVersion);
        if (version == null || version.isEmpty() || version.startsWith("1.")) {
            return 0;
        }
        try {
            int firstDot = version.indexOf(".");
            int lastDot = version.lastIndexOf(".");
            if (firstDot != -1 && firstDot != lastDot) {
                return Integer.parseInt(version.substring(lastDot + 1));
            }
        } catch (Exception ignored) {
            return 0;
        }
        return 0;
    }

    @Nullable
    public static String getVersionString(@Nullable String version) {
        if (version == null || version.isEmpty()) {
            return null;
        }
        int index = version.lastIndexOf("MC:");
        if (index != -1) {
            version = version.substring(index + 4, version.length() - 1);
        } else if (version.contains(".build.")) {
            int buildIndex = version.indexOf(".build.");
            version = version.substring(0, buildIndex);
        } else if (version.contains("-")) {
            int dashIndex = version.indexOf('-');
            version = version.substring(0, dashIndex);
        }
        return version.split(" ")[0].trim();
    }
}
