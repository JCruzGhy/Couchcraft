package dev.couchcraft.dev;

import static dev.couchcraft.dev.Checks.check;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.stream.StreamSupport;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/** The creatures of the mods in rows, between the two players. */
final class ModsCreatures extends Steps {
	private static final int IN_A_ROW = 5;
	private static final int APART = 4;

	@Override
	void write() {
		List<EntityType<?>> creatures = BuiltInRegistries.ENTITY_TYPE.stream()
			.filter(type -> ModsSuite.isFromAMod(EntityType.getKey(type)) && type.getCategory() != MobCategory.MISC)
			.toList();
		List<List<EntityType<?>>> rows = Lists.partition(creatures, IN_A_ROW);
		for (int row = 0; row < rows.size(); row++) {
			this.show(rows.get(row), "creatures-" + (row + 1));
		}

		this.at(100L, "the last ones go", Arena::clear);
	}

	private void show(final List<EntityType<?>> row, final String name) {
		this.at(100L, "P1 and P2 on both sides", () -> {
			Arena.clear();
			Arena.teleport(0, 0.5, 0.0, -5.5, 0.5, 1.0, 0.5);
			Arena.teleport(1, 0.5, 0.0, 6.5, 0.5, 1.0, 0.5);
		});
		this.at(300L, "they appear", () -> {
			for (int i = 0; i < row.size(); i++) {
				Arena.summonAny(EntityType.getKey(row.get(i)), (i - row.size() / 2) * APART, 0, 0);
			}
		});
		this.capture(1_000L, name);
		this.at(100L, "check both see them", () -> row.forEach(type -> check(
			"creature-" + EntityType.getKey(type).toShortString(), isSeenBy(0, type) && isSeenBy(1, type), "P1 " + isSeenBy(0, type) + ", P2 " + isSeenBy(1, type)
		)));
	}

	private static boolean isSeenBy(final int slot, final EntityType<?> type) {
		return Players.is(slot, minecraft ->
			StreamSupport.stream(minecraft.level.entitiesForRendering().spliterator(), false).anyMatch(entity -> entity.getType() == type));
	}
}
