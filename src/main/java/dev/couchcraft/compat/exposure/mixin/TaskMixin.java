package dev.couchcraft.compat.exposure.mixin;

import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import io.github.mortuusars.exposure.util.cycles.task.Task;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * A photograph is sent to the server from another thread, through the connection of whoever is live at that moment. If it wasn't the one who
 * took it, the server threw it away, and it came out white. The last step is now taken in the turn of whoever began.
 */
@Mixin(Task.class)
public abstract class TaskMixin<T> {
	@ModifyVariable(method = "acceptAsync", at = @At("HEAD"), argsOnly = true)
	private Consumer<T> couchcraft$inTheirTurn(final Consumer<T> last) {
		PlayerContext player = Couch.current();
		return Couch.isSplit() ? result -> Minecraft.getInstance().execute(Couch.forPlayer(player, () -> last.accept(result))) : last;
	}
}
