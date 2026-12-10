package org.moxqeon.app.api.event;

/**
 * 事件监听器标记接口。
 * <p>
 * 实现该接口的类可被注册为事件监听器，其内部通过 {@link EventHandler}
 * 注解标注的方法将作为事件处理器被 {@code PluginManager} 调用。
 */
public interface Listener {
}