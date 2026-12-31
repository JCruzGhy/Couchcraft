package dev.couchcraft.dev;

import net.fabricmc.loader.api.FabricLoader;

/** What is done with a controller, and not only opened, in the mods that have something like that and are there. */
final class ModsDoing extends Steps {
	private final VirtualPad host;
	private final VirtualPad pad;

	ModsDoing(final VirtualPad host, final VirtualPad pad) {
		this.host = host;
		this.pad = pad;
	}

	@Override
	void write() {
		if (FabricLoader.getInstance().isModLoaded("presencefootsteps") && FabricLoader.getInstance().isModLoaded("ambientsounds")) {
			this.include(new ModsListening(this.pad));
		}

		if (FabricLoader.getInstance().isModLoaded("carryon")) {
			this.include(new ModsCarrying(this.pad));
		}

		if (FabricLoader.getInstance().isModLoaded("exposure")) {
			this.include(new ModsPhotograph(this.host, this.pad));
		}

		if (FabricLoader.getInstance().isModLoaded("xercapaint")) {
			this.include(new ModsPainting(this.host, this.pad));
		}

		if (FabricLoader.getInstance().isModLoaded("handson_delight")) {
			this.include(new ModsCooking(this.host, this.pad));
		}

		if (FabricLoader.getInstance().isModLoaded("sereneseasons")) {
			this.include(new ModsSeasons());
		}

		if (FabricLoader.getInstance().isModLoaded("snowrealmagic")) {
			this.include(new ModsSnow());
		}

		if (FabricLoader.getInstance().isModLoaded("magicdrive")) {
			this.include(new ModsSailing(this.pad));
		}

		if (FabricLoader.getInstance().isModLoaded("pingwheel")) {
			this.include(new ModsPointing(this.host, this.pad));
		}

		if (FabricLoader.getInstance().isModLoaded("betteradvancements")) {
			this.include(new ModsGoals(this.host, this.pad));
		}

		if (FabricLoader.getInstance().isModLoaded("reviveteammates")) {
			this.include(new ModsReviving(this.host, this.pad));
		}

		if (FabricLoader.getInstance().isModLoaded("horseman")) {
			this.include(new ModsRiding(this.pad));
		}

		if (FabricLoader.getInstance().isModLoaded("followersteleporttoo")) {
			this.include(new ModsPets());
		}

		this.include(new ModsCamping(this.pad));
		this.include(new ModsPlaces(this.pad));
	}
}
