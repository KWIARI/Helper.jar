package ru.helper;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import org.lwjgl.sdl.SDLScancode;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;

public class HelperClient implements ClientModInitializer {
	/** Названия, по которым мод ищет предметы в инвентаре. */
	public static final String[] ITEMS = {
		"Трапка", "Пласт", "Явная пыль", "Божья аура",
		"Огненный шар", "Снежок заморозка", "Дезориентация"
	};

	public static final KeyMapping[] BINDS = new KeyMapping[ITEMS.length];
	private static KeyMapping menuKey;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("helper", "main"));

		menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.helper.menu", InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_U, category));

		// По умолчанию расходники не назначены (none)
		for (int i = 0; i < ITEMS.length; i++) {
			BINDS[i] = KeyMappingHelper.registerKeyMapping(new KeyMapping(
					"key.helper.item" + i, InputConstants.Type.KEYBOARD,
					InputConstants.UNKNOWN.getValue(), category));
		}

		ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
	}

	private void onTick(Minecraft client) {
		ItemUser.tick(client);

		while (menuKey.consumeClick()) {
			if (client.player != null && client.gui.screen() == null) {
				client.gui.setScreen(new HelperScreen());
			}
		}

		for (int i = 0; i < BINDS.length; i++) {
			while (BINDS[i].consumeClick()) {
				if (client.player != null && client.gui.screen() == null) {
					ItemUser.use(client, ITEMS[i]);
				}
			}
		}
	}
}
