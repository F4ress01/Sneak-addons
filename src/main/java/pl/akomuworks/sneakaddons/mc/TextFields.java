package pl.akomuworks.sneakaddons.mc;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.level.block.entity.SignBlockEntity;

/** Finds out whether the player is typing on a screen. */
final class TextFields {
    private TextFields() {
    }

    static boolean isTyping(Screen screen) {
        return screen.children().stream().anyMatch(child -> child instanceof EditBox box && box.canConsumeInput())
                || screen.children().stream().anyMatch(child -> child instanceof MultiLineEditBox box && box.isFocused())
                // Books and signs take text without a text box widget.
                || screen instanceof BookEditScreen
                || findField(screen, SignBlockEntity.class) != null
                || isTypingInRecipeBook(screen);
    }

    // The recipe book's search box is not a child of the screen. Fields are matched by type, not by
    // name, so this works with obfuscated, intermediary and official names alike.
    private static boolean isTypingInRecipeBook(Screen screen) {
        Object book = findField(screen, RecipeBookComponent.class);
        if (book == null || !((RecipeBookComponent) book).isVisible()) {
            return false;
        }
        Object search = findField(book, EditBox.class);
        return search != null && ((EditBox) search).canConsumeInput();
    }

    private static Object findField(Object owner, Class<?> type) {
        for (Class<?> current = owner.getClass(); current != null; current = current.getSuperclass()) {
            for (Field field : current.getDeclaredFields()) {
                if (!Modifier.isStatic(field.getModifiers()) && type.isAssignableFrom(field.getType())
                        && field.trySetAccessible()) {
                    try {
                        return field.get(owner);
                    } catch (IllegalAccessException e) {
                        return null;
                    }
                }
            }
        }
        return null;
    }
}
