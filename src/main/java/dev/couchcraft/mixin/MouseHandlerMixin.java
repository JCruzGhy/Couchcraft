package dev.couchcraft.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import dev.couchcraft.context.Couch;
import dev.couchcraft.context.PlayerContext;
import dev.couchcraft.context.VirtualWindow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Two kinds of mouse handler exist on the couch:
 * <ul>
 *   <li>the real one (P1), whose position is in window coordinates and is remapped into P1's viewport;</li>
 *   <li>guests' virtual ones, driven by their controller cursor in viewport coordinates, which must never touch the OS cursor.</li>
 * </ul>
 */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
	@Shadow
	private double xpos;

	@Shadow
	private double ypos;

	@Shadow
	public abstract double getScaledXPos(Window window);

	@Shadow
	public abstract double getScaledYPos(Window window);

	private boolean couchcraft$isReal() {
		return !Couch.ready() || Couch.primary().mouseHandler == (Object)this;
	}

	@Inject(method = "getScaledXPos(Lcom/mojang/blaze3d/platform/Window;)D", at = @At("HEAD"), cancellable = true)
	private void couchcraft$scaledX(final Window window, final CallbackInfoReturnable<Double> cir) {
		VirtualWindow.Frame frame = VirtualWindow.active();
		if (frame != null && this.couchcraft$isReal()) {
			cir.setReturnValue((this.xpos - frame.screenX()) * frame.guiScaledWidth() / frame.screenWidth());
		}
	}

	@Inject(method = "getScaledYPos(Lcom/mojang/blaze3d/platform/Window;)D", at = @At("HEAD"), cancellable = true)
	private void couchcraft$scaledY(final Window window, final CallbackInfoReturnable<Double> cir) {
		VirtualWindow.Frame frame = VirtualWindow.active();
		if (frame != null && this.couchcraft$isReal()) {
			cir.setReturnValue((this.ypos - frame.screenY()) * frame.guiScaledHeight() / frame.screenHeight());
		}
	}

	/** P1 can play with a controller while the mouse is on the table, or in use in another window. */
	@Inject(method = "onMove", at = @At("HEAD"), cancellable = true)
	private void couchcraft$controllerKeepsTheCursor(
		final long handle, final double xpos, final double ypos, final double xrel, final double yrel, final CallbackInfo ci
	) {
		if (Couch.ready() && this.couchcraft$isReal() && !Couch.primary().controller.menu().letsMouseMove(xpos, ypos)) {
			ci.cancel();
		}
	}

	/** The keyboard on screen is on top of the menu. The button isn't even down for the menu, or it could drag something. */
	@Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
	private void couchcraft$clickKeyboardFirst(final long handle, final MouseButtonInfo button, final int action, final CallbackInfo ci) {
		PlayerContext player = Couch.current();
		if (player != null && player.mouseHandler == (Object)this) {
			Window window = Minecraft.getInstance().getWindow();
			MouseButtonEvent event = new MouseButtonEvent(this.getScaledXPos(window), this.getScaledYPos(window), button);
			if (player.controller.menu().clickKeyboard(event, action == InputConstants.PRESS)) {
				ci.cancel();
			}
		}
	}

	/** On Windows and Linux vanilla polls the physical keyboard again when an inventory closes. Only P1 owns it. */
	@WrapWithCondition(method = "grabMouse", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;setAll()V"))
	private boolean couchcraft$restoreOnlyRealKeyboard() {
		return this.couchcraft$isReal();
	}

	/** Vanilla puts the cursor in the middle of the window when a screen opens or closes: here, of P1's own view. */
	@WrapOperation(
		method = {"grabMouse", "releaseMouse"},
		at = {
			@At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/InputConstants;grabMouse(Lcom/mojang/blaze3d/platform/Window;DD)V"),
			@At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/InputConstants;releaseMouse(Lcom/mojang/blaze3d/platform/Window;DD)V")
		},
		require = 2
	)
	private void couchcraft$centerInOwnView(final Window window, final double x, final double y, final Operation<Void> original) {
		if (this.couchcraft$isReal()) {
			this.xpos = VirtualWindow.originX() + x;
			this.ypos = VirtualWindow.originY() + y;
			original.call(window, this.xpos, this.ypos);
		}
	}

	/** Controllers keep working when the window is unfocused, so a guest's virtual mouse doesn't care about focus. */
	@WrapOperation(
		method = {"grabMouse", "onMove", "handleAccumulatedMovement"},
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isWindowActive()Z")
	)
	private boolean couchcraft$guestsIgnoreFocus(final Minecraft instance, final Operation<Boolean> original) {
		return !this.couchcraft$isReal() || original.call(instance);
	}

	@Inject(method = "resyncMousePosition", at = @At("HEAD"), cancellable = true)
	private void couchcraft$guestsHaveNoOsCursor(final CallbackInfo ci) {
		if (!this.couchcraft$isReal()) {
			ci.cancel();
		}
	}
}
