package dev.couchcraft.crafting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractCraftingMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapelessCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;

/**
 * Everything a player knows how to make in a category, with what they have enough for first. Only recipes they have unlocked: the
 * server doesn't place the others, and having one of the ingredients is enough to unlock almost any.
 */
public final class CraftList {
	private static final Comparator<Craft> ORDER = Comparator.comparing(Craft::isPossible)
		.reversed()
		.thenComparingInt(craft -> BuiltInRegistries.ITEM.getId(craft.result().getItem()));

	private final LocalPlayer player;
	private final AbstractCraftingMenu menu;
	private final CraftCategory category;
	private final List<Craft> crafts = new ArrayList<>();

	private record Recipes(ItemStack result, List<RecipeDisplayEntry> entries) {
	}

	private record Result(Item item, DataComponentPatch components) {
		private static Result of(final ItemStack result) {
			return new Result(result.getItem(), result.getComponentsPatch());
		}
	}

	public CraftList(final LocalPlayer player, final AbstractCraftingMenu menu, final CraftCategory category) {
		this.player = player;
		this.menu = menu;
		this.category = category;
		this.refresh();
	}

	/** Replace the recipes, keeping existing results in place under the cursor. Only new results are sorted. */
	public void refresh() {
		Map<Result, Recipes> known = this.known();
		this.crafts.removeIf(craft -> !known.containsKey(Result.of(craft.result())));
		for (Craft craft : this.crafts) {
			Recipes recipes = known.remove(Result.of(craft.result()));
			craft.setRecipes(recipes.result(), recipes.entries());
		}

		int firstNew = this.crafts.size();
		known.values().forEach(recipes -> this.crafts.add(new Craft(recipes.result(), recipes.entries())));
		this.update();
		this.crafts.subList(firstNew, this.crafts.size()).sort(ORDER);
	}

	private Map<Result, Recipes> known() {
		ContextMap context = SlotDisplayContext.fromLevel(this.player.level());
		Map<Result, Recipes> recipes = new LinkedHashMap<>();
		this.player.getRecipeBook().getCollection(this.category.recipes()).stream().flatMap(collection -> collection.getRecipes().stream()).forEach(entry -> {
			ItemStack result = entry.display().result().resolveForFirstStack(context);
			if (!result.isEmpty() && entry.craftingRequirements().isPresent() && this.fits(entry.display())) {
				recipes.computeIfAbsent(Result.of(result), key -> new Recipes(result, new ArrayList<>())).entries().add(entry);
			}
		});
		return recipes;
	}

	/** Without a table there is only room for two by two. */
	private boolean fits(final RecipeDisplay display) {
		return switch (display) {
			case ShapedCraftingRecipeDisplay shaped -> shaped.width() <= this.menu.getGridWidth() && shaped.height() <= this.menu.getGridHeight();
			case ShapelessCraftingRecipeDisplay shapeless -> shapeless.ingredients().size() <= this.menu.getGridWidth() * this.menu.getGridHeight();
			default -> false;
		};
	}

	/** After what the player has changes. */
	public void update() {
		StackedItemContents owned = new StackedItemContents();
		this.player.getInventory().fillStackedContents(owned);
		this.menu.fillCraftSlotsStackedContents(owned);
		this.crafts.forEach(craft -> craft.check(owned));
	}

	public List<Craft> crafts() {
		return this.crafts;
	}
}
