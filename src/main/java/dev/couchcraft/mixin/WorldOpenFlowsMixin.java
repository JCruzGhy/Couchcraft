package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.couchcraft.context.HostSeat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Every way to open a world that is already there comes through here: the list, Continue and quick play. */
@Mixin(WorldOpenFlows.class)
public abstract class WorldOpenFlowsMixin {
	@Shadow
	@Final
	private Minecraft minecraft;

	@WrapMethod(method = "openWorld")
	private void couchcraft$askWhoPlays(final String levelId, final Runnable onCancel, final Operation<Void> original) {
		Runnable cancel = () -> {
			HostSeat.forget();
			onCancel.run();
		};
		HostSeat.ask(this.minecraft, this.minecraft.getLevelSource().getLevelPath(levelId), () -> original.call(levelId, cancel), onCancel);
	}
}
