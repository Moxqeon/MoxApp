package org.moxqeon.app.core.plugin;

import com.google.gson.annotations.SerializedName;
import manifold.ext.props.rt.api.val;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * 插件元信息，对应插件 JAR 内的 {@code plugin.json} 描述文件。
 * <p>
 * 该数据类由 {@code Gson} 在 {@link PluginClassLoader} 中反序列化生成，
 * 用于描述插件的主类、名称、版本以及依赖关系，是插件加载与依赖排序的核心依据。
 */
public class PluginInfo {
    @SerializedName("main")
    private String mainClass = "";
    private String name = "";
    private String version = "";
    @SerializedName("dependsOn")
    private List<String> dependencies = new ArrayList<>();
    @NotNull
    public String getMainClass() {
        return mainClass;
    }

    @NotNull
    public String getName() {
        return name;
    }

    @NotNull
    public String getVersion() {
        return version;
    }

    @NotNull
    public List<String> getDependencies() {
        return dependencies;
    }
}