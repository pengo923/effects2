package de.crazyfx;

import com.mojang.blaze3d.platform.InputConstants;

import de.crazyfx.fx.ShapeRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class CrazyFxClient implements ClientModInitializer {
	public static final String MOD_ID = "crazyfx";

	private static KeyMapping openMenuKey;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));

		// Standardtaste: # (Taste links neben Enter auf deutscher Tastatur = KEY_BACKSLASH), in den Steuerungs-Einstellungen änderbar
		openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.crazyfx.open_menu",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_BACKSLASH,
				category));

		ShapeRenderer.init();

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openMenuKey.consumeClick()) {
				if (client.player != null) {
					client.gui.setScreen(new FxMenuScreen());
				}
			}
		});
	}
}
