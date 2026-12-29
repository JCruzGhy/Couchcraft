package dev.couchcraft.crafting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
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
	private final List<Craft> crafts;

	private record Result(Item item, DataComponentPatch components) {
		private static Result of(final ItemStack result) {
			return new Result(result.getItem(), result.getComponentsPatch());
		}
	}

	public CraftList(final LocalPlayer player, final AbstractCraftingMenu menu, final CraftCategory category) {
		this.player = player;
		this.menu = menu;
		this.category = category;
		this.crafts = new ArrayList<>(this.known());
		this.update();
		this.crafts.sort(ORDER);
	}

	/**
	 * The player has learnt recipes, which happens just by making things. The new ones go at the end, and the others stay in their place:
	 * nothing should move under the cursor.
	 */
	public void learn() {
		Set<Result> listed = this.crafts.stream().map(craft -> Result.of(craft.result())).collect(Collectors.toSet());
		List<Craft> learnt = new ArrayList<>(this.known());
		learnt.removeIf(craft -> listed.contains(Result.of(craft.result())));
		int first = this.crafts.size();
		this.crafts.addAll(learnt);
		this.update();
		this.crafts.subList(first, this.crafts.size()).sort(ORDER);
	}

	private List<Craft> known() {
		ContextMap context = SlotDisplayContext.fromLevel(this.player.level());
		Map<Result, List<RecipeDisplayEntry>> recipes = new LinkedHashMap<>();
		Map<Result, ItemStack> results = new LinkedHashMap<>();
		this.player.getRecipeBook().getCollection(this.category.recipes()).stream().flatMap(collection -> collection.getRecipes().stream()).forEach(entry -> {
			ItemStack result = entry.display().result().resolveForFirstStack(context);
			if (!result.isEmpty() && entry.craftingRequirements().isPresent() && this.fits(entry.display())) {
				Result key = Result.of(result);
				results.putIfAbsent(key, result);
				recipes.computeIfAbsent(key, any -> new ArrayList<>()).add(entry);
			}
		});
		return recipes.entrySet().stream().map(made -> new Craft(results.get(made.getKey()), made.getValue())).toList();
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
