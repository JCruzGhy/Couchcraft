package dev.couchcraft.gui;

import dev.couchcraft.config.ControlSettings;
import it.unimi.dsi.fastutil.floats.Float2ObjectFunction;
import it.unimi.dsi.fastutil.floats.FloatConsumer;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** A slider over a setting's range that writes straight into a config field. */
final class CouchSlider extends AbstractSliderButton {
	private final Component name;
	private final ControlSettings.Range range;
	private final FloatConsumer setter;
	private final Float2ObjectFunction<String> format;

	CouchSlider(
		final Component name, final ControlSettings.Range range, final float initial, final FloatConsumer setter, final Float2ObjectFunction<String> format
	) {
		super(0, 0, 150, 20, Component.empty(), (initial - range.min()) / (range.max() - range.min()));
		this.name = name;
		this.range = range;
		this.setter = setter;
		this.format = format;
		this.updateMessage();
	}

	private float current() {
		return this.range.min() + (float)this.value * (this.range.max() - this.range.min());
	}

	@Override
	protected void updateMessage() {
		this.setMessage(CommonComponents.optionNameValue(this.name, Component.literal(this.format.get(this.current()))));
	}

	@Override
	protected void applyValue() {
		this.setter.accept(this.current());
	}
}
