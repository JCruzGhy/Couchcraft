package dev.couchcraft.gui;

import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Something to choose from the pause menu: a question, an answer in each row, and a way back. */
abstract class QuestionScreen extends Screen {
	private static final int WIDTH = 204;
	private static final int ROW = 24;

	/** What a button says and does. */
	record Answer(Component text, Runnable action) {
	}

	QuestionScreen(final Component question) {
		super(question);
	}

	/** Asked again each time the screen is laid out. */
	abstract List<Answer> answers();

	@Override
	protected void init() {
		List<Answer> answers = this.answers();
		int left = (this.width - WIDTH) / 2;
		int y = (this.height - (answers.size() + 2) * ROW) / 2;
		StringWidget title = new StringWidget(this.title, this.font);
		title.setPosition((this.width - title.getWidth()) / 2, y);
		this.addRenderableWidget(title);
		for (Answer answer : answers) {
			y += ROW;
			this.addRenderableWidget(button(answer, left, y));
		}

		this.addRenderableWidget(button(new Answer(CommonComponents.GUI_CANCEL, this::onClose), left, y + ROW));
	}

	private static Button button(final Answer answer, final int x, final int y) {
		return Button.builder(answer.text, pressed -> answer.action.run()).bounds(x, y, WIDTH, 20).build();
	}
}
