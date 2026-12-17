package org.moxqeon.app.module.protocol.event;

import manifold.ext.props.rt.api.val;
import org.java_websocket.WebSocket;
import org.jetbrains.annotations.NotNull;

public final class WebSocketCloseEvent extends WebSocketEvent {
    @val int code;
    @val String reason;
    @val boolean remote;

    public WebSocketCloseEvent(@NotNull WebSocket connection, int code, String reason, boolean remote) {
        super(connection);
        this.code = code;
        this.reason = reason;
        this.remote = remote;
    }
    }
