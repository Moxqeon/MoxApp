package org.moxqeon.app.api.event;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 事件处理器注解，用于标记 {@link Listener} 中处理事件的方法。
 * <p>
 * 被该注解标注的方法必须接收一个 {@link Event} 子类作为唯一参数，
 * 插件管理器在注册监听器时通过反射扫描并调用这些方法。
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface EventHandler {
}