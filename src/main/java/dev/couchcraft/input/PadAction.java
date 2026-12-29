package dev.couchcraft.input;

import net.minecraft.network.chat.Component;

/** What a player can do in the world with a button of their choice. Those that Minecraft has a key for are called the same. */
public enum PadAction {
	JUMP(PadButton.A, "key.jump", "couchcraft.guide.jump"),
	SNEAK(PadButton.R3, "key.sneak", "couchcraft.guide.sneak"),
	SPRINT(PadButton.L3, "key.sprint", "couchcraft.guide.sprint"),
	ATTACK(PadButton.RT, "key.attack", "couchcraft.guide.attack"),
	USE(PadButton.LT, "key.use", "couchcraft.guide.use"),
	PICK(PadButton.X, "key.pickItem", "couchcraft.guide.pick"),
	DROP(PadButton.B, "key.drop", "couchcraft.guide.drop"),
	SWAP_HANDS(PadButton.DPAD_DOWN, "key.swapOffhand", "couchcraft.guide.swap_hands"),
	INVENTORY(PadButton.Y, "key.inventory", "couchcraft.guide.inventory"),
	PREVIOUS_ITEM(PadButton.LB, "couchcraft.action.previous_item", "couchcraft.guide.previous_item"),
	NEXT_ITEM(PadButton.RB, "couchcraft.action.next_item", "couchcraft.guide.next_item"),
	PERSPECTIVE(PadButton.DPAD_UP, "key.togglePerspective", "couchcraft.guide.perspective"),
	PLAYER_LIST(PadButton.BACK, "key.playerlist", "couchcraft.guide.player_list"),
	CRAFT(PadButton.DPAD_LEFT, "couchcraft.action.craft", "couchcraft.guide.craft"),
	CHAT(PadButton.DPAD_RIGHT, "key.chat", "couchcraft.guide.chat");

	private final PadButton defaultButton;
	private final String translationKey;
	private final String shortKey;

	PadAction(final PadButton defaultButton, final String translationKey, final String shortKey) {
		this.defaultButton = defaultButton;
		this.translationKey = translationKey;
		this.shortKey = shortKey;
	}

	public PadButton defaultButton() {
		return this.defaultButton;
	}

	public Component label() {
		return Component.translatable(this.translationKey);
	}

	/** Where there isn't much room. */
	public Component shortLabel() {
		return Component.translatable(this.shortKey);
	}
}
