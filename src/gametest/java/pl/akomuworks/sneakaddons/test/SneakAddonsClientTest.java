package pl.akomuworks.sneakaddons.test;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.TestInput;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import pl.akomuworks.sneakaddons.core.Settings;
import pl.akomuworks.sneakaddons.fabric.SneakAddonsClient;
import pl.akomuworks.sneakaddons.mc.SettingsScreen;

/** Starts a real world and drives the keyboard to check both features in game. */
@SuppressWarnings("UnstableApiUsage")
public class SneakAddonsClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            world.getServer().runCommand("gamemode survival @a");
            context.waitTicks(20);
            TestInput input = context.getInput();

            // Hold mode
            input.holdKey(options -> options.keyShift);
            context.waitTicks(5);
            openInventory(context);
            expectSneaking(context, true, "hold: stays sneaking when the inventory opens");
            context.takeScreenshot("sneaking-in-inventory");
            input.releaseKey(options -> options.keyShift);
            expectSneaking(context, false, "hold: stands up on release in the GUI");
            input.holdKey(options -> options.keyShift);
            expectSneaking(context, true, "hold: starts sneaking from inside the GUI");
            input.releaseKey(options -> options.keyShift);
            closeScreen(context);

            // Any screen, the indicator and Escape while the sneak key is held
            openInventory(context);
            input.holdKey(options -> options.keyShift);
            expectIndicator(context, true, "indicator appears when sneaking starts inside a GUI");
            input.releaseKey(options -> options.keyShift);
            expectIndicator(context, false, "indicator disappears when sneaking stops inside a GUI");
            input.holdKey(options -> options.keyShift);
            input.pressKey(InputConstants.KEY_ESCAPE);
            context.waitTicks(5);
            expect(context.computeOnClient(client -> client.screen == null), "Escape closes the inventory while sneaking");
            context.setScreen(() -> new PauseScreen(true));
            expectSneaking(context, true, "stays sneaking in the pause menu");
            input.pressKey(InputConstants.KEY_ESCAPE);
            context.waitTicks(5);
            expect(context.computeOnClient(client -> client.screen == null), "Escape closes the menu while sneaking");
            input.releaseKey(options -> options.keyShift);
            context.waitTicks(5);

            // In creative the inventory replaces itself with the creative screen
            world.getServer().runCommand("gamemode creative @a");
            context.waitTicks(10);
            openInventory(context);
            input.holdKey(options -> options.keyShift);
            context.takeScreenshot("creative-indicator");
            expectIndicator(context, true, "indicator works in the creative inventory");
            input.releaseKey(options -> options.keyShift);
            closeScreen(context);
            world.getServer().runCommand("gamemode survival @a");
            context.waitTicks(10);

            // Settings: the screen opens with its key, and switching the inventory off really disables it
            input.pressKey(SneakAddonsClient.sneak().settingsKey());
            context.waitTicks(5);
            context.takeScreenshot("settings-screen");
            expect(context.computeOnClient(client -> client.screen instanceof SettingsScreen), "settings key opens the screen");
            closeScreen(context);
            context.runOnClient(client -> SneakAddonsClient.sneak().settings().toggle(Settings.Option.INVENTORY));
            openInventory(context);
            input.holdKey(options -> options.keyShift);
            expectSneaking(context, false, "disabled inventory: sneak key does nothing");
            input.releaseKey(options -> options.keyShift);
            closeScreen(context);
            context.runOnClient(client -> SneakAddonsClient.sneak().settings().toggle(Settings.Option.INVENTORY));

            // Switch to toggle mode with the mod's key
            input.pressKey(SneakAddonsClient.sneak().switchModeKey());
            context.waitTicks(3);
            expect(context.computeOnClient(client -> client.options.toggleCrouch().get()), "mode key enables toggle sneak");

            tapSneak(context);
            expectSneaking(context, true, "toggle: tap in world starts sneaking");
            openInventory(context);
            expectSneaking(context, true, "toggle: stays sneaking when the inventory opens");
            tapSneak(context);
            expectSneaking(context, false, "toggle: tap in GUI stops sneaking");
            closeScreen(context);
            expectSneaking(context, false, "toggle: stays standing after closing");
            openInventory(context);
            tapSneak(context);
            expectSneaking(context, true, "toggle: tap in GUI starts sneaking");
            closeScreen(context);
            expectSneaking(context, true, "toggle: stays sneaking after closing");

            input.pressKey(SneakAddonsClient.sneak().switchModeKey());
            context.waitTicks(3);
            expectSneaking(context, false, "switching back to hold mode releases the latched sneak");
        }
    }

    private static void openInventory(ClientGameTestContext context) {
        context.setScreen(() -> {
            var client = net.minecraft.client.Minecraft.getInstance();
            return new InventoryScreen(client.player);
        });
        context.waitTicks(5);
    }

    private static void closeScreen(ClientGameTestContext context) {
        context.setScreen(() -> null);
        context.waitTicks(5);
    }

    private static void expectIndicator(ClientGameTestContext context, boolean expected, String step) {
        context.waitTicks(5);
        boolean shown = context.computeOnClient(client -> client.screen.children().stream().anyMatch(child ->
                child instanceof Button button && button.visible
                        && button.getMessage().getString().equals("Sneaking")));
        expect(shown == expected, step);
    }

    private static void tapSneak(ClientGameTestContext context) {
        context.getInput().holdKeyFor(options -> options.keyShift, 3);
        context.waitTicks(5);
    }

    private static void expectSneaking(ClientGameTestContext context, boolean expected, String step) {
        context.waitTicks(5);
        boolean actual = context.computeOnClient(client -> client.player.isShiftKeyDown());
        expect(actual == expected, step);
    }

    private static void expect(boolean condition, String step) {
        if (!condition) {
            throw new AssertionError("Failed: " + step);
        }
    }
}
