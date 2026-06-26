package com.aquariusnetwork.abmbridge;

import com.aquariusnetwork.abmbridge.command.AbmBridgeCommand;
import com.aquariusnetwork.abmbridge.http.BridgeApiModule;
import com.zenith.plugin.api.Plugin;
import com.zenith.plugin.api.PluginAPI;
import com.zenith.plugin.api.ZenithProxyPlugin;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;

/**
 * Aquarius Bot Manager bridge for ZenithProxy.
 *
 * <p>Stands up a loopback HTTP feed ({@code /control/*} + {@code /viewer/*}) that the Aquarius Bot Manager dashboard
 * uses to view live telemetry (position, vitals, inventory, a live 2D map and POV) and — when {@code control} is
 * enabled — to run commands, toggle modules, and edit config on the bot. This brings ZenithProxy bots up to the same
 * live, write-capable dashboard experience AquariusProxy bots get natively, without switching forks.
 *
 * <p>Disabled by default. Enable per bot with {@code abmBridge on}; allow control with {@code abmBridge control on}.
 */
@Plugin(
    id = BuildConstants.PLUGIN_ID,
    version = BuildConstants.VERSION,
    description = "Bridges ZenithProxy telemetry, control, and live config to the Aquarius Bot Manager dashboard",
    url = "https://github.com/aquariusnetwork9/zenith-abm-bridge",
    authors = {"aquariusnetwork9"},
    mcVersions = {BuildConstants.MC_VERSION}
)
public class BridgePlugin implements ZenithProxyPlugin {
    // public static for simple access from the module, command, and HTTP handler
    public static BridgeConfig CONFIG;
    public static ComponentLogger LOG;

    @Override
    public void onLoad(final PluginAPI pluginAPI) {
        LOG = pluginAPI.getLogger();
        LOG.info("ABM Bridge loading...");
        // initialize config before the module/command read it
        CONFIG = pluginAPI.registerConfig(BuildConstants.PLUGIN_ID, BridgeConfig.class);
        pluginAPI.registerModule(new BridgeApiModule());
        pluginAPI.registerCommand(new AbmBridgeCommand());
        LOG.info("ABM Bridge loaded (enabled={}, port={}, control={})",
                 CONFIG.enabled, CONFIG.port, CONFIG.control);
    }
}
