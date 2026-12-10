package org.moxqeon.app.core.plugin;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.api.IOResult;
import org.moxqeon.app.App;
import org.moxqeon.app.api.plugin.Plugin;
import org.moxqeon.util.FileUtil;
import org.moxqeon.util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Timer;

/**
 * 插件基类，为具体插件实现提供通用的基础设施。
 * <p>
 * 该类封装了插件运行所需的常见能力，包括：
 * <ul>
 *   <li>启停状态管理与生命周期回调（{@link #enable()} / {@link #disable()} /
 *       {@link #onEnable()} / {@link #onDisable()}）；</li>
 *   <li>数据目录与 {@code config.json} 配置文件的读写；</li>
 *   <li>独立的 {@link Logger} 与定时器 {@link Timer}。</li>
 * </ul>
 * 插件主类需继承本类，并通过 {@link PluginInfo} 构造。
 */
public abstract class JavaPlugin implements Plugin {

    private boolean enabled = false;
    private final String name;
    private final String version;
    private final Logger logger;
    private final File dataFolder;
    protected final File configFile;
    private JsonObject config = new JsonObject();
    private Timer timer = new Timer();

    protected JavaPlugin(@NotNull PluginInfo pluginInfo) {
        this.name = pluginInfo.name;
        this.version = pluginInfo.version;
        this.logger = LoggerFactory.getLogger(name);
        this.dataFolder = FileUtil.subFile(FileUtil.subFile(FileUtil.USER_DIR, "plugins"), name);
        this.configFile = FileUtil.subFile(dataFolder, "config.json");
    }

    @Override
    public boolean getEnabled() {
        return enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    @Override
    @NotNull
    public String getName() {
        return name;
    }

    @Override
    @NotNull
    public String getVersion() {
        return version;
    }

    @Override
    @NotNull
    public Logger getLogger() {
        return logger;
    }

    @Override
    @NotNull
    public File getDataFolder() {
        return dataFolder;
    }

    @Override
    @NotNull
    public JsonObject getConfig() {
        if (config.isEmpty()) return loadConfig();
        return config;
    }

    @Override
    public void saveDefaultConfig() {
        if (!configFile.exists()) {
            App.LOGGER.debug("正在尝试保存默认配置文件");
            App.LOGGER.debug("未找到配置文件，正在保存配置文件");
            IOResult ioResult =
                    FileUtil.writeResource(configFile, getClass().getClassLoader(), "config.json", StandardCharsets.UTF_8);
            if (ioResult.getException() != null) {
                IOException e = ioResult.getException();
                App.LOGGER.error(e.getClass().getSimpleName(), e);
            }
        }
    }

    @Override
    @NotNull
    public JsonObject loadConfig() {
        logger.debug("正在加载配置文件");
        saveDefaultConfig();
        logger.debug("正在读取配置文件");
        try (FileReader reader = new FileReader(configFile, StandardCharsets.UTF_8)) {
            JsonObject jsonObject = JsonParser.parseReader(reader).getAsJsonObject();
            this.config = jsonObject;
            return jsonObject;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void saveConfig() {
        FileUtil.write(configFile, JsonUtil.toPrettyString(config), StandardCharsets.UTF_8);
    }

    @Override
    public void enable() {
        if (enabled) return;
        App.LOGGER.info("正在加载插件: " + name + "-" + version);
        enabled = true;
        if (!dataFolder.exists()) FileUtil.createDir(dataFolder);
        loadConfig();
        onEnable();
    }

    @Override
    public void disable() {
        if (!enabled) return;
        App.LOGGER.info("正在卸载插件: " + name + "-" + version);
        enabled = false;
        saveConfig();
        onDisable();
    }

    @Override
    @NotNull
    public Timer getTimer() {
        return timer;
    }

    @Override
    public void restartTimer() {
        timer.cancel();
        timer = new Timer();
    }
}