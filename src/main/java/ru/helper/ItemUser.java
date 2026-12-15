package ru.helper;

import java.util.Locale;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

/** Взять предмет в выбранный слот -> ПКМ -> вернуть на место. По одному действию за тик. */
final class ItemUser {
	private static final int IDLE = 0;
	private static final int USE = 1;
	private static final int RETURN = 2;

	private static int stage = IDLE;
	private static int delay;
	private static int hotbarSlot;
	private static int sourceSlot; // номер слота в меню инвентаря
	private static LocalPlayer owner;

	static void use(Minecraft client, String name) {
		LocalPlayer player = client.player;
		if (stage != IDLE || player.containerMenu != player.inventoryMenu) {
			return;
		}

		int found = find(player, name);
		if (found < 0) {
			player.sendOverlayMessage(Component.literal("Нет предмета: " + name).withStyle(ChatFormatting.RED));
			return;
		}

		owner = player;
		hotbarSlot = player.getInventory().getSelectedSlot();
		// В меню инвентаря хотбар — это слоты 36-44, остальной инвентарь — 9-35
		sourceSlot = found < 9 ? 36 + found : found;
		swap(client, player);
		stage = USE;
		delay = 1;
	}

	static void tick(Minecraft client) {
		if (stage == IDLE) {
			return;
		}
		LocalPlayer player = client.player;
		if (player == null || player != owner) { // вышел с сервера или возродился
			stage = IDLE;
			owner = null;
			return;
		}
		if (delay > 0) {
			delay--;
			return;
		}

		if (stage == USE) {
			// Если игрок успел сменить слот или открыть сундук — не жмём ПКМ чужим предметом
			if (player.getInventory().getSelectedSlot() == hotbarSlot && client.gui.screen() == null) {
				client.gameMode.useItem(player, InteractionHand.MAIN_HAND);
			}
			stage = RETURN;
			delay = 2;
		} else if (player.containerMenu == player.inventoryMenu) {
			swap(client, player);
			stage = IDLE;
			owner = null;
		}
	}

	private static void swap(Minecraft client, LocalPlayer player) {
		if (sourceSlot == 36 + hotbarSlot) {
			return; // предмет уже в руке
		}
		client.gameMode.handleContainerInput(
				player.inventoryMenu.containerId, sourceSlot, hotbarSlot, ContainerInput.SWAP, player);
	}

	private static int find(LocalPlayer player, String name) {
		String wanted = " " + normalize(name) + " ";
		var items = player.getInventory().getNonEquipmentItems();
		for (int i = 0; i < items.size(); i++) {
			ItemStack stack = items.get(i);
			if (!stack.isEmpty() && (" " + normalize(stack.getHoverName().getString()) + " ").contains(wanted)) {
				return i;
			}
		}
		return -1;
	}

	/** Убирает цвета, значки и регистр. Ищем по целым словам, чтобы «Пласт» не нашёл «Пластинку». */
	private static String normalize(String text) {
		return text.replaceAll("§.", "")
				.toLowerCase(Locale.ROOT)
				.replace('ё', 'е')
				.replaceAll("[^\\p{L}\\p{N}]+", " ")
				.trim();
	}
}
