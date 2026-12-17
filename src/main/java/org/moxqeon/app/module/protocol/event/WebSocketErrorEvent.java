package org.moxqeon.app.module.protocol.event;

import manifold.ext.props.rt.api.val;
import org.java_websocket.WebSocket;
import org.jetbrains.annotations.NotNull;

public final class WebSocketErrorEvent extends WebSocketEvent {
    @val Exception error;

    public WebSocketErrorEvent(@NotNull WebSocket connection, Exception error) {
        super(connection);
        this.error = error;
    }
}
