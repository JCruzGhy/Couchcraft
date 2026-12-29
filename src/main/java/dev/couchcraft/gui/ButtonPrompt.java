package dev.couchcraft.gui;

import dev.couchcraft.input.PadButton;

/** A screen that can ask for a controller button. While it does, no button does what it usually does in a menu. */
public interface ButtonPrompt {
	boolean isWaitingForButton();

	void answer(PadButton button);
}
