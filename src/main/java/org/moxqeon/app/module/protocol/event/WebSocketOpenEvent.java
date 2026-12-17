package org.moxqeon.app.module.protocol.event;

import manifold.ext.props.rt.api.val;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.jetbrains.annotations.NotNull;

public final class WebSocketOpenEvent extends WebSocketEvent {
    @val ClientHandshake handshake;

    public WebSocketOpenEvent(@NotNull WebSocket connection, @NotNull ClientHandshake handshake) {
        super(connection);
        this.handshake = handshake;
    }
}
