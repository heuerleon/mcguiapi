package de.leonheuer.mcguiapi.gui;

import de.leonheuer.mcguiapi.enums.GUIRows;
import de.leonheuer.mcguiapi.exceptions.ForbiddenRowAmountException;
import net.kyori.adventure.text.Component;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * Class that creates new GUIs and registers a shared GUI listener to a Minecraft Plugin.
 * Since the GUI API is not a standalone plugin that can register listeners to itself, there must
 * be another plugin given to register the listener to. The listener is registered once per plugin.
 */
@SuppressWarnings("unused")
public class GUIFactory {

    private static final Set<JavaPlugin> REGISTERED = Collections.newSetFromMap(new WeakHashMap<>());

    private final JavaPlugin plugin;

    public GUIFactory(@NotNull JavaPlugin plugin) {
        this.plugin = plugin;
        synchronized (REGISTERED) {
            if (REGISTERED.add(plugin)) {
                plugin.getServer().getPluginManager().registerEvents(new GUIListener(), plugin);
            }
        }
    }

    /**
     * Creates a GUI with the specified amount of rows.
     * @param rows The amount of rows, restricted to 1 to 6 at compile time
     * @return The instantiated GUI
     */
    @NotNull
    public GUI createGUI(GUIRows rows) {
        GUI gui = new GUI(rows);
        return gui;
    }

    /**
     * Creates a GUI with the specified amount of rows and title.
     * @param rows The amount of rows, restricted to 1 to 6 at compile time
     * @param title The title of the GUI, legacy ampersand colour codes are supported
     * @return The instantiated GUI
     */
    @NotNull
    public GUI createGUI(GUIRows rows, @NotNull String title) {
        GUI gui = new GUI(rows, title);
        return gui;
    }

    /**
     * Creates a GUI with the specified amount of rows and a formatted title.
     * @param rows The amount of rows, restricted to 1 to 6 at compile time
     * @param title The title component of the GUI
     * @return The instantiated GUI
     */
    @NotNull
    public GUI createGUI(GUIRows rows, @NotNull Component title) {
        GUI gui = new GUI(rows, title);
        return gui;
    }

}
