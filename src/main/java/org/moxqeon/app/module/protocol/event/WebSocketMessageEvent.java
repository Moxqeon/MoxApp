package org.moxqeon.app.module.protocol.event;

import manifold.ext.props.rt.api.val;
import org.java_websocket.WebSocket;
import org.jetbrains.annotations.NotNull;

public final class WebSocketMessageEvent extends WebSocketEvent {
    @val String message;

    public WebSocketMessageEvent(@NotNull WebSocket connection, @NotNull String message) {
        super(connection);
        this.message = message;
    }
}
