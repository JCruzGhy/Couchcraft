package dev.couchcraft.gui;

import com.mojang.blaze3d.Blaze3D;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import dev.couchcraft.profile.Skins;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.components.PlayerSkinWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.PlayerSkin;

/** What a profile looks like: a face for each skin there is, and the one under the cursor from head to toe. */
public final class SkinScreen extends Screen implements CursorHint {
	private static final int COLUMNS = 9;
	private static final int FACE = 24;
	private static final int GAP = 2;
	private static final int PREVIEW_WIDTH = 70;
	private static final int PREVIEW_HEIGHT = 120;
	private static final int GRID_WIDTH = COLUMNS * (FACE + GAP) - GAP;
	private static final int MARGIN = 10;
	private static final int ROW = 20;
	/** As many as fit beside the preview. */
	private static final int MAX_IMAGES = 2 * COLUMNS;

	private final Screen parent;
	private final Profile profile;
	private final List<FaceButton> faces = new ArrayList<>();

	public SkinScreen(final Screen parent, final Profile profile) {
		super(Component.translatable("couchcraft.skin.title", profile.name()));
		this.parent = parent;
		this.profile = profile;
		Skins.forgetImages();
	}

	@Override
	protected void init() {
		this.faces.clear();
		int left = (this.width - GRID_WIDTH - MARGIN - PREVIEW_WIDTH) / 2;
		int top = Math.max(MARGIN, (this.height - ROW - PREVIEW_HEIGHT - MARGIN - ROW) / 2);
		StringWidget title = new StringWidget(this.title, this.font);
		title.setPosition((this.width - title.getWidth()) / 2, top);
		this.addRenderableWidget(title);

		int next = this.addFaces(Skins.ofTheGame(), left, top + ROW);
		List<String> images = Skins.images();
		this.addFaces(images.subList(0, Math.min(images.size(), MAX_IMAGES)), left, next);

		PlayerSkinWidget preview = new PlayerSkinWidget(PREVIEW_WIDTH, PREVIEW_HEIGHT, this.minecraft.getEntityModels(), this::shown);
		preview.setPosition(left + GRID_WIDTH + MARGIN, top + ROW);
		// Only to look at: the cursor has nothing to do there.
		preview.active = false;
		this.addRenderableWidget(preview);

		int bottom = top + ROW + PREVIEW_HEIGHT + MARGIN;
		int half = (GRID_WIDTH + MARGIN + PREVIEW_WIDTH - GAP) / 2;
		this.addRenderableWidget(
			Button.builder(Component.translatable("couchcraft.skin.folder"), button -> Blaze3D.openPath(Skins.folder()))
				.bounds(left, bottom, half, ROW)
				.tooltip(Tooltip.create(Component.translatable("couchcraft.skin.folder_hint")))
				.build()
		);
		this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.onClose()).bounds(left + half + GAP, bottom, half, ROW).build());
	}

	/** @return where the next row goes */
	private int addFaces(final List<String> skins, final int left, final int top) {
		for (int i = 0; i < skins.size(); i++) {
			FaceButton face = new FaceButton(left + i % COLUMNS * (FACE + GAP), top + i / COLUMNS * (FACE + GAP), skins.get(i));
			this.faces.add(this.addRenderableWidget(face));
		}

		return top + Math.ceilDiv(skins.size(), COLUMNS) * (FACE + GAP) + GAP;
	}

	/** The one under the cursor, or else the one they have. */
	private PlayerSkin shown() {
		PlayerSkin pointed = this.faces.stream().filter(AbstractWidget::isHovered).findFirst().map(face -> Skins.named(face.skin)).orElse(null);
		PlayerSkin shown = pointed != null ? pointed : Skins.of(this.profile.id());
		return shown != null ? shown : DefaultPlayerSkin.get(this.profile.id());
	}

	private void choose(final String skin) {
		Component problem = Profiles.get().changeSkin(this.profile, skin);
		if (problem != null) {
			CouchToast.show(this.minecraft, problem);
		}
	}

	@Override
	public AbstractWidget couchcraft$cursorTarget() {
		return this.faces.stream().filter(face -> face.skin.equals(this.profile.skin())).findFirst().orElse(this.faces.getFirst());
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	private final class FaceButton extends AbstractButton {
		private static final int CHOSEN = 0xFFFFC400;
		private final String skin;

		private FaceButton(final int x, final int y, final String skin) {
			super(x, y, FACE, FACE, Component.literal(skin));
			this.skin = skin;
		}

		@Override
		public void onPress(final InputWithModifiers input) {
			SkinScreen.this.choose(this.skin);
		}

		@Override
		protected void extractContents(final GuiGraphicsExtractor graphics) {
			this.extractDefaultSprite(graphics);
			PlayerSkin loaded = Skins.named(this.skin);
			if (loaded != null) {
				PlayerFaceExtractor.extractRenderState(graphics, loaded, this.getX() + 4, this.getY() + 4, FACE - 8);
			}

			if (this.skin.equals(SkinScreen.this.profile.skin())) {
				graphics.outline(this.getX(), this.getY(), FACE, FACE, CHOSEN);
			}
		}

		@Override
		protected void updateWidgetNarration(final NarrationElementOutput output) {
			this.defaultButtonNarrationText(output);
		}
	}
}
