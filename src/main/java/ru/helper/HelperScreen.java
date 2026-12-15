package ru.helper;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HelperScreen extends Screen {
	private static final int ROW = 24;
	private static final int PANEL_WIDTH = 240;

	private final Button[] buttons = new Button[HelperClient.ITEMS.length];
	private int waiting = -1; // для какого предмета ждём клавишу

	public HelperScreen() {
		super(Component.literal("Helper"));
	}

	private int top() {
		return (this.height - ROW * HelperClient.ITEMS.length) / 2;
	}

	private int left() {
		return (this.width - PANEL_WIDTH) / 2;
	}

	@Override
	protected void init() {
		for (int i = 0; i < buttons.length; i++) {
			final int index = i;
			buttons[i] = this.addRenderableWidget(Button.builder(label(i), button -> {
				waiting = index;
				refresh();
			}).bounds(left() + 150, top() + i * ROW, 90, 20).build());
		}
	}

	private Component label(int i) {
		if (waiting == i) {
			return Component.literal("...");
		}
		KeyMapping bind = HelperClient.BINDS[i];
		return bind.isUnbound() ? Component.literal("none") : bind.getTranslatedKeyMessage();
	}

	private void refresh() {
		for (int i = 0; i < buttons.length; i++) {
			buttons[i].setMessage(label(i));
		}
	}

	private void assign(InputConstants.Key key) {
		KeyMapping target = HelperClient.BINDS[waiting];
		target.setKey(key);
		// Одна клавиша — один расходник: у остальных её снимаем
		if (!target.isUnbound()) {
			for (KeyMapping other : HelperClient.BINDS) {
				if (other != target && other.same(target)) {
					other.setKey(InputConstants.UNKNOWN);
				}
			}
		}
		KeyMapping.resetMapping();
		this.minecraft.options.save();
		waiting = -1;
		refresh();
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (waiting >= 0) {
			// Esc снимает бинд
			assign(event.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(event));
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (waiting >= 0) { // можно назначить и кнопку мыши
			assign(InputConstants.Type.MOUSE.getOrCreate(event.button()));
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		graphics.fill(left() - 10, top() - 28, left() + PANEL_WIDTH + 10,
				top() + ROW * HelperClient.ITEMS.length + 6, 0xC0101010);
		super.extractRenderState(graphics, mouseX, mouseY, a);
		graphics.centeredText(this.font, this.title, this.width / 2, top() - 18, 0xFFFFFFFF);
		for (int i = 0; i < HelperClient.ITEMS.length; i++) {
			graphics.text(this.font, HelperClient.ITEMS[i], left(), top() + i * ROW + 6, 0xFFFFFFFF);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
