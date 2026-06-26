# zenith-abm-bridge

A [ZenithProxy](https://github.com/rfresh2/ZenithProxy) plugin that bridges the proxy's live telemetry, control
surface, and config editing to the [Aquarius Bot Manager](https://github.com/aquariusnetwork9/Aquarius-Bot-Manager)
(ABM) dashboard — so ZenithProxy bots get the same **live map, POV viewer, module toggles, command runner, and
live config editing** that AquariusProxy bots get natively, without switching forks.

It stands up a small loopback HTTP feed inside the proxy. ABM relays that feed over its own authenticated tunnel and
renders it in the dashboard. **Disabled by default**; bound to loopback and unauthenticated by design — see
[Security](#security).

## What it exposes

| Endpoint | Method | Purpose |
|---|---|---|
| `/viewer/state.json` | GET | Live player state: position, look, health, food, nearby entities |
| `/viewer/inventory` | GET | Vitals + armor + hands + main/hotbar grid + totem count |
| `/viewer/map.png` | GET | Vanilla map-color render of the surroundings (live 2D map) |
| `/viewer/chunks` | GET | Deflate-compressed voxel box for the offline POV renderer |
| `/viewer/stream` | GET | ~20 Hz SSE state feed (smooth live tracking) |
| `/control/state` | GET | Module on/off states + the control flag |
| `/control/commands` | GET | Command tree metadata (palette/forms) |
| `/control/config` | GET | Live proxy config, secrets redacted |
| `/control/command` | POST | Run a command (requires `control` on) |
| `/control/config` | POST | Set one config field by dot-path (requires `control` on) |

Read endpoints (telemetry + the live map/POV + config viewing) are available whenever the bridge is on. The two
**write** endpoints (run command, set config) additionally require `control` to be enabled.

## Install

1. Download `ZenithABMBridge-<version>.jar` from [Releases](https://github.com/aquariusnetwork9/zenith-abm-bridge/releases).
2. Drop it in your ZenithProxy `plugins/` directory.
3. Start (or restart) ZenithProxy. You should see `ABM Bridge loaded` in the console.
4. Turn it on:
   ```
   abmBridge on
   ```
5. (Optional) Allow the dashboard to control the bot, not just observe it:
   ```
   abmBridge control on
   ```

ABM auto-detects the bridge on its default port (`2998`). The live map / POV / control surface then light up for that
bot in the dashboard exactly as they do for AquariusProxy.

## Commands

| Command | Effect |
|---|---|
| `abmBridge on` / `off` | Start / stop the bridge HTTP feed |
| `abmBridge control on` / `off` | Allow / forbid command + config **writes** from the dashboard |
| `abmBridge port <1024-65535>` | Change the listen port (re-binds immediately) |

Run `abmBridge` with no arguments to see the current state.

Config is stored at `plugins/config/abm-bridge.json`:

```json
{
  "enabled": false,
  "bindHost": "127.0.0.1",
  "port": 2998,
  "control": false
}
```

## Security

- **Loopback only.** `bindHost` defaults to `127.0.0.1`. The feed carries **no authentication** — it is meant to be
  reached only from the same box, and relayed to you by ABM over *its* authenticated, access-controlled tunnel. Do not
  bind it to a public interface or expose the port directly.
- **Opt-in writes.** Command execution and config edits are refused unless you run `abmBridge control on`. With it off,
  the dashboard can observe but not change the bot.
- **Secrets are never exposed.** `/control/config` redacts auth passwords, proxy credentials, the Discord token, and
  the database password, and refuses to read or write any field whose path ends in `.password`, `.token`, or `.secret`.

## Build from source

Requires JDK 25 (the proxy's annotation processor runs during compilation; output targets Java 21).

```bash
# Provide the ZenithProxy "fat" jar to compile against (the same jar the launcher runs):
mkdir -p libs
gh release download --repo rfresh2/ZenithProxy --pattern 'ZenithProxy.jar' --dir libs   # pick a +java.<mc> release

./gradlew build
# artifact: build/libs/ZenithABMBridge-<version>.jar
```

The CI workflow (`.github/workflows/build.yml`) does this automatically against the latest `+java.<mc>` ZenithProxy
release. Releases are cut by the `Publish Plugin` workflow (`workflow_dispatch`), tagged with `plugin_version` from
`gradle.properties`.

## How it relates to AquariusProxy

AquariusProxy ships this control/viewer surface built in. This plugin backports the same loopback HTTP contract to
stock ZenithProxy so ABM can drive both identically. The module list ABM shows is driven by whatever modules your
ZenithProxy build actually has — there's no assumption of AquariusProxy-only modules.
