package dev.couchcraft.gui;

/**
 * A screen that is a map. With a controller the stick moves it under a cursor that stays in the middle, instead of taking the cursor from one of the
 * buttons at the sides to the next. The D-pad still goes to those.
 */
public interface MovingMap {
	/** Looks further that way, in GUI pixels. */
	void couchcraft$look(double right, double down);

	/** Whether a menu of its own is open on it. Its rows can't be stepped through, so the cursor goes free. */
	boolean couchcraft$hasMenuOpen();
}
