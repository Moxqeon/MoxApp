package org.moxqeon.app.core.plugin;

import com.google.gson.annotations.SerializedName;
import manifold.ext.props.rt.api.val;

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
    @val String mainClass = "";
    @val String name = "";
    @val String version = "";
    @SerializedName("dependsOn")
    @val List<String> dependencies = new ArrayList<>();

}