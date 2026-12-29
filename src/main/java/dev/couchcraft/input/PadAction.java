package dev.couchcraft.input;

import net.minecraft.network.chat.Component;

/** What a player can do in the world with a button of their choice. Those that Minecraft has a key for are called the same. */
public enum PadAction {
	JUMP(PadButton.A, "key.jump"),
	SNEAK(PadButton.R3, "key.sneak"),
	SPRINT(PadButton.L3, "key.sprint"),
	ATTACK(PadButton.RT, "key.attack"),
	USE(PadButton.LT, "key.use"),
	PICK(PadButton.X, "key.pickItem"),
	DROP(PadButton.B, "key.drop"),
	SWAP_HANDS(PadButton.DPAD_DOWN, "key.swapOffhand"),
	INVENTORY(PadButton.Y, "key.inventory"),
	PREVIOUS_ITEM(PadButton.LB, "couchcraft.action.previous_item"),
	NEXT_ITEM(PadButton.RB, "couchcraft.action.next_item"),
	PERSPECTIVE(PadButton.DPAD_UP, "key.togglePerspective"),
	PLAYER_LIST(PadButton.BACK, "key.playerlist"),
	CHAT(PadButton.DPAD_RIGHT, "key.chat");

	private final PadButton defaultButton;
	private final String translationKey;

	PadAction(final PadButton defaultButton, final String translationKey) {
		this.defaultButton = defaultButton;
		this.translationKey = translationKey;
	}

	public PadButton defaultButton() {
		return this.defaultButton;
	}

	public Component label() {
		return Component.translatable(this.translationKey);
	}
}
