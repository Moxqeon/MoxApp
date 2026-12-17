package org.moxqeon.app;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import manifold.ext.props.rt.api.val;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.app.api.event.EventManager;
import org.moxqeon.app.api.plugin.PluginManager;
import org.moxqeon.app.core.event.EventManagerImpl;
import org.moxqeon.app.core.plugin.PluginManagerImpl;
import org.moxqeon.app.module.protocol.Server;
import org.moxqeon.util.FileUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 应用程序入口与全局上下文，负责初始化并持有全局资源。
 * <p>
 * 作为整个应用的启动类，集中管理全局日志器 {@link #LOGGER}、线程池 {@link #EXECUTOR}、
 * 插件管理器 {@link #PLUGIN_MANAGER} 以及全局配置文件 {@code config.json}，
 * 并通过 {@link #init()} 触发插件的预加载与加载流程。
 */
public final class App {

    public static final Logger LOGGER = LoggerFactory.getLogger(App.class);

    public static final ThreadPoolExecutor EXECUTOR = new ThreadPoolExecutor(8, 16, 86400, TimeUnit.SECONDS, new LinkedBlockingQueue<>());

    public static final PluginManager PLUGIN_MANAGER;
    public static final EventManager EVENT_MANAGER;
    public static final Server SERVER;

    static @val File configFile = FileUtil.subFile(FileUtil.USER_DIR, "config.json");

    private static JsonObject config = new JsonObject();

    private App() {
        throw new IllegalStateException("Utility class");
    }

    static {
        loadConfig();
        PLUGIN_MANAGER = new PluginManagerImpl();
        EVENT_MANAGER = new EventManagerImpl();
        SERVER = new Server(config.getAsJsonObject("WebSocket").get("serverPort").getAsInt());
    }

    public static void loadConfig() {
        if (!configFile.exists())
            FileUtil.writeResource(configFile, App.class.getClassLoader(), "config.json", StandardCharsets.UTF_8);
        config = JsonParser.parseString(FileUtil.content(configFile)).getAsJsonObject();
    }

    @NotNull public static JsonObject getConfig() {
        return config;
    }

    public static void init() {
        PLUGIN_MANAGER.preloadPlugins();
        PLUGIN_MANAGER.loadPlugins();
    }
}