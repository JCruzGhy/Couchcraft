package dev.couchcraft.dev;

import dev.couchcraft.gui.ContinueButton;
import dev.couchcraft.gui.WhoPlaysScreen;

/** The last world again with Continue, which may ask who plays. */
final class Opening extends AtTheTitle {
	private Opening(final VirtualPad host) {
		super(host);
		this.press(ContinueButton.class::isInstance);
	}

	static Opening withoutAsking(final VirtualPad host) {
		return new Opening(host);
	}

	/** @param capture a name for a picture of who can be chosen */
	static Opening as(final VirtualPad host, final String profile, final String capture) {
		Opening opening = new Opening(host);
		opening.waitFor(WhoPlaysScreen.class, 500L);
		opening.goTo(widget -> widget.getMessage().getString().equals(profile));
		opening.then(() -> Capture.request(capture));
		opening.press(widget -> widget.getMessage().getString().equals(profile));
		return opening;
	}
}
