package dev.couchcraft.context;

import dev.couchcraft.compat.Compat;
import dev.couchcraft.config.ControlSettings;
import dev.couchcraft.config.CouchConfig;
import dev.couchcraft.input.Gamepad;
import dev.couchcraft.input.PadController;
import dev.couchcraft.mixin.access.CloudRendererInvoker;
import dev.couchcraft.mixin.access.HudAccessor;
import dev.couchcraft.mixin.access.MinecraftAccessor;
import dev.couchcraft.mixin.access.ParticleEngineAccessor;
import dev.couchcraft.profile.PlayerColor;
import dev.couchcraft.profile.Profile;
import dev.couchcraft.profile.Profiles;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

/**
 * Everything that vanilla keeps as "the" player on the {@link Minecraft} singleton, for one couch player.
 * Slot 0 is the primary player and owns vanilla's original instances; guests get their own.
 */
public final class PlayerContext {
	public final int slot;
	public final boolean primary;
	private GuestStage stage;
	private @Nullable Profile profile;
	private PlayerColor color = PlayerColor.YELLOW;
	private @Nullable Connection connection;

	public final GameRenderer gameRenderer;
	public final LevelRenderer levelRenderer;
	public final LevelExtractor levelExtractor;
	public final ParticleEngine particleEngine;
	public final Gui gui;
	public final MouseHandler mouseHandler;
	/** A guest's own post chains, filled by {@code PostChainCacheMixin} (which says why). Empty for the primary, who uses vanilla's cache. */
	public final Map<Identifier, Optional<PostChain>> postChains = new HashMap<>();

	private @Nullable LocalPlayer player;
	private @Nullable ClientLevel level;
	private @Nullable MultiPlayerGameMode gameMode;
	private @Nullable Entity crosshairPickEntity;
	private @Nullable HitResult hitResult;
	private @Nullable Connection pendingConnection;
	private int rightClickDelay;
	private int missTime;
	private CameraType cameraType = CameraType.FIRST_PERSON;
	private boolean smoothCamera;
	final KeyState keys = new KeyState();
	private final CreativeInventoryState creative = new CreativeInventoryState();

	Viewport viewport = new Viewport(0, 0, 1, 1);
	VirtualWindow.@Nullable Frame frame;
	/** Screens are given out in this order, and by slot between equals. Starts at the slot; see {@link ScreenLayout#move}. */
	int screenOrder;

	public @Nullable Gamepad pad;
	/** The {@link Gamepad#deviceKey} of the last controller this player had, so they get it back if it reconnects. */
	@Nullable String lastDevice;
	/** Their controller disconnected, and they haven't got another one since. */
	boolean lostPad;
	/** Keep the guide closed for this visit even if the profile could not be saved. */
	boolean guideShown;
	/** The controller the game is waiting for, see {@link LostControllers}. */
	@Nullable Gamepad missingPad;
	public final PadController controller;
	/** When the name badge was last (re)shown: on joining and whenever this player picks up a controller. */
	public long badgeSince = System.currentTimeMillis();

	PlayerContext(
		final int slot,
		final GameRenderer gameRenderer,
		final LevelRenderer levelRenderer,
		final LevelExtractor levelExtractor,
		final ParticleEngine particleEngine,
		final Gui gui,
		final MouseHandler mouseHandler
	) {
		this.slot = slot;
		this.screenOrder = slot;
		this.primary = slot == 0;
		this.stage = this.primary ? GuestStage.PLAYING : GuestStage.CHOOSING;
		this.gameRenderer = gameRenderer;
		this.levelRenderer = levelRenderer;
		this.levelExtractor = levelExtractor;
		this.particleEngine = particleEngine;
		this.gui = gui;
		this.mouseHandler = mouseHandler;
		this.controller = new PadController(this);
	}

	/** Wraps vanilla's own instances. The live state is still on the singleton, so nothing is copied. */
	static PlayerContext primary(final Minecraft minecraft) {
		PlayerContext context = new PlayerContext(
			0,
			minecraft.gameRenderer,
			minecraft.levelRenderer,
			minecraft.levelExtractor,
			minecraft.particleEngine,
			minecraft.gui,
			minecraft.mouseHandler
		);
		context.profile = Profiles.get().account();
		context.cameraType = minecraft.options.getCameraType();
		// The host doesn't "join"; their badge only appears when they pick up a controller.
		context.badgeSince = Long.MIN_VALUE / 2;
		return context;
	}

	/** Builds a guest's private engines. Must run on the render thread, inside a virtual window of the guest's size. */
	static PlayerContext guest(final Minecraft minecraft, final int slot) {
		GameRenderer gameRenderer = new GameRenderer(
			minecraft, new FirstPersonHandsAndItemsRenderer(minecraft), minecraft.getModelManager(), minecraft.getItemModelResolver()
		);
		LevelRenderer levelRenderer = new LevelRenderer(
			minecraft.getEntityRenderDispatcher(),
			minecraft.getBlockEntityRenderDispatcher(),
			minecraft.getModelManager(),
			minecraft.getTextureManager(),
			minecraft.getAtlasManager(),
			minecraft.getShaderManager(),
			gameRenderer,
			minecraft.getWindow().getWidth(),
			minecraft.getWindow().getHeight()
		);
		LevelExtractor levelExtractor = new LevelExtractor(minecraft, gameRenderer.gameRenderState().levelRenderState, levelRenderer);
		ParticleEngine particleEngine = new ParticleEngine(null, ((ParticleEngineAccessor)minecraft.particleEngine).couchcraft$resources());
		Hud hud = new Hud(minecraft);
		((HudAccessor)hud).couchcraft$setWaypointStyles(((HudAccessor)minecraft.gui.hud).couchcraft$waypointStyles());
		Gui gui = new Gui(minecraft, hud, gameRenderer.gameRenderState().guiRenderState);
		PlayerContext context = new PlayerContext(
			slot, gameRenderer, levelRenderer, levelExtractor, particleEngine, gui, new MouseHandler(minecraft)
		);
		context.reloadResources(minecraft);
		Compat.create(context);
		return context;
	}

	/** Guests are not registered with the resource manager; mirror the reload work vanilla does for the primary. */
	void reloadResources(final Minecraft minecraft) {
		if (this.primary) {
			return;
		}

		CloudRendererInvoker clouds = (CloudRendererInvoker)this.levelRenderer.cloudRenderer();
		clouds.couchcraft$apply(clouds.couchcraft$prepare(minecraft.getResourceManager(), Profiler.get()), minecraft.getResourceManager(), Profiler.get());
		this.gameRenderer.onResourceManagerReload(minecraft.getResourceManager());
		this.levelExtractor.onResourceManagerReload(minecraft.getResourceManager());
		this.particleEngine.clearParticles();
	}

	void saveFrom(final Minecraft minecraft) {
		MinecraftAccessor access = (MinecraftAccessor)minecraft;
		this.player = minecraft.player;
		this.level = minecraft.level;
		this.gameMode = minecraft.gameMode;
		this.crosshairPickEntity = minecraft.crosshairPickEntity;
		this.hitResult = minecraft.hitResult;
		this.pendingConnection = access.couchcraft$pendingConnection();
		this.rightClickDelay = access.couchcraft$rightClickDelay();
		this.missTime = access.couchcraft$missTime();
		this.cameraType = minecraft.options.getCameraType();
		this.smoothCamera = minecraft.options.smoothCamera;
		this.keys.saveFromLive();
		this.creative.saveFromLive();
		Compat.save(this);
	}

	void loadInto(final Minecraft minecraft) {
		MinecraftAccessor access = (MinecraftAccessor)minecraft;
		minecraft.player = this.player;
		minecraft.level = this.level;
		minecraft.gameMode = this.gameMode;
		minecraft.crosshairPickEntity = this.crosshairPickEntity;
		minecraft.hitResult = this.hitResult;
		access.couchcraft$setPendingConnection(this.pendingConnection);
		access.couchcraft$setRightClickDelay(this.rightClickDelay);
		access.couchcraft$setMissTime(this.missTime);
		access.couchcraft$setGameRenderer(this.gameRenderer);
		access.couchcraft$setLevelRenderer(this.levelRenderer);
		access.couchcraft$setLevelExtractor(this.levelExtractor);
		access.couchcraft$setParticleEngine(this.particleEngine);
		access.couchcraft$setGui(this.gui);
		access.couchcraft$setMouseHandler(this.mouseHandler);
		minecraft.options.setCameraType(this.cameraType);
		minecraft.options.smoothCamera = this.smoothCamera;
		this.keys.loadIntoLive();
		this.creative.loadIntoLive();
		Compat.load(this);
	}

	/** Takes this guest, who must be live, out of the world they were in. */
	void leaveWorld(final Minecraft minecraft) {
		ClientPacketListener listener = minecraft.getConnection();
		if (listener != null) {
			// Mods free here what they keep for each connection.
			listener.close();
		}

		this.levelExtractor.setLevel(null);
		this.particleEngine.setLevel(null);
		this.gameRenderer.setLevel(null);
		this.gameRenderer.resetData();
		minecraft.player = null;
		minecraft.level = null;
		minecraft.gameMode = null;
		minecraft.hitResult = null;
		minecraft.crosshairPickEntity = null;
	}

	/** Frees GPU resources. Only for guests, after their state has been unloaded from the singleton. */
	void destroy() {
		if (this.primary) {
			return;
		}

		this.levelRenderer.close();
		this.gameRenderer.close();
		this.closePostChains();
		Compat.destroy(this);
	}

	/** Frees this guest's post chains; called when the shared cache they were loaded from is replaced, and on leaving. */
	public void closePostChains() {
		this.postChains.values().forEach(chain -> chain.ifPresent(PostChain::close));
		this.postChains.clear();
	}

	// ---------------------------------------------------------------- who they are, and how far they have got

	/** A guest has chosen {@code profile}: from here on their name, their save and their controls are those. */
	void take(final Profile profile) {
		this.advanceTo(GuestStage.WAITING);
		this.profile = profile;
		this.badgeSince = System.currentTimeMillis();
	}

	/** P1's place is for {@code profile} from now on. See {@link HostSeat}. */
	void playAs(final Profile profile) {
		this.profile = profile;
		this.guideShown = false;
	}

	void setConnection(final Connection connection) {
		this.connection = connection;
	}

	void advanceTo(final GuestStage next) {
		if (next.compareTo(this.stage) <= 0) {
			throw new IllegalStateException(this.name() + " can't go from " + this.stage + " to " + next);
		}

		this.stage = next;
	}

	GuestStage stage() {
		return this.stage;
	}

	/** A guest who hasn't chosen a profile yet. */
	public boolean isChoosing() {
		return this.stage == GuestStage.CHOOSING;
	}

	public boolean isInWorld() {
		return this.stage == GuestStage.PLAYING && this.player() != null;
	}

	public @Nullable Gamepad missingPad() {
		return this.missingPad;
	}

	public boolean isGone() {
		return this.stage == GuestStage.GONE;
	}

	/** For a guest who is still choosing, "Player N". */
	public String name() {
		return this.profile == null ? "Player" + (this.slot + 1) : this.profile.name();
	}

	/** Null for a guest who is still choosing. */
	public @Nullable Profile profile() {
		return this.profile;
	}

	public @Nullable Connection connection() {
		return this.connection;
	}

	// ---------------------------------------------------------------- the rest

	public Viewport viewport() {
		return this.viewport;
	}

	public VirtualWindow.@Nullable Frame frame() {
		return this.frame;
	}

	/** Nobody else has it now. See {@link PlayerColor#share}. */
	public PlayerColor color() {
		return this.color;
	}

	void setColor(final PlayerColor color) {
		this.color = color;
	}

	public ControlSettings controls() {
		return this.profile != null ? this.profile.controls() : CouchConfig.get().controls;
	}

	/** "P1", in the player's color. */
	public MutableComponent tag() {
		return Component.literal("P" + (this.slot + 1)).withColor(this.color.rgb());
	}

	/** The player entity, whether or not this context is currently live. */
	public @Nullable LocalPlayer player() {
		return Couch.current() == this ? Minecraft.getInstance().player : this.player;
	}
}
