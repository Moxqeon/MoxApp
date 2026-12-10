package org.moxqeon.app.core.plugin;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moxqeon.util.JsonUtil;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;

/**
 * 每个插件 JAR 对应一个 PluginClassLoader 实例。
 * <p>
 * 类加载顺序（父委托优先）：
 * ① findLoadedClass  — 检查自身缓存
 * ② parent.loadClass — 父委托（MainPluginClassLoader → 系统 ClassLoader），
 * 父能加载的类直接复用，杜绝重复加载导致 LinkageError
 * ③ super.findClass  — 父没有的才从本插件 JAR 加载
 */
public class PluginClassLoader extends URLClassLoader {

    private final PluginInfo pluginInfo;

    public PluginClassLoader(@NotNull File jarFile, @NotNull PluginLoader root) throws MalformedURLException {
        super(new URL[]{jarFile.toURI().toURL()}, root.getPluginManager().getMainPluginClassLoader());
        try (InputStream input = getResourceAsStream("plugin.json")) {
            if (input != null) {
                pluginInfo = JsonUtil.GSON.fromJson(
                        new InputStreamReader(input, StandardCharsets.UTF_8), PluginInfo.class);
            } else {
                throw new RuntimeException("未找到 plugin.json");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @NotNull
    public PluginInfo getPluginInfo() {
        return pluginInfo;
    }

    @Override
    @NotNull
    public Class<?> loadClass(@NotNull String name) throws ClassNotFoundException {
        return loadClass(name, false);
    }

    @Override
    @NotNull
    public Class<?> loadClass(@NotNull String name, boolean resolve) throws ClassNotFoundException {
        synchronized (getClassLoadingLock(name)) {
            // ① 自身缓存
            Class<?> clazz = findLoadedClass(name);
            if (clazz != null) {
                if (resolve) resolveClass(clazz);
                return clazz;
            }

            // ② 父优先：父加载器能加载的类直接复用，从根源上杜绝重复加载
            try {
                clazz = getParent().loadClass(name);
                if (resolve) resolveClass(clazz);
                return clazz;
            } catch (ClassNotFoundException e) {
                // 父加载器没有，从插件 JAR 加载
            }

            // ③ 从本插件 JAR 中加载（仅父加载器中没有的类）
            clazz = super.findClass(name);
            if (resolve) resolveClass(clazz);
            return clazz;
        }
    }

    // ──────────────────── findClass ────────────────────

    @Override
    @NotNull
    public Class<?> findClass(@NotNull String name) throws ClassNotFoundException {
        // 🔥 仅做缓存检查 + 本 JAR 加载，绝不委托给 parent
        // 委托逻辑已经在 loadClass 里做了，findClass 再委托会死循环

        // 先检查自身缓存（防御性）
        Class<?> existing = findLoadedClass(name);
        if (existing != null) return existing;

        // 仅搜索本插件 JAR，不委托（供 MainPluginClassLoader 跨插件查找时调用）
        return super.findClass(name);
    }

    // ──────────────────── 资源 ────────────────────

    @Override
    @Nullable
    public URL getResource(@NotNull String name) {
        return super.findResource(name);
    }
}