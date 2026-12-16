package org.moxqeon.app.core.plugin;

import com.google.common.collect.Sets;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moxqeon.app.App;
import org.moxqeon.app.api.event.Event;
import org.moxqeon.app.api.event.EventHandler;
import org.moxqeon.app.api.event.Listener;
import org.moxqeon.app.api.plugin.Plugin;
import org.moxqeon.app.api.plugin.PluginManager;
import org.moxqeon.util.FileUtil;
import org.moxqeon.util.JsonUtil;

import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 插件管理器的默认实现，负责插件生命周期的统一管理。
 * <p>
 * 主要职责：
 * <ul>
 *   <li>预加载（{@link #preloadPlugins()}）与正式加载（{@link #loadPlugins()}）插件；</li>
 *   <li>维护插件加载索引并按依赖关系排序；</li>
 *   <li>管理插件实例、类加载器与名称之间的映射；</li>
 *   <li>注册事件监听器并通过 {@link #callEvent(Event)} 分发事件。</li>
 * </ul>
 */
public class PluginManagerImpl implements PluginManager {

    private final File pluginDir = FileUtil.subFile(FileUtil.USER_DIR, "plugins");
    private final Map<String, PluginLoader> loaderMap = new ConcurrentHashMap<>();
    private final Map<Class<? extends Plugin>, Plugin> classPluginMap = new ConcurrentHashMap<>();
    private final MainPluginClassLoader mainPluginClassLoader = new MainPluginClassLoader();
    private final List<String> pluginLoadIndex = new ArrayList<>();
    private final Map<Class<? extends Event>, Map<Plugin, Set<RegisteredHandler>>> handlerMap =
            new ConcurrentHashMap<>();

    @NotNull
    public File getPluginDir() {
        return pluginDir;
    }

    @NotNull
    public MainPluginClassLoader getMainPluginClassLoader() {
        return mainPluginClassLoader;
    }

    @NotNull
    public List<String> getPluginLoadIndex() {
        return pluginLoadIndex;
    }

    @Override
    public void preloadPlugins() {
        App.LOGGER.info("正在预加载插件...");
        //预加载插件
        for (File pluginFile : FileUtil.existingFiles(pluginDir)) {
            if (pluginFile.getName().endsWith(".jar")) {
                PluginLoader loader = new PluginLoader(pluginFile, this);
                loaderMap.put(loader.getPluginClassLoader().getPluginInfo().name, loader);
            }
        }
        //重新排列插件加载顺序
        for (String pluginName : new ArrayList<>(pluginLoadIndex)) {
            PluginInfo pluginInfo = loaderMap.get(pluginName).getPluginClassLoader().getPluginInfo();
            if (pluginInfo.dependencies.isEmpty()) {
                pluginLoadIndex.remove(pluginName);
                pluginLoadIndex.add(0, pluginName);
            } else {
                List<String> checkList = pluginInfo.dependencies;
                if (pluginLoadIndex.size() > 1) {
                    pluginLoadIndex.remove(pluginName);
                    for (int i = 0; i < pluginLoadIndex.size(); i++) {
                        checkList.remove(pluginLoadIndex.get(i));
                        if (checkList.isEmpty()) {
                            pluginLoadIndex.add(i + 1, pluginName);
                            break;
                        }
                    }
                }
            }
        }
        App.LOGGER.info("预加载插件完成");
    }

    @Override
    public void loadPlugins() {
        App.LOGGER.info("正在加载插件...");
        for (String pluginName : pluginLoadIndex) {
            PluginLoader pluginLoader = loaderMap.get(pluginName);
            pluginLoader.init().enable();
            classPluginMap.put(pluginLoader.pluginMainClass, pluginLoader.getPlugin());
        }
        App.LOGGER.info("插件加载完成");
    }

    @Override
    @NotNull
    public Set<Plugin> plugins() {
        Set<Plugin> plugins = new HashSet<>();
        for (PluginLoader loader : loaderMap.values()) {
            plugins.add(loader.getPlugin());
        }
        return plugins;
    }

    @Override
    @Nullable
    public Plugin getPlugin(@NotNull String name) {
        PluginLoader loader = loaderMap.get(name);
        return loader != null ? loader.getPlugin() : null;
    }

    @Override
    @Nullable
    public Plugin getPlugin(@NotNull Class<? extends Plugin> pluginClass) {
        return classPluginMap.get(pluginClass);
    }

    @Override
    public void registerEventListener(@NotNull Plugin plugin, @NotNull Listener listener) {
        for (Method method : listener.getClass().getDeclaredMethods()) {
            EventHandler handlerAnnotation = method.getAnnotation(EventHandler.class);
            if (handlerAnnotation != null) {
                RegisteredHandler handler = new RegisteredHandler(listener, method);
                Class<? extends Event> eventClass = handler.getEventClass();
                Map<Plugin, Set<RegisteredHandler>> pluginHandlerMap = handlerMap.computeIfAbsent(eventClass, k -> new ConcurrentHashMap<>());
                if (!pluginHandlerMap.containsKey(plugin)) {
                    pluginHandlerMap.put(plugin, Sets.newConcurrentHashSet());
                }
                pluginHandlerMap.get(plugin).add(handler);
            }
        }
    }

    @Override
    public void callEvent(@NotNull Event event) {
        for (Class<? extends Event> clazz : handlerMap.keySet()) {
            if (clazz == event.getClass() || clazz.isAssignableFrom(event.getClass())) {
                Map<Plugin, Set<RegisteredHandler>> pluginHandlerMap = handlerMap.get(clazz);
                if (pluginHandlerMap != null) {
                    for (Set<RegisteredHandler> pluginHandlers : pluginHandlerMap.values()) {
                        for (RegisteredHandler handler : pluginHandlers) {
                            handler.handle(event);
                        }
                    }
                }
            }
        }
    }

    // ──────────────────── MainPluginClassLoader ────────────────────

    /**
     * 全局桥接 ClassLoader，父加载器为系统 ClassLoader。
     * <p>
     * 类加载顺序：
     *   ① super.loadClass  — 标准父委托（系统 ClassLoader → Java核心 + 主程序所有类）
     *   ② 跨插件查找        — 遍历所有已注册 PluginClassLoader 的 findClass
     */
    public static class MainPluginClassLoader extends URLClassLoader {

        private final Map<String, PluginClassLoader> pluginClassLoaders = new ConcurrentHashMap<>();

        public MainPluginClassLoader() {
            super(new URL[0], App.class.getClassLoader());
        }

        @Override
        @NotNull
        public Class<?> loadClass(@NotNull String name) throws ClassNotFoundException {
            // ① 标准父委托 —— 系统 ClassLoader 能处理的直接返回
            try {
                return super.loadClass(name);
            } catch (ClassNotFoundException e) {
                // 系统 ClassLoader 没有，进入跨插件查找
            }

            // ② 跨插件查找
            for (PluginClassLoader loader : pluginClassLoaders.values()) {
                try {
                    return loader.findClass(name);
                } catch (ClassNotFoundException e) {
                    // 当前插件也没有，尝试下一个
                }
            }

            throw new ClassNotFoundException(name);
        }

        public void add(@NotNull PluginClassLoader pluginClassLoader) {
            pluginClassLoaders.put(pluginClassLoader.getPluginInfo().name, pluginClassLoader);
        }

        public void remove(@NotNull PluginClassLoader pluginClassLoader) {
            pluginClassLoaders.remove(pluginClassLoader.getPluginInfo().name);
        }
    }

    // ──────────────────── 事件处理器 ────────────────────

    /**
     * 已注册的事件处理器，封装监听器实例及其对应的事件处理方法。
     */
    private static class RegisteredHandler {

        private final Listener listener;
        private final Method method;
        private final Class<? extends Event> eventClass;

        public RegisteredHandler(@NotNull Listener listener, @NotNull Method method) {
            this.listener = listener;
            this.method = method;
            this.eventClass = method.getParameterTypes()[0].asSubclass(Event.class);
            method.setAccessible(true);
        }

        @NotNull
        public Class<? extends Event> getEventClass() {
            return eventClass;
        }

        public void handle(@NotNull Event event) {
            try {
                method.invoke(listener, event);
            } catch (InvocationTargetException | IllegalAccessException e) {
                App.LOGGER.error(e.getClass().getSimpleName(), e);
            }
        }
    }
}