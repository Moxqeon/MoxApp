package org.moxqeon.app.module.protocol.event;

import manifold.ext.props.rt.api.val;
import org.java_websocket.WebSocket;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.app.api.event.Event;

public abstract class WebSocketEvent extends Event {
    @val WebSocket connection;

    protected WebSocketEvent(@NotNull WebSocket connection) {
        this.connection = connection;
    }
}
