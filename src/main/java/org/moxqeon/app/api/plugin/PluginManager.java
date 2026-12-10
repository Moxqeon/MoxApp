package org.moxqeon.app.api.plugin;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moxqeon.app.api.event.Event;
import org.moxqeon.app.api.event.Listener;

import java.util.Set;

/**
 * 插件管理器接口，定义插件管理与事件调度的公共 API。
 * <p>
 * 是上层与插件侧调用的统一入口，包含插件预加载/加载、插件查询、
 * 事件监听器注册以及事件派发等能力，默认实现参见 {@code PluginManagerImpl}。
 */
public interface PluginManager {

    void preloadPlugins();

    void loadPlugins();

    @NotNull
    Set<Plugin> plugins();

    @Nullable
    Plugin getPlugin(@NotNull String name);

    @Nullable
    Plugin getPlugin(@NotNull Class<? extends Plugin> pluginClass);

    void registerEventListener(@NotNull Plugin plugin, @NotNull Listener listener);

    void callEvent(@NotNull Event event);
}