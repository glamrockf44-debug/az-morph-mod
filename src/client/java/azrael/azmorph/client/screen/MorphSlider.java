package azrael.azmorph.client.screen;

import java.util.function.Consumer;
import java.util.function.DoubleSupplier;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

/** A slider that edits one number between min and max. */
public class MorphSlider extends AbstractSliderButton {
	private final String label;
	private final double min;
	private final double max;
	private final boolean whole;
	private final Consumer<Double> setter;

	public MorphSlider(int x, int y, int w, String label, double min, double max, boolean whole, DoubleSupplier getter, Consumer<Double> setter) {
		super(x, y, w, 20, Component.empty(), (getter.getAsDouble() - min) / (max - min));
		this.label = label;
		this.min = min;
		this.max = max;
		this.whole = whole;
		this.setter = setter;
		updateMessage();
	}

	private double current() {
		double v = min + (max - min) * this.value;
		return whole ? Math.round(v) : Math.round(v * 100.0) / 100.0;
	}

	@Override
	protected void updateMessage() {
		double v = current();
		String txt = whole ? String.valueOf((int) v) : (Math.round(v * 100) + "%");
		setMessage(Component.literal(label + ": " + txt));
	}

	@Override
	protected void applyValue() {
		setter.accept(current());
	}
}
