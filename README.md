# zenith-abm-bridge

A [ZenithProxy](https://github.com/rfresh2/ZenithProxy) plugin that bridges the proxy's live telemetry, control
surface, and config editing to the [Aquarius Bot Manager](https://github.com/aquariusnetwork9/Aquarius-Bot-Manager)
(ABM) dashboard — so ZenithProxy bots get the same **live map, POV viewer, module toggles, command runner, and
live config editing** that AquariusProxy bots get natively, without switching forks.

It stands up a small loopback HTTP feed inside the proxy. ABM relays that feed over its own authenticated tunnel and
renders it in the dashboard. **Disabled by default**; bound to loopback and unauthenticated by design — see
[Security](#security).

**Full documentation: [the wiki](https://github.com/aquariusnetwork9/zenith-abm-bridge/wiki).**

## Supported versions

Each release ships one jar per ZenithProxy Minecraft channel. Use the one that matches your bot:

| Your ZenithProxy channel | Jar |
|---|---|
| `java.1.21.4` | `ZenithABMBridge-<version>+1.21.4.jar` |
| `java.26.3.0` | `ZenithABMBridge-<version>+26.3.0.jar` |
| `java.26.4.1` | `ZenithABMBridge-<version>+26.4.1.jar` |

Built and tested against ZenithProxy 3.8.4. ZenithProxy skips a jar built for a different Minecraft version
(`incompatible MC version` in its log). The textured 3D view works on every version; on 26.x it needs ABM 4.2.1 or
newer (older ABM shows its basic 3D view for those bots).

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
| `/control/lookingat` | GET | The block in the bot's crosshair (fills coordinate fields in the dashboard) |
| `/viewer/blocks` | GET | Raw block states for the dashboard's textured 3D view (26.x jars answer only an ABM that asks with `?mc=<version>`) |
| `/viewer/signs` | GET | Text of the signs around the bot |
| `/viewer/mapimg` | GET | A map the bot has seen (map art) as a PNG |
| `/control/command` | POST | Run a command (requires `control` on) |
| `/control/config` | POST | Set a config field, or add/replace/remove an entry in a list, set or map (requires `control` on) |

Read endpoints (telemetry + the live map/POV + config viewing) are available whenever the bridge is on. The two
**write** endpoints (run command, set config) additionally require `control` to be enabled.

## Install

1. Download the jar for your Minecraft version from [Releases](https://github.com/aquariusnetwork9/zenith-abm-bridge/releases)
   (see [Supported versions](#supported-versions)). In ABM you can skip the download: open the bot, go to the
   **Console** tab, click **🧩 Add Plugin** and paste the jar's release link.
2. Otherwise, drop it in your ZenithProxy `plugins/` directory and remove any older `ZenithABMBridge` jar.
3. Start (or restart) ZenithProxy. You should see `ABM Bridge loaded` in the console.
4. Turn it on (in ABM, type it in the bot's **Console** tab):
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
- **Secrets are never exposed.** `/control/config` blanks every text field whose name ends in `password`, `token` or
  `secret` (account, proxy, Discord, database and Redis credentials) plus the proxy username, and refuses to write them.

## Build from source

Requires JDK 25 (the proxy's annotation processor runs during compilation; output targets Java 21).

```bash
# Provide the ZenithProxy "fat" jar to compile against (the same jar the launcher runs):
mkdir -p libs
gh release download 3.8.4+java.1.21.4 --repo rfresh2/ZenithProxy --pattern 'ZenithProxy.jar' --dir libs

./gradlew build                      # 1.21.4 (the default in gradle.properties)
./gradlew build -Pmc=26.4.1 -Pzenith_jar=/path/to/ZenithProxy-26.4.1.jar
# artifact: build/libs/ZenithABMBridge-<version>+<mc>.jar
```

Code that differs between Minecraft versions lives in `src/compat/1.21.4` and `src/compat/26`. The CI workflow
(`.github/workflows/build.yml`) builds every supported version against the newest matching `+java.<mc>` ZenithProxy
release. Releases are cut by the `Publish Plugin` workflow (`workflow_dispatch`), which builds all of them and attaches
one jar per version, tagged with `plugin_version` from `gradle.properties`.

## How it relates to AquariusProxy

AquariusProxy ships this control/viewer surface built in, so don't install the plugin on AquariusProxy bots. This
plugin backports the same loopback HTTP contract to stock ZenithProxy so ABM can drive both identically; 1.1.0 matches
AquariusProxy 6.1. AquariusProxy-only extras (elytra flight overlay, AutoCrafter and KitMaker status) are not part of it. The module list ABM shows is driven by whatever modules your
ZenithProxy build actually has — there's no assumption of AquariusProxy-only modules.
