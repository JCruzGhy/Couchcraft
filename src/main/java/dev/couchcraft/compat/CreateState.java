package dev.couchcraft.compat;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;

/**
 * What Create keeps of whoever is playing: the train they drive, what they have in their hands and the block they are pointing at. The trains
 * and tracks they know of too, because the mod forgets them all when somebody leaves.
 */
final class CreateState {
	private static final String CREATE = "com.simibubi.create.";
	private static final String CONTENT = CREATE + "content.";
	private static final String TRAINS = CONTENT + "trains.";
	private static final String KINETICS = CONTENT + "kinetics.";
	private static final String LOGISTICS = CONTENT + "logistics.";
	private static final String CATNIP = "net.createmod.catnip.";
	private static final Supplier<Object> NO_BLOCK = () -> -1L;

	private CreateState() {
	}

	static PlayerStatics addTo(final PlayerStatics statics) throws ReflectiveOperationException {
		statics.empty(CATNIP + "animation.AnimationTickHolder", "ticks", "pausedTicks");
		statics.made(CATNIP + "outliner.Outliner", "instance");
		statics.made(CATNIP + "ghostblock.GhostBlocks", "instance");
		statics.fresh(CATNIP + "gui.ScreenOpener", "backStack", ArrayDeque::new);
		statics.made(CREATE + "CreateClient", "RAILWAYS", "VALUE_SETTINGS_HANDLER", "GLUE_HANDLER", "SCHEMATIC_HANDLER", "SCHEMATIC_AND_QUILL_HANDLER",
			"POTATO_CANNON_RENDER_HANDLER", "ZAPPER_RENDER_HANDLER");
		addDriving(statics);
		addTracks(statics);
		addHands(statics);
		addMachines(statics);
		return statics;
	}

	private static void addDriving(final PlayerStatics statics) throws ReflectiveOperationException {
		for (String dial : List.of("displayedSpeed", "displayedThrottle", "displayedPromptSize")) {
			statics.fresh(TRAINS + "TrainHUD", dial, gradual("linear", 0.0));
		}

		String controls = CONTENT + "contraptions.actors.trainControls.ControlsHandler";
		statics.fresh(controls, "currentlyPressed", HashSet::new);
		statics.fresh(controls, "entityRef", () -> new WeakReference<>(null));
		statics.empty(controls, "packetCooldown", "controlsPos");
		statics.empty(CONTENT + "contraptions.actors.seat.ContraptionPlayerPassengerRotation", "prevId", "prevYaw", "prevPitch");
		statics.empty(TRAINS + "TrainHUD", "editedThrottle", "hudPacketCooldown", "honkPacketCooldown", "currentPrompt", "currentPromptShadow",
			"promptKeepAlive", "usedToHonk");
		statics.fresh(TRAINS + "CameraDistanceModifier", "multiplier", gradual("linear", 1.0));
		String angles = CREATE + "foundation.utility.CameraAngleAnimationService";
		statics.fresh(angles, "yRotation", gradual("angular", 0.0));
		statics.fresh(angles, "xRotation", gradual("angular", 0.0));
		statics.fresh(angles, "animationSpeed", () -> -1.0F);
		statics.first(angles, "animationMode");
		String remote = CONTENT + "redstone.link.controller.LinkedControllerClientHandler";
		statics.first(remote, "MODE");
		statics.fresh(remote, "currentlyPressed", HashSet::new);
		statics.fresh(remote, "selectedLocation", () -> BlockPos.ZERO);
		statics.empty(remote, "lecternPos", "packetCooldown");
	}

	/** One of the values that Create changes little by little. */
	private static Supplier<Object> gradual(final String kind, final double start) throws ReflectiveOperationException {
		Class<?> type = Class.forName(CATNIP + "animation.LerpedFloat", false, CreateState.class.getClassLoader());
		Method make = type.getMethod(kind);
		Method startWith = type.getMethod("startWithValue", double.class);
		return () -> {
			try {
				return startWith.invoke(make.invoke(null), start);
			} catch (ReflectiveOperationException e) {
				throw new IllegalStateException("Could not make another " + type, e);
			}
		};
	}

	private static void addTracks(final PlayerStatics statics) throws ReflectiveOperationException {
		String relocator = TRAINS + "entity.TrainRelocatorClient";
		statics.fresh(relocator, "hoveredEntity", () -> new WeakReference<>(null));
		statics.fresh(relocator, "toVisualise", ArrayList::new);
		statics.empty(relocator, "relocatingTrain", "relocatingOrigin", "relocatingEntityId", "lastHoveredPos", "lastHoveredBezierSegment", "lastHoveredResult");
		statics.empty(TRAINS + "track.TrackPlacementClient", "lastLineCount", "hintPos", "hintAngle", "hints", "extraTipWarmup");
		statics.empty(TRAINS + "track.TrackTargetingClient", "lastHovered", "lastDirection", "lastType", "lastHoveredBezierSegment", "lastResult",
			"lastLocation");
	}

	private static void addHands(final PlayerStatics statics) throws ReflectiveOperationException {
		String blueprint = CONTENT + "equipment.blueprint.BlueprintOverlayRenderer";
		statics.fresh(blueprint, "ingredients", ArrayList::new);
		statics.fresh(blueprint, "results", ArrayList::new);
		statics.empty(blueprint, "active", "empty", "noOutput", "lastSneakState", "lastTargetedSection", "shopContext", "resultCraftable");
		statics.empty(CONTENT + "equipment.extendoGrip.ExtendoGripRenderHandler", "mainHandAnimation", "lastMainHandAnimation", "holding");
		statics.empty(CONTENT + "equipment.goggles.GoggleOverlayRenderer", "hoverTicks", "lastHovered");
		statics.empty(CONTENT + "equipment.toolbox.ToolboxHandlerClient", "COOLDOWN");
		statics.empty(CONTENT + "equipment.zapper.terrainzapper.WorldshaperRenderHandler", "renderedPositions");
		statics.empty(CONTENT + "contraptions.minecart.CouplingHandlerClient", "selectedCart");
		statics.empty(CONTENT + "contraptions.wrench.RadialWrenchHandler", "COOLDOWN");
		statics.empty(CREATE + "foundation.blockEntity.behaviour.scrollValue.ScrollValueHandler", "lastPassiveScroll", "passiveScroll");
	}

	private static void addMachines(final PlayerStatics statics) throws ReflectiveOperationException {
		String arm = KINETICS + "mechanicalArm.ArmInteractionPointHandler";
		statics.fresh(arm, "currentSelection", ArrayList::new);
		statics.fresh(arm, "lastBlockPos", NO_BLOCK);
		statics.empty(arm, "currentItem");
		String ejector = LOGISTICS + "depot.EjectorTargetHandler";
		statics.fresh(ejector, "lastHoveredBlockPos", NO_BLOCK);
		statics.empty(ejector, "currentSelection", "currentItem", "launcher");
		statics.empty(KINETICS + "chainConveyor.ChainConveyorConnectionHandler", "firstPos", "firstDim");
		statics.empty(KINETICS + "chainConveyor.ChainConveyorInteractionHandler", "selectedLift", "selectedChainPosition", "selectedConnection",
			"selectedBakedPosition", "selectedShape");
		statics.empty(KINETICS + "chainConveyor.ChainConveyorRidingHandler", "ridingChainConveyor", "chainPosition", "ridingConnection", "flipped",
			"catchingUp");
		statics.empty(KINETICS + "fan.AirCurrentClient", "isClientPlayerInAirCurrent", "flyingSound");
		statics.empty(LOGISTICS + "factoryBoard.FactoryPanelConnectionHandler", "connectingFrom", "connectingFromBox", "relocating", "validRelocationTarget");
		statics.empty(LOGISTICS + "packagePort.PackagePortTargetSelectionHandler", "activePackageTarget", "exactPositionOfTarget", "isPostbox");
		statics.empty(LOGISTICS + "packagerLink.LogisticallyLinkedClientHandler", "previouslyHeldFrequency");
		statics.empty(CONTENT + "redstone.displayLink.ClickToLinkHandler", "lastShownPos", "lastShownAABB");
	}
}
