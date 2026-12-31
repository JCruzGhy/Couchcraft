package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.couchcraft.context.PacketTurns;
import net.minecraft.client.Minecraft;
import net.minecraft.network.PacketProcessor;
import org.spongepowered.asm.mixin.Mixin;

/** The server of the same computer has one too, on its own thread. */
@Mixin(PacketProcessor.class)
public abstract class PacketQueueMixin {
	@WrapMethod(method = "processQueuedPackets")
	private void couchcraft$byTurns(final Operation<Void> original) {
		if (Minecraft.getInstance().isSameThread()) {
			PacketTurns.during(original::call);
		} else {
			original.call();
		}
	}
}
