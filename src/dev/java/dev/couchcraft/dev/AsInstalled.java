package dev.couchcraft.dev;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import net.fabricmc.loader.impl.launch.FabricLauncher;
import net.fabricmc.loader.impl.launch.FabricLauncherBase;

/**
 * Gradle opens the game as a development client, and there some mods do things that they don't do for whoever installs them: Sails and Airships
 * didn't open, no world could be made with Cristel Lib, and Particular writes over the picture. Fabric Loader has found every mod by now, so
 * from here on it says that this is a normal game.
 */
public final class AsInstalled implements PreLaunchEntrypoint {
	@Override
	public void onPreLaunch() {
		FabricLauncher launcher = FabricLauncherBase.getLauncher();
		Object normal = Proxy.newProxyInstance(FabricLauncher.class.getClassLoader(), new Class<?>[]{FabricLauncher.class}, (proxy, method, arguments) -> {
			if (method.getName().equals("isDevelopment")) {
				return false;
			}

			try {
				return method.invoke(launcher, arguments);
			} catch (InvocationTargetException e) {
				throw e.getCause();
			}
		});
		try {
			Field current = FabricLauncherBase.class.getDeclaredField("launcher");
			current.setAccessible(true);
			current.set(null, normal);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Fabric Loader no longer keeps its launcher there", e);
		}
	}
}
