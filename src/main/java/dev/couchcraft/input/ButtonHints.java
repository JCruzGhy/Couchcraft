package dev.couchcraft.input;

import dev.couchcraft.compat.Compat;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.crafting.Craft;
import dev.couchcraft.gui.ButtonPrompt;
import dev.couchcraft.gui.CraftScreen;
import dev.couchcraft.gui.MovingMap;
import dev.couchcraft.mixin.access.AbstractContainerScreenInvoker;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.WinScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

/** What the buttons of a player's controller do right now, for those who don't know them yet. Only what depends on the moment. */
public final class ButtonHints {
	/** @param symbol what is printed on it, for the brand of the controller */
	public record Hint(Function<PadBrand, String> symbol, Component action) {
	}

	private ButtonHints() {
	}

	/** For {@code player}, who must be live. None if they turned them off or play without a controller. */
	public static List<Hint> of(final Minecraft minecraft, final PlayerContext player) {
		if (player.pad == null || !player.controls().buttonHints) {
			return List.of();
		}

		Screen screen = minecraft.gui.screen();
		if (screen != null) {
			return inMenu(minecraft, player.controller.menu(), screen);
		}

		return minecraft.player == null || minecraft.player.isSpectator() ? List.of() : inWorld(minecraft, player, minecraft.player);
	}

	private static Hint hint(final PadButton button, final String action) {
		return new Hint(button::symbol, Component.translatable(action));
	}

	// ---------------------------------------------------------------- menus

	private static List<Hint> inMenu(final Minecraft minecraft, final MenuControls menu, final Screen screen) {
		if (screen instanceof ButtonPrompt prompt && prompt.isWaitingForButton()) {
			return List.of();
		}

		if (menu.keyboard() != null) {
			return List.of(hint(PadButton.A, "couchcraft.does.type"), hint(PadButton.B, "couchcraft.does.close_keyboard"));
		}

		if (screen instanceof WinScreen) {
			return List.of(hint(PadButton.A, "couchcraft.does.speed_up"), hint(PadButton.B, "couchcraft.does.skip"));
		}

		if (screen instanceof MovingMap) {
			return onMap(menu);
		}

		if (screen instanceof CraftScreen crafting) {
			return inCrafting(menu, crafting);
		}

		List<Hint> hints = new ArrayList<>();
		if (screen instanceof AbstractContainerScreen<?> container) {
			if (menu.isOnButton()) {
				hints.add(hint(PadButton.A, "couchcraft.does.choose"));
			} else {
				addSlotHints(hints, container.getMenu().getCarried(), ((AbstractContainerScreenInvoker)container).couchcraft$hoveredSlot(), SlotControls.at(container));
			}

			hints.add(hint(PadButton.B, "couchcraft.does.close"));
			return hints;
		}

		hints.add(hint(PadButton.A, "couchcraft.does.choose"));
		if (screen.shouldCloseOnEsc()) {
			hints.add(hint(PadButton.B, minecraft.level == null ? "couchcraft.does.back" : "couchcraft.does.close"));
		}

		return hints;
	}

	private static List<Hint> onMap(final MenuControls menu) {
		List<Hint> hints = new ArrayList<>();
		hints.add(new Hint(brand -> "LS", Component.translatable("couchcraft.does.move_map")));
		hints.add(new Hint(brand -> "RS", Component.translatable("couchcraft.does.zoom_map")));
		hints.add(menu.isOnButton() ? hint(PadButton.A, "couchcraft.does.choose") : hint(PadButton.Y, "couchcraft.does.use_map"));
		hints.add(hint(PadButton.B, "couchcraft.does.close"));
		return hints;
	}

	private static List<Hint> inCrafting(final MenuControls menu, final CraftScreen screen) {
		List<Hint> hints = new ArrayList<>();
		Optional<Craft> craft = screen.pointed();
		if (craft.isEmpty() && menu.isOnButton()) {
			hints.add(hint(PadButton.A, "couchcraft.does.choose"));
		} else if (craft.filter(Craft::isPossible).isPresent()) {
			hints.add(hint(PadButton.A, "couchcraft.does.make"));
			hints.add(hint(PadButton.X, "couchcraft.does.make_all"));
		}

		hints.add(hint(PadButton.RB, "couchcraft.does.next_tab"));
		hints.add(hint(PadButton.B, "couchcraft.does.close"));
		return hints;
	}

	private static void addSlotHints(final List<Hint> hints, final ItemStack carried, final @Nullable SlotWidget hovered, final SlotControls controls) {
		if (!carried.isEmpty()) {
			hints.add(hint(PadButton.A, hovered == null ? "couchcraft.does.throw" : "couchcraft.does.put"));
			hints.add(hint(PadButton.Y, hovered == null ? "couchcraft.does.throw_one" : "couchcraft.does.put_one"));
		} else if (hovered != null && hovered.slot().hasItem()) {
			hints.add(hint(PadButton.A, "couchcraft.does.take"));
			hints.add(hint(controls.move, "couchcraft.does.move"));
			if (hovered.slot().getItem().getCount() > 1) {
				hints.add(hint(controls.split, "couchcraft.does.take_half"));
			}
		}
	}

	// ---------------------------------------------------------------- the world

	private static List<Hint> inWorld(final Minecraft minecraft, final PlayerContext context, final LocalPlayer player) {
		if (Compat.keyInsteadOf(PadAction.PICK, player).isPresent()) {
			return List.of(
				hint(context.controls().button(PadAction.PICK), "couchcraft.does.press_wound"),
				hint(context.controls().button(PadAction.SWAP_HANDS), "couchcraft.does.give_up")
			);
		}

		List<Hint> hints = new ArrayList<>();
		HitResult target = minecraft.hitResult;
		if (target != null && target.getType() != HitResult.Type.MISS) {
			hints.add(hint(context.controls().button(PadAction.ATTACK), target.getType() == HitResult.Type.ENTITY ? "couchcraft.does.attack" : "couchcraft.does.mine"));
		}

		String use = use(player, target);
		if (use != null) {
			hints.add(hint(context.controls().button(PadAction.USE), use));
		}

		if (player.isPassenger()) {
			hints.add(hint(context.controls().button(PadAction.SNEAK), "couchcraft.does.get_off"));
		}

		hints.add(hint(context.controls().button(PadAction.INVENTORY), "couchcraft.does.inventory"));
		if (ModKeys.exist(minecraft.options.keyMappings)) {
			hints.add(hint(context.controls().button(PadAction.PLAYER_LIST), "couchcraft.does.mod_keys"));
		}

		return hints;
	}

	/** What using does with that target and what is in the main hand, if it can be told. */
	private static @Nullable String use(final LocalPlayer player, final @Nullable HitResult target) {
		boolean onBlock = target instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK;
		String onIt = onBlock ? useOnBlock(player, ((BlockHitResult)target).getBlockPos()) : null;
		if (onIt != null) {
			return onIt;
		}

		ItemStack held = player.getMainHandItem();
		if (held.getItem() instanceof BlockItem) {
			return onBlock ? "couchcraft.does.place" : null;
		}

		return switch (held.getUseAnimation()) {
			case EAT -> canConsume(player, held) ? "couchcraft.does.eat" : null;
			case DRINK -> canConsume(player, held) ? "couchcraft.does.drink" : null;
			case BLOCK -> "couchcraft.does.defend";
			case BOW, CROSSBOW, TRIDENT -> "couchcraft.does.aim";
			default -> null;
		};
	}

	private static boolean canConsume(final LocalPlayer player, final ItemStack held) {
		Consumable consumable = held.get(DataComponents.CONSUMABLE);
		return consumable == null || consumable.canConsume(player, held);
	}

	private static @Nullable String useOnBlock(final LocalPlayer player, final BlockPos pos) {
		BlockState state = player.level().getBlockState(pos);
		if (state.getBlock() instanceof BedBlock) {
			return "couchcraft.does.sleep";
		}

		if (state.getBlock() instanceof LeverBlock || state.getBlock() instanceof ButtonBlock) {
			return "couchcraft.does.press";
		}

		if (state.getMenuProvider(player.level(), pos) != null) {
			return "couchcraft.does.open";
		}

		if (!state.hasProperty(BlockStateProperties.OPEN) || state.is(Blocks.IRON_DOOR) || state.is(Blocks.IRON_TRAPDOOR)) {
			return null;
		}

		return state.getValue(BlockStateProperties.OPEN) ? "couchcraft.does.close" : "couchcraft.does.open";
	}
}
