package org.moxqeon.app.module.protocol;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;
import org.jetbrains.annotations.NotNull;
import org.moxqeon.app.App;
import org.moxqeon.app.module.protocol.event.WebSocketCloseEvent;
import org.moxqeon.app.module.protocol.event.WebSocketErrorEvent;
import org.moxqeon.app.module.protocol.event.WebSocketMessageEvent;
import org.moxqeon.app.module.protocol.event.WebSocketOpenEvent;

import java.net.InetSocketAddress;

public final class Server extends WebSocketServer {
    public Server(int port) {
        super(new InetSocketAddress(port));
    }

    @Override public void onOpen(@NotNull WebSocket conn, ClientHandshake handshake) {
        App.LOGGER.info("新连接: {}", conn);
        new WebSocketOpenEvent(conn, handshake).callEvent();
    }

    @Override public void onClose(@NotNull WebSocket conn, int code, String reason, boolean remote) {
        App.LOGGER.info("连接关闭: {} ({})", conn, code);
        new WebSocketCloseEvent(conn, code, reason, remote).callEvent();
    }

    @Override public void onMessage(@NotNull WebSocket conn, String message) {
        App.LOGGER.debug("接收到消息: {}", message);
        new WebSocketMessageEvent(conn, message).callEvent();
    }

    @Override public void onError(@NotNull WebSocket conn, Exception e) {
        App.LOGGER.error(e.getClass().getName(), e);
        new WebSocketErrorEvent(conn, e).callEvent();
    }

    @Override public void onStart() {
        App.LOGGER.info("WebSocket 服务端已启动，监听地址: {}:{}", getAddress(), getPort());
    }


}
