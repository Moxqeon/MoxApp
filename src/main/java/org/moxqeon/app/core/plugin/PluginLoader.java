package org.moxqeon.app.core.plugin;

import com.google.common.base.Preconditions;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moxqeon.app.App;
import org.moxqeon.app.api.plugin.Plugin;

import java.io.File;
import java.lang.reflect.Constructor;
import java.net.MalformedURLException;

/**
 * 插件加载器，负责将单个插件 JAR 加载到运行时环境。
 * <p>
 * 主要职责：
 * <ul>
 *   <li>为插件 JAR 创建独立的 {@link PluginClassLoader}；</li>
 *   <li>解析 {@link PluginInfo} 并定位插件主类；</li>
 *   <li>在 {@link PluginManagerImpl} 的加载索引中登记插件名称；</li>
 *   <li>实例化 {@link JavaPlugin} 并完成初始化。</li>
 * </ul>
 * 每个插件 JAR 对应一个 {@code PluginLoader} 实例。
 */
public class PluginLoader {

    private final Class<? extends JavaPlugin> pluginMainClass;
    private final PluginClassLoader pluginClassLoader;
    private final PluginManagerImpl pluginManager;
    private JavaPlugin plugin;

    public PluginLoader(@NotNull File jarFile, @NotNull PluginManagerImpl pluginManager) {
        Preconditions.checkArgument(jarFile.exists() && jarFile.getName().endsWith(".jar"));
        this.pluginManager = pluginManager;
        try {
            pluginClassLoader = new PluginClassLoader(jarFile, this);
        }catch (MalformedURLException e) {
            throw new RuntimeException(e);
        }
        try {
            pluginMainClass = pluginClassLoader.loadClass(pluginClassLoader.getPluginInfo().mainClass)
                    .asSubclass(JavaPlugin.class);
            pluginManager.getPluginLoadIndex().add(pluginClassLoader.getPluginInfo().name);
        } catch (ClassNotFoundException e) {
            App.LOGGER.error("找不到插件主类: {}", pluginClassLoader.getPluginInfo().mainClass);
            throw new RuntimeException(e);
        }
    }

    @NotNull
    public Class<? extends JavaPlugin> getPluginMainClass() {
        return pluginMainClass;
    }

    @NotNull
    public PluginClassLoader getPluginClassLoader() {
        return pluginClassLoader;
    }

    @NotNull
    public PluginManagerImpl getPluginManager() {
        return pluginManager;
    }

    @Nullable
    public JavaPlugin getPlugin() {
        return plugin;
    }

    @NotNull
    public Plugin init() {
        pluginManager.getMainPluginClassLoader().add(pluginClassLoader);
        try {
            Constructor<? extends JavaPlugin> constructor = pluginMainClass.getConstructor(PluginInfo.class);
            constructor.setAccessible(true);
            JavaPlugin instance = constructor.newInstance(pluginClassLoader.getPluginInfo());
            this.plugin = instance;
            return instance;
        } catch (Exception e) {
            App.LOGGER.error(e.getClass().getSimpleName(), e);
            throw new RuntimeException(e);
        }
    }
}