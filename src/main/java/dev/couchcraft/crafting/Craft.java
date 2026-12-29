package dev.couchcraft.crafting;

import java.util.List;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;

/**
 * Something that can be made, with every known recipe that makes it: sticks come from planks or from bamboo. The one that counts is
 * the first there is enough for.
 */
public final class Craft {
	private ItemStack result;
	private List<RecipeDisplayEntry> recipes;
	private RecipeDisplayEntry recipe;
	private boolean possible;

	/** What a recipe takes of one kind. */
	public record Need(Ingredient ingredient, int count) {
		public int countIn(final Inventory inventory) {
			return inventory.getNonEquipmentItems().stream().filter(this.ingredient).mapToInt(ItemStack::getCount).sum();
		}

		/** One that the player has, or else any that would do. */
		public ItemStack example(final Inventory inventory, final ContextMap context) {
			return inventory.getNonEquipmentItems()
				.stream()
				.filter(this.ingredient)
				.findFirst()
				.map(stack -> stack.copyWithCount(1))
				.orElseGet(() -> this.ingredient.display().resolveForFirstStack(context));
		}
	}

	Craft(final ItemStack result, final List<RecipeDisplayEntry> recipes) {
		this.setRecipes(result, recipes);
	}

	void setRecipes(final ItemStack result, final List<RecipeDisplayEntry> recipes) {
		this.result = result;
		this.recipes = List.copyOf(recipes);
		this.recipe = this.recipes.getFirst();
	}

	/** After what the player has changes. */
	void check(final StackedItemContents owned) {
		for (RecipeDisplayEntry candidate : this.recipes) {
			if (candidate.canCraft(owned)) {
				this.recipe = candidate;
				this.possible = true;
				return;
			}
		}

		this.possible = false;
	}

	public ItemStack result() {
		return this.result;
	}

	/** The recipe to make it with now. */
	public RecipeDisplayEntry recipe() {
		return this.recipe;
	}

	/** Whether there is enough for one. */
	public boolean isPossible() {
		return this.possible;
	}

	/** One for each different ingredient, in the order of the recipe. */
	public List<Need> needs() {
		List<Ingredient> all = this.recipe.craftingRequirements().orElse(List.of());
		return all.stream().distinct().map(kind -> new Need(kind, (int)all.stream().filter(kind::equals).count())).toList();
	}
}
