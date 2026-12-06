package de.leonheuer.mcguiapi.gui;

import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Immutable GUI pattern. Patterns contain lines of characters, each one standing for a defined item.
 * This can be useful for formatting a GUI with placeholders, for example.
 * Every builder method returns a new instance, so always use the returned value.
 *
 * @param lines        The lines of patterns
 * @param patternItems The items assigned to pattern characters
 * @param index        The slot index to start the pattern at
 */
@SuppressWarnings("unused")
public record GUIPattern(List<String> lines, Map<Character, ItemStack> patternItems, int index) {

    public GUIPattern {
        lines = List.copyOf(lines);
        patternItems = Map.copyOf(patternItems);
    }

    /**
     * Creates a new GUIPattern with the specified lines of patterns.
     * @param pattern The lines of patterns - should always be 9 characters long
     * @return The new GUIPattern instance
     */
    public static GUIPattern ofPattern(String... pattern) {
        return new GUIPattern(List.of(pattern), Map.of(), 0);
    }

    /**
     * Defines what item a character in the pattern should be replaced with.
     * @param identifier The character to replace
     * @param item The item to set in place
     * @return A new GUIPattern instance with the item defined
     */
    public GUIPattern withMaterial(char identifier, ItemStack item) {
        Map<Character, ItemStack> items = new HashMap<>(patternItems);
        items.put(identifier, item);
        return new GUIPattern(lines, items, index);
    }

    /**
     * The line in the GUI to start the pattern at
     * @param line The line
     * @return A new GUIPattern instance starting at the given line
     */
    public GUIPattern startAtLine(int line) {
        return new GUIPattern(lines, patternItems, (line - 1) * 9);
    }
}
