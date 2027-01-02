package dev.couchcraft.profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import org.junit.jupiter.api.Test;

class SkinsTest {
	private static final ClientAsset.Texture CAPE = texture("cape");
	private static final ClientAsset.Texture ELYTRA = texture("elytra");
	private static final PlayerSkin OWN = new PlayerSkin(texture("own"), CAPE, ELYTRA, PlayerModelType.WIDE, true);

	private static ClientAsset.Texture texture(final String name) {
		return new ClientAsset.ResourceTexture(Identifier.withDefaultNamespace("test/" + name));
	}

	@Test
	void anotherSkinKeepsTheCapeOfTheAccount() {
		PlayerSkin shown = Skins.over(OWN, "slim/alex");

		assertEquals("textures/entity/player/slim/alex.png", shown.body().texturePath().getPath());
		assertEquals(PlayerModelType.SLIM, shown.model());
		assertSame(CAPE, shown.cape());
		assertSame(ELYTRA, shown.elytra());
	}

	@Test
	void withoutChoosingOrWithOneThatIsGoneTheyHaveTheirOwn() {
		assertSame(OWN, Skins.over(OWN, null));
		assertSame(OWN, Skins.over(OWN, "slim/nobody"));
	}
}
