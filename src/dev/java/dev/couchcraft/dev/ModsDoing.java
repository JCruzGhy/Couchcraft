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
		if (FabricLoader.getInstance().isModLoaded("exposure")) {
			this.include(new ModsPhotograph(this.pad));
		}

		if (FabricLoader.getInstance().isModLoaded("xercapaint")) {
			this.include(new ModsPainting(this.host, this.pad));
		}

		if (FabricLoader.getInstance().isModLoaded("magicdrive")) {
			this.include(new ModsSailing(this.pad));
		}
	}
}
