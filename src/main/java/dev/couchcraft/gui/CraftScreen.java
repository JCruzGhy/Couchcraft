package dev.couchcraft.gui;

import dev.couchcraft.crafting.Craft;
import dev.couchcraft.crafting.CraftCategory;
import dev.couchcraft.crafting.CraftList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CraftingScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeUpdateListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.jspecify.annotations.Nullable;

/**
 * Making things as on a console: choosing them from a list, without moving the ingredients around. It works on the same menu as
 * vanilla's crafting table or inventory, so the server notices nothing new.
 */
public final class CraftScreen extends AbstractContainerScreen<AbstractCraftingMenu> implements CursorHint, RecipeUpdateListener, Tabbed {
	private static final int COLUMNS = 12;
	private static final int ROWS = 5;
	private static final int PADDING = 8;
	private static final int TAB = 24;
	private static final int DETAIL = 46;
	private static final int WIDTH = COLUMNS * CraftGrid.CELL + 8 + 2 * PADDING;
	private static final int HEIGHT = PADDING + TAB + 14 + ROWS * CraftGrid.CELL + DETAIL + PADDING;
	private static final int PANEL = 0xFFC6C6C6;
	private static final int PANEL_LIGHT = 0xFFFFFFFF;
	private static final int PANEL_SHADOW = 0xFF555555;
	private static final int OUTLINE = 0xFF000000;
	private static final int TEXT = 0xFF404040;
	private static final int ENOUGH = 0xFF1E6B1E;
	private static final int MISSING = 0xFFA01818;
	/** The first slot of both menus is the one for the result. */
	private static final int RESULT_SLOT = 0;

	private final LocalPlayer player;
	private final Inventory inventory;
	private final ContextMap context;
	private CraftCategory category = CraftCategory.ALL;
	private CraftList list;
	private @Nullable CraftGrid grid;
	private int inventoryChanges;

	public CraftScreen(final AbstractCraftingMenu menu, final LocalPlayer player) {
		super(menu, player.getInventory(), Component.translatable("couchcraft.craft.title"), WIDTH, HEIGHT);
		this.player = player;
		this.inventory = player.getInventory();
		this.context = SlotDisplayContext.fromLevel(player.level());
		this.list = new CraftList(player, menu, this.category);
	}

	// ---------------------------------------------------------------- widgets

	@Override
	protected void init() {
		super.init();
		int x = this.leftPos + PADDING;
		int y = this.topPos + PADDING;
		for (CraftCategory tab : CraftCategory.values()) {
			this.addRenderableWidget(new ItemButton(x, y, TAB, tab.icon(), tab.label(), () -> tab == this.category, () -> this.show(tab)));
			x += TAB + 2;
		}

		boolean atTable = this.menu instanceof CraftingMenu;
		Component byHand = Component.translatable("couchcraft.craft.by_hand");
		ItemStack icon = new ItemStack(atTable ? Items.CRAFTING_TABLE : Items.CHEST);
		// Next to the tabs: any further, and going right along them would end in the list.
		this.addRenderableWidget(new ItemButton(x + PADDING, y, TAB, icon, byHand, () -> false, this::openVanilla));
		this.grid = this.addRenderableWidget(new CraftGrid(this.leftPos + PADDING, y + TAB + 14, COLUMNS, ROWS, this::make));
		this.grid.showCrafts(this.list.crafts());
	}

	/** The slots of the menu aren't here: this is for not having to use them. */
	@Override
	protected void updateSlotWidgets() {
		this.setSlotWidgets(List.of());
	}

	private void show(final CraftCategory category) {
		this.category = category;
		this.list = new CraftList(this.player, this.menu, category);
		if (this.grid != null) {
			this.grid.showCrafts(this.list.crafts());
		}
	}

	@Override
	public void changeTab(final int step) {
		this.show(this.category.next(step));
	}

	/** The one with slots, for whoever wants it. It goes on with the same menu. */
	private void openVanilla() {
		Component title = Component.translatable("container.crafting");
		this.minecraft.gui.setScreen(
			this.menu instanceof CraftingMenu table ? new CraftingScreen(table, this.inventory, title) : new InventoryScreen(this.player)
		);
	}

	// ---------------------------------------------------------------- making things

	private void make(final Craft craft, final boolean asManyAsPossible) {
		if (craft.isPossible()) {
			// One after the other: by the time it takes the result, the server has put the ingredients in place.
			this.minecraft.gameMode.handlePlaceRecipe(this.menu.containerId, craft.recipe().id(), asManyAsPossible);
			this.minecraft.gameMode.handleContainerInput(this.menu.containerId, RESULT_SLOT, 0, ContainerInput.QUICK_MOVE, this.player);
		}
	}

	@Override
	protected void containerTick() {
		if (this.inventoryChanges != this.inventory.getTimesChanged()) {
			this.inventoryChanges = this.inventory.getTimesChanged();
			this.list.update();
		}
	}

	@Override
	public void recipesUpdated() {
		this.list.refresh();
		if (this.grid != null) {
			this.grid.refresh(this.list.crafts());
		}
	}

	@Override
	public void fillGhostRecipe(final RecipeDisplay display) {
	}

	/** What the cursor is on. */
	public Optional<Craft> pointed() {
		return this.grid == null
			? Optional.empty()
			: this.grid.children().stream().filter(AbstractWidget::isHovered).findFirst().map(CraftGrid.Cell::craft);
	}

	@Override
	public @Nullable AbstractWidget couchcraft$cursorTarget() {
		return this.grid == null || this.grid.children().isEmpty() ? null : this.grid.children().getFirst();
	}

	/** There is nothing to drop from here. */
	@Override
	protected boolean hasClickedOutside(final double mx, final double my) {
		return false;
	}

	// ---------------------------------------------------------------- drawing

	@Override
	public void extractBackground(final GuiGraphicsExtractor graphics) {
		super.extractBackground(graphics);
		int right = this.leftPos + WIDTH;
		int bottom = this.topPos + HEIGHT;
		graphics.fill(this.leftPos - 1, this.topPos - 1, right + 1, bottom + 1, OUTLINE);
		graphics.fill(this.leftPos, this.topPos, right, bottom, PANEL_SHADOW);
		graphics.fill(this.leftPos, this.topPos, right - 2, bottom - 2, PANEL_LIGHT);
		graphics.fill(this.leftPos + 2, this.topPos + 2, right - 2, bottom - 2, PANEL);
	}

	/** From the corner of the panel. */
	@Override
	protected void extractLabels(final GuiGraphicsExtractor graphics) {
		graphics.text(this.font, this.category.label(), PADDING, PADDING + TAB + 3, TEXT, false);
		if (this.list.crafts().isEmpty()) {
			graphics.text(this.font, Component.translatable("couchcraft.craft.nothing"), PADDING + 4, PADDING + TAB + 20, TEXT, false);
		}

		this.pointed().ifPresent(craft -> this.extractDetail(graphics, craft, HEIGHT - PADDING - DETAIL + 5));
	}

	/** What it is, how many the player has already, and what it takes. */
	private void extractDetail(final GuiGraphicsExtractor graphics, final Craft craft, final int y) {
		ItemStack result = craft.result();
		Component name = result.getCount() > 1 ? Component.empty().append(result.getHoverName()).append(" ×" + result.getCount()) : result.getHoverName();
		graphics.text(this.font, name, PADDING, y, TEXT, false);
		Component owned = Component.translatable("couchcraft.craft.owned", this.inventory.countItem(result.getItem()));
		graphics.text(this.font, owned, WIDTH - PADDING - this.font.width(owned), y, TEXT, false);
		int x = PADDING;
		for (Craft.Need need : craft.needs()) {
			int has = need.countIn(this.inventory);
			String count = has + "/" + need.count();
			graphics.item(need.example(this.inventory, this.context), x, y + 14);
			graphics.text(this.font, count, x + 18, y + 19, has >= need.count() ? ENOUGH : MISSING, false);
			x += 18 + this.font.width(count) + 8;
		}
	}

	public static void open(final Minecraft minecraft, final AbstractCraftingMenu menu) {
		minecraft.gui.setScreen(new CraftScreen(menu, minecraft.player));
	}
}
