package dev.couchcraft.dev;

import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;
import net.minecraft.client.Minecraft;

/** What Radiante's own settings screen does, for {@link RadianteSuite}. By name: our copy isn't published anywhere the build could take it from. */
final class RadianteControl {
	private static final String CLIENT = "com.g2806.radiante.client.";
	private static final String PIPELINE = CLIENT + "pipeline.Pipeline";

	private RadianteControl() {
	}

	/** Its two ways of tracing the world, each as it is meant to be played. */
	enum Tracer {
		/** Every pixel of the window, without an upscaler. */
		FLUX(true, "rt_nrd"),
		/** Fewer pixels, made bigger and smoothed by DLSS, in the mode of {@code radiante/pipeline.yaml}. */
		FLUX_DLSS(true, "rt_nrd_dlss"),
		/** Fewer pixels, cleaned and made bigger by DLSS. Without its files in {@code radiante/dlss/} it is done by another, which looks worse. */
		PT(false, "rt_dlss");

		private final boolean flux;
		private final String preset;

		Tracer(final boolean flux, final String preset) {
			this.flux = flux;
			this.preset = preset;
		}
	}

	static void choose(final Tracer tracer) {
		neverSlowDown();
		call(PIPELINE, "switchTracer", tracer.flux, "render_pipeline.preset." + tracer.preset);
		call(CLIENT + "pipeline.PipelineBuild", "build");
	}

	/** It draws 15 frames a second while another window has the focus, and nobody should have to leave the computer alone. */
	private static void neverSlowDown() {
		try {
			Class.forName(CLIENT + "option.Options").getField("backgroundFrameRate").setInt(null, 0);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Radiante has changed", e);
		}
	}

	/** Ray tracing on or off, as its key does it. */
	static void toggle() {
		Minecraft minecraft = Minecraft.getInstance();
		try {
			Class.forName(CLIENT + "RadianteClient").getMethod("toggleRayTracing", Minecraft.class).invoke(null, minecraft);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Radiante has changed", e);
		}
	}

	/** Until its shaders are ready Minecraft draws the world, and a section that is missing changes what is measured. */
	static boolean isDrawing(final Tracer tracer) {
		return (boolean)call(PIPELINE, "usesFlux") == tracer.flux
			&& !(boolean)call(CLIENT + "gui.PipelineCompile", "running")
			&& (boolean)call(CLIENT + "render.RadianteRenderer", "isRayTracingEnabled")
			&& hasBuiltEverything();
	}

	/** The original has one terrain for everyone, ours one for each view. */
	private static boolean hasBuiltEverything() {
		String terrain = CLIENT + "render.ChunkManager";
		try {
			Class<?> type = Class.forName(terrain);
			boolean ours = Arrays.stream(type.getMethods()).anyMatch(method -> method.getName().equals("here"));
			return (boolean)type.getMethod("hasBuiltEverything").invoke(ours ? call(terrain, "here") : null);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Radiante has changed", e);
		}
	}

	private static Object call(final String type, final String name, final Object... arguments) {
		Class<?>[] types = Arrays.stream(arguments).map(argument -> argument instanceof Boolean ? boolean.class : argument.getClass()).toArray(Class<?>[]::new);
		try {
			return Class.forName(type).getMethod(name, types).invoke(null, arguments);
		} catch (InvocationTargetException e) {
			throw new IllegalStateException(type + "." + name + " failed", e.getCause());
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Radiante has changed", e);
		}
	}
}
