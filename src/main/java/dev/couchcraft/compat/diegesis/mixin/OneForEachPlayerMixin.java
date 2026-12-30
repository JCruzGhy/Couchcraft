package dev.couchcraft.compat.diegesis.mixin;

import dev.couchcraft.compat.NotFinal;
import org.spongepowered.asm.mixin.Mixin;

/** See {@code SharedState}: what these keep in constants is replaced by that of each player. */
@NotFinal
@Mixin(targets = {
	"com.pockyl.diegesis.impl.client.ClientStations",
	"com.pockyl.diegesis.impl.client.HiddenBlocks",
	"com.pockyl.diegesis.impl.client.body.BodyAnimator",
	"com.pockyl.diegesis.impl.client.entity.EntityPoses",
	"com.pockyl.diegesis.impl.client.focus.FocusController",
	"com.pockyl.diegesis.impl.client.focus.FocusInput",
	"com.pockyl.diegesis.impl.client.focus.FocusScreen",
	"com.pockyl.diegesis.impl.client.focus.HotbarLayout",
	"com.pockyl.diegesis.impl.client.focus.Projector",
	"com.pockyl.diegesis.impl.client.hud.HudSlide",
	"com.pockyl.diegesis.impl.client.menu.MenuSession",
	"com.pockyl.diegesis.impl.client.motion.Beds",
	"com.pockyl.diegesis.impl.client.motion.Motions",
	"com.pockyl.diegesis.impl.client.render.ClearBlocks"
})
public abstract class OneForEachPlayerMixin {
}
