package com.aquariusnetwork.abmbridge.http;

import com.aquariusnetwork.abmbridge.BridgePlugin;
import com.zenith.module.api.Module;

/**
 * Lifecycle owner for the ABM bridge HTTP feed. Loopback-bound and unauthenticated by design (the manager relays it
 * over its own authenticated tunnel), so it runs only when explicitly enabled ({@code abmBridge on}).
 */
public class BridgeApiModule extends Module {
    private final BridgeHttpServer server = new BridgeHttpServer();

    @Override
    public boolean enabledSetting() {
        return BridgePlugin.CONFIG.enabled;
    }

    @Override
    public void onEnable() {
        server.start(BridgePlugin.CONFIG.bindHost, BridgePlugin.CONFIG.port);
    }

    @Override
    public void onDisable() {
        server.stop();
    }

    /** Re-bind to the current host/port after changing them at runtime; no-op while not running. */
    public void rebind() {
        if (!isEnabled()) return;
        server.stop();
        server.start(BridgePlugin.CONFIG.bindHost, BridgePlugin.CONFIG.port);
    }
}
