package dev.couchcraft.gui;

import com.mojang.logging.LogUtils;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelStorageException;
import net.minecraft.world.level.storage.LevelSummary;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;

/** For the title screen: opens the world that was played last. It can't be seen until that world is known, or if there is none. */
public final class ContinueButton extends Button.Plain {
	private static final Logger LOGGER = LogUtils.getLogger();
	private @Nullable LevelSummary world;
	private boolean searching = true;

	public ContinueButton(final Minecraft minecraft, final int x, final int y, final int width, final int height) {
		super(x, y, width, height, CommonComponents.EMPTY, button -> ((ContinueButton)button).open(minecraft), DEFAULT_NARRATION);
		this.visible = false;
		lastPlayed(minecraft).thenAcceptAsync(this::offer, minecraft);
	}

	/** Reads the saves the way vanilla's list of worlds does, without holding the game up. */
	private static CompletableFuture<Optional<LevelSummary>> lastPlayed(final Minecraft minecraft) {
		try {
			return minecraft.getLevelSource()
				.loadLevelSummaries(minecraft.getLevelSource().findLevelCandidates())
				.thenApply(worlds -> worlds.stream().filter(ContinueButton::canOpen).findFirst())
				.exceptionally(ContinueButton::noWorld);
		} catch (LevelStorageException e) {
			return CompletableFuture.completedFuture(noWorld(e));
		}
	}

	private static Optional<LevelSummary> noWorld(final Throwable reason) {
		LOGGER.warn("[Couchcraft] Could not look for the last world", reason);
		return Optional.empty();
	}

	private static boolean canOpen(final LevelSummary world) {
		return world.primaryActionActive() && !(world instanceof LevelSummary.SymlinkLevelSummary);
	}

	private void offer(final Optional<LevelSummary> found) {
		this.searching = false;
		found.ifPresent(summary -> {
			this.world = summary;
			this.setMessage(Component.translatable("couchcraft.title.continue", summary.getLevelName()));
			this.visible = true;
		});
	}

	private void open(final Minecraft minecraft) {
		if (this.world != null) {
			minecraft.createWorldOpenFlows().openWorld(this.world.getLevelId(), () -> minecraft.gui.setScreen(new TitleScreen()));
		}
	}

	/** Whether there is, or may still be, a world to go on with. */
	public boolean isUseful() {
		return this.searching || this.visible;
	}
}
