package org.moxqeon.app.core.event;

import com.google.common.collect.Sets;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.app.App;
import org.moxqeon.app.api.event.Event;
import org.moxqeon.app.api.event.EventHandler;
import org.moxqeon.app.api.event.EventManager;
import org.moxqeon.app.api.event.Listener;
import org.moxqeon.app.api.plugin.Plugin;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class EventManagerImpl implements EventManager {
    private final Map<Class<? extends Event>, Map<Plugin, Set<RegisteredHandler>>> handlerMap =
            new ConcurrentHashMap<>();
    @Override
    public void registerEventListener(@NotNull Plugin plugin, @NotNull Listener listener) {
        for (Method method : listener.getClass().getDeclaredMethods()) {
            EventHandler handlerAnnotation = method.getAnnotation(EventHandler.class);
            if (handlerAnnotation != null) {
                RegisteredHandler handler = new RegisteredHandler(listener, method);
                Class<? extends Event> eventClass = handler.getEventClass();
                Map<Plugin, Set<RegisteredHandler>> pluginHandlerMap = handlerMap.computeIfAbsent(eventClass, k -> new ConcurrentHashMap<>());
                if (!pluginHandlerMap.containsKey(plugin)) {
                    pluginHandlerMap.put(plugin, Sets.newConcurrentHashSet());
                }
                pluginHandlerMap.get(plugin).add(handler);
            }
        }
    }

    @Override
    public void callEvent(@NotNull Event event) {
        for (Class<? extends Event> clazz : handlerMap.keySet()) {
            if (clazz == event.getClass() || clazz.isAssignableFrom(event.getClass())) {
                Map<Plugin, Set<RegisteredHandler>> pluginHandlerMap = handlerMap.get(clazz);
                if (pluginHandlerMap != null) {
                    for (Set<RegisteredHandler> pluginHandlers : pluginHandlerMap.values()) {
                        for (RegisteredHandler handler : pluginHandlers) {
                            handler.handle(event);
                        }
                    }
                }
            }
        }
    }


    private static class RegisteredHandler {

        private final Listener listener;
        private final Method method;
        private final Class<? extends Event> eventClass;

        public RegisteredHandler(@NotNull Listener listener, @NotNull Method method) {
            this.listener = listener;
            this.method = method;
            this.eventClass = method.getParameterTypes()[0].asSubclass(Event.class);
            method.setAccessible(true);
        }

        @NotNull
        public Class<? extends Event> getEventClass() {
            return eventClass;
        }

        public void handle(@NotNull Event event) {
            try {
                method.invoke(listener, event);
            } catch (InvocationTargetException | IllegalAccessException e) {
                App.LOGGER.error(e.getClass().getSimpleName(), e);
            }
        }
    }
}
