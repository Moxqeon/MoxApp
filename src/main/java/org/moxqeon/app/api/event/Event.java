package org.moxqeon.app.api.event;

import manifold.ext.props.rt.api.val;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.app.App;

/**
 * 事件基类，所有自定义事件需继承此类。
 * <p>
 * 封装了事件名称与触发时间等通用元数据，并提供 {@link #callEvent()}
 * 快捷方法，将事件提交给全局插件管理器进行分发。
 */
public abstract class Event {

    @val String name = getClass().getSimpleName();
    @val long currentTime = System.currentTimeMillis();

    protected Event() {
    }

    public void callEvent() {
        App.pluginManager.callEvent(this);
    }
}