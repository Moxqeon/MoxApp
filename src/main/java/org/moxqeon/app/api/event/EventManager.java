package org.moxqeon.app.api.event;

import org.jetbrains.annotations.NotNull;
import org.moxqeon.app.api.plugin.Plugin;

public interface EventManager {
    void registerEventListener(@NotNull Plugin plugin, @NotNull Listener listener);

    void callEvent(@NotNull Event event);
}
