package de.leonheuer.mcguiapi.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.List;

/**
 * Builder utility class for easily creating item stacks.
 */
@SuppressWarnings({"unused", "UnusedReturnValue"})
public class ItemBuilder {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();
    private static final MiniMessage MINI = MiniMessage.miniMessage();

    private final ItemStack itemStack;

    // use static method to instantiate a pattern
    ItemBuilder(Material material) {
        itemStack = new ItemStack(material);
    }

    ItemBuilder(ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    /**
     * Creates a new builder instance for creating an item stack.
     * @param material The material of the item
     * @return The item builder instance
     */
    @Contract("_ -> new")
    public static @NotNull ItemBuilder of(Material material) {
        return new ItemBuilder(material);
    }

    /**
     * Creates a new builder instance for creating an item stack.
     * @param itemStack The item stack to begin with
     * @return The item builder instance
     */
    @Contract(value = "_ -> new", pure = true)
    public static @NotNull ItemBuilder of(ItemStack itemStack) {
        return new ItemBuilder(itemStack);
    }

    /**
     * Sets the amount of the item.
     * @param amount The amount
     * @return The item builder instance
     */
    public ItemBuilder amount(int amount) {
        itemStack.setAmount(amount);
        return this;
    }

    /**
     * Sets the name of the item. Legacy ampersand colour codes (e.g. {@code &a}) are supported.
     * Italics are disabled unless explicitly requested via {@code &o}.
     * @param name The name
     * @return The item builder instance
     */
    public ItemBuilder name(String name) {
        return name(LEGACY.deserialize(name));
    }

    /**
     * Sets the name of the item. Italics are disabled unless explicitly set on the component.
     * @param name The name component
     * @return The item builder instance
     */
    public ItemBuilder name(Component name) {
        Component component = noItalic(name);
        itemStack.editMeta(meta -> meta.displayName(component));
        return this;
    }

    /**
     * Sets the name of the item from a MiniMessage string (e.g. {@code <red>Name}).
     * @param name The MiniMessage formatted name
     * @return The item builder instance
     */
    public ItemBuilder nameMini(String name) {
        return name(MINI.deserialize(name));
    }

    /**
     * Sets the description of the item. Legacy ampersand colour codes are supported.
     * @param description The lines to set as description
     * @return The item builder instance
     */
    public ItemBuilder description(String... description) {
        return description(Arrays.stream(description)
                .map(line -> (Component) LEGACY.deserialize(line))
                .toList());
    }

    /**
     * Sets the description of the item. Italics are disabled unless explicitly set on a line.
     * @param description The lines to set as description
     * @return The item builder instance
     */
    public ItemBuilder description(Component... description) {
        return description(Arrays.asList(description));
    }

    /**
     * Sets the description of the item. Italics are disabled unless explicitly set on a line.
     * @param description The lines to set as description
     * @return The item builder instance
     */
    public ItemBuilder description(List<? extends Component> description) {
        List<Component> lore = description.stream().map(ItemBuilder::noItalic).toList();
        itemStack.editMeta(meta -> meta.lore(lore));
        return this;
    }

    /**
     * Sets the description of the item from MiniMessage strings.
     * @param description The MiniMessage formatted lines
     * @return The item builder instance
     */
    public ItemBuilder descriptionMini(String... description) {
        return description(Arrays.stream(description)
                .map(line -> (Component) MINI.deserialize(line))
                .toList());
    }

    private static Component noItalic(Component component) {
        return component.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE);
    }

    /**
     * Enchants the item with the given enchantment and level.
     * @param enchantment The enchantment
     * @param level The level
     * @return The item builder instance
     */
    public ItemBuilder enchant(Enchantment enchantment, int level) {
        itemStack.addUnsafeEnchantment(enchantment, level);
        return this;
    }

    /**
     * Adds all given item flags to the item.
     * @param flags The item flags
     * @return The item builder instance
     */
    public ItemBuilder addFlags(ItemFlag... flags) {
        itemStack.addItemFlags(flags);
        return this;
    }

    /**
     * Makes the item glow.
     * @return The item builder instance
     */
    public ItemBuilder glowing() {
        if (itemStack.getType() == Material.FISHING_ROD) {
            enchant(Enchantment.DEPTH_STRIDER, 1);
        } else {
            enchant(Enchantment.LURE, 1);
        }
        addFlags(ItemFlag.HIDE_ENCHANTS);
        return this;
    }

    /**
     * Gets the current item stack that has been built by the builder.
     * @return The created item stack
     */
    public ItemStack asItem() {
        return itemStack;
    }

}
