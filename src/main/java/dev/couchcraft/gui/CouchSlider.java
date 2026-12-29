package dev.couchcraft.gui;

import dev.couchcraft.CouchConfig;
import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;
import java.util.function.DoubleSupplier;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** A slider over a setting's range that writes straight into a config field. */
final class CouchSlider extends AbstractSliderButton {
	private final Component name;
	private final CouchConfig.Range range;
	private final DoubleConsumer setter;
	private final DoubleFunction<String> format;

	CouchSlider(
		final Component name, final CouchConfig.Range range, final DoubleSupplier getter, final DoubleConsumer setter, final DoubleFunction<String> format
	) {
		super(0, 0, 150, 20, Component.empty(), (getter.getAsDouble() - range.min()) / (range.max() - range.min()));
		this.name = name;
		this.range = range;
		this.setter = setter;
		this.format = format;
		this.updateMessage();
	}

	private double current() {
		return this.range.min() + this.value * (this.range.max() - this.range.min());
	}

	@Override
	protected void updateMessage() {
		this.setMessage(CommonComponents.optionNameValue(this.name, Component.literal(this.format.apply(this.current()))));
	}

	@Override
	protected void applyValue() {
		this.setter.accept(this.current());
	}
}
