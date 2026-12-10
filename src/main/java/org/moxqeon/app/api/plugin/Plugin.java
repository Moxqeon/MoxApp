package org.moxqeon.app.api.plugin;

import com.google.gson.JsonObject;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

import java.io.File;
import java.util.Timer;

/**
 * 插件接口，定义插件对外暴露的标准契约。
 * <p>
 * 规定了插件在生命周期、配置管理、日志、数据目录以及定时任务等方面应实现的能力，
 * 默认实现参见 {@code JavaPlugin}。
 */
public interface Plugin {

    boolean getEnabled();

    void setEnabled(boolean enabled);

    @NotNull
    String getName();

    @NotNull
    String getVersion();

    @NotNull
    Logger getLogger();

    @NotNull
    File getDataFolder();

    void saveDefaultConfig();

    @NotNull
    JsonObject loadConfig();

    void saveConfig();

    @NotNull
    JsonObject getConfig();

    void enable();

    void disable();

    void onEnable();

    void onDisable();

    @NotNull
    Timer getTimer();

    void restartTimer();
}