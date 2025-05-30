package org.labpro.ctf.gui;

import java.io.File;
import java.lang.reflect.Constructor;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.List;
import org.labpro.ctf.pluginapi.DashboardPlugin;

public class PluginLoader {
    // still using dir, i think will be using exact file path on user load later
    public List<DashboardPlugin> loadPlugins(File pluginsDir, HostServicesImpl host)
            throws Exception {
        List<DashboardPlugin> plugins = new ArrayList<>();
        if (!pluginsDir.exists()) return plugins;

        for (File jar : pluginsDir.listFiles(f -> f.getName().endsWith(".jar"))) {
            URLClassLoader loader =
                    new URLClassLoader(
                            new URL[] {jar.toURI().toURL()}, this.getClass().getClassLoader());

            // read META-INF/plugins.list
            var listRes = loader.getResource("META-INF/plugins.list");
            if (listRes == null) continue;

            try (var in = listRes.openStream();
                    var rd = new java.io.BufferedReader(new java.io.InputStreamReader(in))) {
                String clsName;
                while ((clsName = rd.readLine()) != null) {
                    Class<?> cls = Class.forName(clsName.trim(), true, loader);
                    if (!DashboardPlugin.class.isAssignableFrom(cls)) continue;
                    Constructor<?> ctor = cls.getDeclaredConstructor();
                    ctor.setAccessible(true);
                    DashboardPlugin plugin = (DashboardPlugin) ctor.newInstance();
                    plugin.initialize(host);
                    plugins.add(plugin);
                }
            }
        }
        return plugins;
    }
}
