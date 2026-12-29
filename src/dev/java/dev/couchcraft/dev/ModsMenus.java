package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import dev.couchcraft.input.PadButton;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import org.lwjgl.sdl.SDLGamepad;

/** Both players place and use a block of the same kind at once, one of each kind that does something. */
final class ModsMenus extends Steps {
	private static final int LEFT_TRIGGER = SDLGamepad.SDL_GAMEPAD_AXIS_LEFT_TRIGGER;

	private final VirtualPad host;
	private final VirtualPad pad;
	private final Screen[] opened = new Screen[2];

	ModsMenus(final VirtualPad host, final VirtualPad pad) {
		this.host = host;
		this.pad = pad;
	}

	@Override
	void write() {
		Map<Class<?>, Block> oneOfEachKind = new LinkedHashMap<>();
		BuiltInRegistries.BLOCK.stream()
			.filter(block -> ModsSuite.isFromAMod(BuiltInRegistries.BLOCK.getKey(block)) && block.asItem() != Items.AIR && doesSomething(block))
			.forEach(block -> oneOfEachKind.putIfAbsent(block.getClass(), block));
		oneOfEachKind.values().forEach(this::useBoth);
		this.at(100L, "the last ones go", Arena::clear);
	}

	/** It keeps something inside, or the mod says what happens on using it. */
	private static boolean doesSomething(final Block block) {
		Stream<Class<?>> ofTheMod = Stream.<Class<?>>iterate(block.getClass(), Class::getSuperclass).takeWhile(type -> !type.getPackageName().startsWith("net.minecraft"));
		return block instanceof EntityBlock || ofTheMod.flatMap(type -> Stream.of(type.getDeclaredMethods())).anyMatch(method -> method.getName().equals("useWithoutItem"));
	}

	private void useBoth(final Block block) {
		Identifier id = BuiltInRegistries.ITEM.getKey(block.asItem());
		String name = id.getNamespace() + "-" + id.getPath();
		this.at(100L, "one " + id + " for each", () -> {
			Arena.fill(-3, 0, 1, 11, 4, 6, "air");
			Harness.command("item replace entity @a weapon.mainhand with " + id);
			ModsSuite.toTheirPlaces(0.0);
		});
		this.pullBoth("both place it");
		this.at(100L, "with nothing in their hands", () -> {
			Harness.command("item replace entity @a weapon.mainhand with air");
			ModsSuite.toTheirPlaces(0.3);
		});
		this.pullBoth("both use it");
		this.at(250L, "check each has their own", () -> {
			this.opened[0] = Players.get(0).gui.screen();
			this.opened[1] = Players.get(1).gui.screen();
			check("menu-" + name, isOneForEach(this.opened[0], this.opened[1]), "P1 " + this.opened[0] + ", P2 " + this.opened[1]);
			if (this.opened[1] != null) {
				Capture.request("menu-" + name);
			}
		});
		this.tap(50L, this.pad, PadButton.B, "P2 presses B");
		this.at(50L, "check only P2's closed", () -> check(
			"menu-p2-closes-" + name, isOpen(0, this.opened[0]) && isOpen(1, null), "P1 " + Players.get(0).gui.screen() + ", P2 " + Players.get(1).gui.screen()
		));
		this.tap(50L, this.host, PadButton.B, "P1 presses B");
		this.at(50L, "whatever is still open closes", () -> Players.forEach(slot -> Players.openScreen(slot, null)));
	}

	private void pullBoth(final String label) {
		this.at(200L, label, () -> {
			this.host.trigger(LEFT_TRIGGER, true);
			this.pad.trigger(LEFT_TRIGGER, true);
		});
		this.at(100L, label + " (released)", () -> {
			this.host.trigger(LEFT_TRIGGER, false);
			this.pad.trigger(LEFT_TRIGGER, false);
		});
	}

	/** Many have no menu. Then nobody gets one. */
	private static boolean isOneForEach(final Screen first, final Screen second) {
		return first == null || second == null ? first == second : first != second && first.getClass() == second.getClass();
	}

	private static boolean isOpen(final int slot, final Screen screen) {
		return Players.get(slot).gui.screen() == screen;
	}
}
