package dev.couchcraft.crafting;

import java.util.List;
import net.minecraft.client.gui.screens.recipebook.SearchRecipeBookCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.ExtendedRecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeBookCategories;

/** The ones of vanilla's recipe book. */
public enum CraftCategory {
	ALL("couchcraft.craft.all", Items.CRAFTING_TABLE, SearchRecipeBookCategory.CRAFTING),
	EQUIPMENT("couchcraft.craft.equipment", Items.IRON_PICKAXE, RecipeBookCategories.CRAFTING_EQUIPMENT),
	BUILDING("couchcraft.craft.building", Items.BRICKS, RecipeBookCategories.CRAFTING_BUILDING_BLOCKS),
	MISC("couchcraft.craft.misc", Items.LAVA_BUCKET, RecipeBookCategories.CRAFTING_MISC),
	REDSTONE("couchcraft.craft.redstone", Items.REDSTONE, RecipeBookCategories.CRAFTING_REDSTONE);

	private final String translationKey;
	private final Item icon;
	private final ExtendedRecipeBookCategory recipes;

	CraftCategory(final String translationKey, final Item icon, final ExtendedRecipeBookCategory recipes) {
		this.translationKey = translationKey;
		this.icon = icon;
		this.recipes = recipes;
	}

	public Component label() {
		return Component.translatable(this.translationKey);
	}

	public ItemStack icon() {
		return new ItemStack(this.icon);
	}

	ExtendedRecipeBookCategory recipes() {
		return this.recipes;
	}

	/** Round and round. */
	public CraftCategory next(final int step) {
		List<CraftCategory> all = List.of(values());
		return all.get(Math.floorMod(this.ordinal() + step, all.size()));
	}
}
