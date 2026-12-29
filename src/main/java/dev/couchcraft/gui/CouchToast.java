package dev.couchcraft.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;

/** A notice in the corner of the live player's own view. */
public final class CouchToast {
	private static final SystemToast.SystemToastId ID = new SystemToast.SystemToastId();

	private CouchToast() {
	}

	public static void show(final Minecraft minecraft, final Component message) {
		SystemToast.addOrUpdate(minecraft.gui.toastManager(), ID, Component.translatableWithFallback("couchcraft.toast.title", "Couch Co-op"), message);
	}
}
