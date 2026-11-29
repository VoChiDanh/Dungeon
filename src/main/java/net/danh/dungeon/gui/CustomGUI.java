package net.danh.dungeon.gui;

import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

public interface CustomGUI extends InventoryHolder {

    void handleClick(@NotNull InventoryClickEvent event);

    default void handleClose(@NotNull org.bukkit.event.inventory.InventoryCloseEvent event) {
    }
}
