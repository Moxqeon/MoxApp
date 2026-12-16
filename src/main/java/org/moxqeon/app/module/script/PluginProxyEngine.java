package org.moxqeon.app.module.script;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.app.api.plugin.Plugin;
import org.moxqeon.module.script.ProxyEngine;
import org.moxqeon.util.FileUtil;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 插件脚本代理引擎，为插件提供 Java 源码脚本的动态执行能力。
 * <p>
 * 构造时从插件的 {@code script.json} 中读取需要导入的脚本类映射，
 * 并通过 {@code importClass} 注册到脚本引擎，使插件能够在运行时动态执行脚本。
 */
public final class PluginProxyEngine extends ProxyEngine<String> {

    private final File scriptImports;

    public PluginProxyEngine(@NotNull Plugin plugin) {
        super(plugin.getClass());
        this.scriptImports = FileUtil.subFile(plugin.getDataFolder(), "script.json");
        if (!scriptImports.exists())
            FileUtil.writeResource(scriptImports, plugin.getClass().getClassLoader(), "script.json", StandardCharsets.UTF_8);
        try (BufferedReader reader = new BufferedReader(new FileReader(scriptImports, StandardCharsets.UTF_8))) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            for (String key : json.keySet()) {
                importClass(key, json.get(key).getAsString());
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }
}