package io.github.paddybasi.wiremockstubevents;

import com.github.tomakehurst.wiremock.common.Json;
import com.github.tomakehurst.wiremock.extension.StubLifecycleListener;
import com.github.tomakehurst.wiremock.stubbing.StubMapping;
import java.net.InetSocketAddress;
import java.util.LinkedHashMap;
import java.util.Map;
import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;

// Pushes a message over WebSocket whenever a stub mapping changes, so any
// listening client can react instantly instead of polling WireMock's admin API.
public class StubEventsWebSocketExtension implements StubLifecycleListener {

  private final WebSocketServer server;

  public StubEventsWebSocketExtension() {
    int port = Integer.getInteger("stub.events.port", 8085);
    server =
        new WebSocketServer(new InetSocketAddress(port)) {
          @Override
          public void onOpen(WebSocket conn, ClientHandshake handshake) {}

          @Override
          public void onClose(WebSocket conn, int code, String reason, boolean remote) {}

          @Override
          public void onMessage(WebSocket conn, String message) {}

          @Override
          public void onError(WebSocket conn, Exception ex) {
            System.err.println("[stub-events] WebSocket error: " + ex.getMessage());
          }

          @Override
          public void onStart() {
            System.out.println("[stub-events] listening on port " + getPort());
          }
        };
    server.setReuseAddr(true);
  }

  @Override
  public String getName() {
    return "stub-events-websocket";
  }

  @Override
  public void start() {
    server.start();
  }

  @Override
  public void stop() {
    try {
      server.stop(1000);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }

  @Override
  public void afterStubCreated(StubMapping stub) {
    broadcast("created", stub);
  }

  @Override
  public void afterStubEdited(StubMapping oldStub, StubMapping newStub) {
    broadcast("edited", newStub);
  }

  @Override
  public void afterStubRemoved(StubMapping stub) {
    broadcast("removed", stub);
  }

  @Override
  public void afterStubsReset() {
    broadcast("reset", null);
  }

  private void broadcast(String event, StubMapping stub) {
    Map<String, Object> payload = new LinkedHashMap<>();
    payload.put("event", event);
    payload.put("mapping", stub);
    server.broadcast(Json.write(payload));
  }
}
