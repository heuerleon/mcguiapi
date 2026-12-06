package de.leonheuer.mcguiapi.gui;

import de.leonheuer.mcguiapi.enums.CloseCause;
import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * The listener shared by all GUIs. GUIs are identified by being the holder of the inventory.
 */
class GUIListener implements Listener {

    @Nullable
    private static GUI guiOf(@Nullable Inventory inventory) {
        if (inventory == null) {
            return null;
        }
        InventoryHolder holder = inventory.getHolder(false);
        return holder instanceof GUI gui ? gui : null;
    }

    private static boolean isEmpty(@Nullable ItemStack item) {
        return item == null || item.getType() == Material.AIR;
    }

    /** Whether the item could end up in one of the protected slots of the GUI (empty slot or stack with room). */
    private static boolean canFillUnStealable(@NotNull GUI gui, @Nullable ItemStack item) {
        if (isEmpty(item)) {
            return false;
        }
        for (int slot : gui.getUnStealableSlots()) {
            ItemStack current = gui.getInventory().getItem(slot);
            if (isEmpty(current)) {
                return true;
            }
            if (current.isSimilar(item) && current.getAmount() < current.getMaxStackSize()) {
                return true;
            }
        }
        return false;
    }

    /** Whether any protected slot holds an item that a "collect to cursor" would pull out. */
    private static boolean canCollectFromUnStealable(@NotNull GUI gui, @Nullable ItemStack cursor) {
        if (isEmpty(cursor)) {
            return false;
        }
        for (int slot : gui.getUnStealableSlots()) {
            ItemStack current = gui.getInventory().getItem(slot);
            if (!isEmpty(current) && current.isSimilar(cursor)) {
                return true;
            }
        }
        return false;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player)) {
            return;
        }
        GUI gui = guiOf(event.getView().getTopInventory());
        if (gui == null) {
            return;
        }
        Inventory clicked = event.getClickedInventory();
        if (clicked == null) {
            return; // clicked outside of the window
        }

        if (clicked != event.getView().getTopInventory()) {
            // click in the player's own inventory: only dangerous if it moves items into/out of the GUI
            InventoryAction action = event.getAction();
            if (action == InventoryAction.MOVE_TO_OTHER_INVENTORY && canFillUnStealable(gui, event.getCurrentItem())) {
                event.setCancelled(true);
            } else if (action == InventoryAction.COLLECT_TO_CURSOR && canCollectFromUnStealable(gui, event.getCursor())) {
                event.setCancelled(true);
            }
            return;
        }

        int slot = event.getSlot();
        if (gui.getUnStealableSlots().contains(slot)) {
            event.setCancelled(true);
        }
        Consumer<InventoryClickEvent> defaultAction = gui.getDefaultClickAction();
        if (defaultAction != null) {
            defaultAction.accept(event);
        }
        Consumer<InventoryClickEvent> action = gui.getClickActions().get(slot);
        if (action != null) {
            action.accept(event);
        }
    }

    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        GUI gui = guiOf(event.getView().getTopInventory());
        if (gui == null) {
            return;
        }
        int topSize = event.getView().getTopInventory().getSize();
        for (int rawSlot : event.getRawSlots()) {
            if (rawSlot < topSize && gui.getUnStealableSlots().contains(rawSlot)) {
                event.setCancelled(true);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        HumanEntity human = event.getPlayer();
        GUI gui = guiOf(event.getInventory());
        if (gui == null || !(human instanceof Player player)) {
            return;
        }
        handleClose(gui, player, CloseCause.CLOSE, event);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        GUI gui = guiOf(player.getOpenInventory().getTopInventory());
        if (gui != null) {
            handleClose(gui, player, CloseCause.QUIT, event);
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        GUI gui = guiOf(player.getOpenInventory().getTopInventory());
        if (gui != null) {
            handleClose(gui, player, CloseCause.DEATH, event);
        }
    }

    private void handleClose(GUI gui, Player player, CloseCause cause, Event event) {
        if (!gui.getViewers().remove(player.getUniqueId())) {
            return;
        }
        BiConsumer<Event, Player> action = gui.getCloseActions().get(cause);
        if (action != null) {
            action.accept(event, player);
        }
        Consumer<Event> defaultAction = gui.getDefaultCloseAction();
        if (defaultAction != null) {
            defaultAction.accept(event);
        }
    }

}
