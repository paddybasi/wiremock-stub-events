# wiremock-stub-events

A [WireMock](https://wiremock.org) extension that pushes stub mapping change
events over a WebSocket — instead of polling `/__admin/mappings`, listening
clients get told the instant a stub is created, edited, removed, or reset.

## Why

WireMock's admin API has no built-in way to notify external tools when stubs
change. This extension implements WireMock's `StubLifecycleListener` extension
point and broadcasts each change as JSON over a small embedded WebSocket
server, using the same JSON shape the admin API itself returns.

## Install

Download the jar from [Releases](https://github.com/paddybasi/wiremock-stub-events/releases)
and drop it in WireMock's extensions directory — no `--extensions` flag
needed, WireMock auto-discovers it via `META-INF/services`.

Using the official Docker image:

```dockerfile
FROM wiremock/wiremock:3.13.1
ADD https://github.com/paddybasi/wiremock-stub-events/releases/download/v1.0.0/wiremock-stub-events.jar /var/wiremock/extensions/
```

Or standalone:

```bash
java -cp "wiremock-standalone.jar:wiremock-stub-events.jar" wiremock.Run --port 8080
```

## Usage

Connect a WebSocket client to `ws://<host>:8085` (port configurable via
`-Dstub.events.port=<port>`). Each message looks like:

```json
{
  "event": "created",
  "mapping": { "id": "...", "request": { ... }, "response": { ... } }
}
```

`event` is one of `created`, `edited`, `removed`, `reset`. `mapping` is the
full stub mapping in the same JSON shape as `/__admin/mappings` (omitted for
`reset`, which affects all stubs at once).

## Build from source

```bash
mvn package
```

Produces a shaded jar at `target/wiremock-stub-events.jar` containing
everything needed except WireMock itself (supplied by the runtime classpath).

## License

Apache License 2.0
