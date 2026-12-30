package dev.couchcraft.gui;

import dev.couchcraft.context.Couch;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** Before a world opens: a card for each profile, starting on the one that played last with this controller. */
public final class WhoPlaysScreen extends Screen implements CursorHint {
	private static final int GAP = 6;
	/** At each side of the cards, for the bar when they don't fit. */
	private static final int MARGIN = 24;
	private static final int BUTTON_WIDTH = 150;

	private final Consumer<Profile> onChosen;
	private final Runnable onCancel;
	private @Nullable AbstractWidget cursorTarget;

	public WhoPlaysScreen(final Consumer<Profile> onChosen, final Runnable onCancel) {
		super(Component.translatable("couchcraft.profiles.who_plays"));
		this.onChosen = onChosen;
		this.onCancel = onCancel;
	}

	@Override
	protected void init() {
		HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
		layout.addTitleHeader(this.title, this.font);

		ScrollableLayout cards = new ScrollableLayout(this.minecraft, this.cards(), layout.getContentHeight());
		layout.addToContents(cards);

		LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(GAP));
		footer.addChild(
			Button.builder(Component.translatable("couchcraft.profiles.new"), button -> this.minecraft.gui.setScreen(NameEntryScreen.create(this, this.onChosen)))
				.width(BUTTON_WIDTH)
				.build()
		);
		footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button -> this.onClose()).width(BUTTON_WIDTH).build());

		layout.visitWidgets(this::addRenderableWidget);
		layout.arrangeElements();
	}

	private GridLayout cards() {
		List<Profile> profiles = Profiles.get().all();
		Gamepad pad = Couch.ready() ? Couch.primary().pad : null;
		Profile suggested = Profiles.suggestFor(pad == null ? null : pad.deviceKey(), profiles);
		int columns = Math.clamp((this.width - 2 * MARGIN) / (ProfileCard.WIDTH + GAP), 1, profiles.size());
		GridLayout grid = new GridLayout().spacing(GAP);
		GridLayout.RowHelper rows = grid.createRowHelper(columns);
		for (Profile profile : profiles) {
			ProfileCard card = rows.addChild(new ProfileCard(profile, () -> this.onChosen.accept(profile)));
			if (profile == suggested) {
				this.cursorTarget = card;
			}
		}

		return grid;
	}

	@Override
	public void onClose() {
		this.onCancel.run();
	}

	@Override
	public @Nullable AbstractWidget couchcraft$cursorTarget() {
		return this.cursorTarget;
	}
}
