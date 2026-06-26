package com.aquariusnetwork.abmbridge.command;

import com.aquariusnetwork.abmbridge.BridgePlugin;
import com.aquariusnetwork.abmbridge.http.BridgeApiModule;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.zenith.command.api.Command;
import com.zenith.command.api.CommandCategory;
import com.zenith.command.api.CommandContext;
import com.zenith.command.api.CommandUsage;
import com.zenith.discord.Embed;

import static com.mojang.brigadier.arguments.IntegerArgumentType.getInteger;
import static com.mojang.brigadier.arguments.IntegerArgumentType.integer;
import static com.zenith.Globals.MODULE;
import static com.zenith.command.brigadier.ToggleArgumentType.getToggle;
import static com.zenith.command.brigadier.ToggleArgumentType.toggle;

/**
 * {@code abmBridge} — control the Aquarius Bot Manager bridge feed at runtime.
 * <ul>
 *   <li>{@code abmBridge on|off} — start/stop the loopback HTTP feed.</li>
 *   <li>{@code abmBridge control on|off} — allow the dashboard to run commands / write config (write access).</li>
 *   <li>{@code abmBridge port <1024-65535>} — change the listen port (re-binds immediately).</li>
 * </ul>
 */
public class AbmBridgeCommand extends Command {
    @Override
    public CommandUsage commandUsage() {
        return CommandUsage.builder()
            .name("abmBridge")
            .category(CommandCategory.MODULE)
            .description("""
                Aquarius Bot Manager bridge: a loopback HTTP feed for live telemetry + control.
                Loopback-only and unauthenticated by design — the manager relays it over its own tunnel.
                """)
            .usageLines(
                "on/off",
                "control on/off",
                "port <1024-65535>"
            )
            .build();
    }

    @Override
    public LiteralArgumentBuilder<CommandContext> register() {
        return command("abmBridge")
            .then(argument("toggle", toggle()).executes(c -> {
                BridgePlugin.CONFIG.enabled = getToggle(c, "toggle");
                MODULE.get(BridgeApiModule.class).syncEnabledFromConfig();
                c.getSource().getEmbed()
                    .title("ABM Bridge " + toggleStrCaps(BridgePlugin.CONFIG.enabled));
            }))
            .then(literal("control").then(argument("toggle", toggle()).executes(c -> {
                BridgePlugin.CONFIG.control = getToggle(c, "toggle");
                c.getSource().getEmbed()
                    .title("ABM Bridge control " + toggleStrCaps(BridgePlugin.CONFIG.control));
            })))
            .then(literal("port").then(argument("port", integer(1024, 65535)).executes(c -> {
                BridgePlugin.CONFIG.port = getInteger(c, "port");
                MODULE.get(BridgeApiModule.class).rebind();
                c.getSource().getEmbed()
                    .title("ABM Bridge port set to " + BridgePlugin.CONFIG.port);
            })));
    }

    @Override
    public void defaultEmbed(final Embed embed) {
        embed
            .primaryColor()
            .addField("Enabled", toggleStr(BridgePlugin.CONFIG.enabled))
            .addField("Control (write access)", toggleStr(BridgePlugin.CONFIG.control))
            .addField("Bind", BridgePlugin.CONFIG.bindHost + ":" + BridgePlugin.CONFIG.port);
    }
}
