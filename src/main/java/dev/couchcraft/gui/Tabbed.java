package dev.couchcraft.gui;

/** A screen whose tabs also change with the shoulder buttons. */
public interface Tabbed {
	/** @param step 1 for the next tab, -1 for the one before */
	void changeTab(int step);
}
