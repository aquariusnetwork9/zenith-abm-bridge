package com.aquariusnetwork.abmbridge;

/**
 * Configuration for the Aquarius Bot Manager bridge.
 *
 * <p>Saved/loaded as JSON under {@code plugins/config/abm-bridge.json}. All fields are public + mutable.
 *
 * <p>The bridge exposes a small loopback HTTP feed that the Aquarius Bot Manager polls to render a live map / POV
 * viewer and (optionally) drive the bot. It is bound to loopback and carries no auth, so it must never be exposed
 * beyond the box directly — the manager relays it over its own authenticated tunnel. Ships DISABLED.
 */
public final class BridgeConfig {
    /** Master switch. Off = no listener at all. Toggle with {@code abmBridge on/off}. */
    public boolean enabled = false;

    /** Bind address. Keep on loopback — this endpoint is unauthenticated by design. */
    public String bindHost = "127.0.0.1";

    /** Listen port for the bridge HTTP feed. */
    public int port = 2998;

    /**
     * Allow the dashboard to CONTROL the bot through this feed (run commands + write config), not just observe it.
     * Opt-in: when off, {@code POST /control/command} and {@code POST /control/config} are refused while the
     * read-only feeds ({@code /control/state}, {@code /control/commands}, {@code /control/config} GET, and every
     * {@code /viewer/*} endpoint) stay available. Same trust model as the rest of the feed — loopback only.
     */
    public boolean control = false;
}
