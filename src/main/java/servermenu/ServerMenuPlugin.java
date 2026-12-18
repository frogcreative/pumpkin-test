package servermenu;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.pumpkinmc.api.PumpkinPlugin;
import wit.exports.pumpkin.plugin.Metadata;
import wit.imports.pumpkin.plugin.Command;
import wit.imports.pumpkin.plugin.Common;
import wit.imports.pumpkin.plugin.Context;
import wit.imports.pumpkin.plugin.Logging;
import wit.imports.pumpkin.plugin.Permission;
import wit.imports.pumpkin.plugin.Player;
import wit.imports.pumpkin.plugin.Text;
import wit.worlds.Plugin;

public class ServerMenuPlugin extends PumpkinPlugin {
    private static final String MENU_PERMISSION = "server-menu:command.menu";
    private static final String DISCORD_URL = "https://discord.gg/your-invite";

    private final MenuForms forms = new MenuForms();

    @Override
    public Metadata.PluginMetadata metadata() {
        return new Metadata.PluginMetadata(
            "server-menu",
            "0.1.0",
            new ArrayList<>(List.of("Your name")),
            "Bedrock form menu for the server",
            new ArrayList<>(),
            new ArrayList<>()
        );
    }

    @Override
    public Plugin.Result<Plugin.Tuple0, String> onLoad(Context.Context_ context) {
        Plugin.Result<Plugin.Tuple0, String> permResult = context.registerPermission(
            new Permission.Permission_(
                MENU_PERMISSION,
                "Allows opening the server menu",
                Permission.PermissionDefault.allow(),
                new ArrayList<>()
            )
        );
        if (permResult.tag == Plugin.Result.ERR) {
            return err("Failed to register permission: " + permResult.getErr());
        }

        Command.Command_ command = execute(
            Command.Command_.constructor(new ArrayList<>(List.of("menu", "servermenu")), "Opens the server menu"),
            (sender, server, args) -> {
                Optional<Player.Player_> player = sender.asPlayer();
                if (player.isEmpty()) {
                    sender.sendMessage(Text.TextComponent.text("Only players can open the menu."));
                    return Plugin.Result.ok(0);
                }
                if (!forms.open(player.get(), mainMenu())) {
                    sender.sendMessage(
                        Text.TextComponent.text("The menu needs a Bedrock client.")
                            .colorNamed(Common.NamedColor.RED)
                    );
                }
                return Plugin.Result.ok(1);
            }
        );
        context.registerCommand(command, MENU_PERMISSION);

        Logging.log(Logging.Level.INFO, "Registered /menu");
        return ok();
    }

    // Entry point for the BedrockFormResponseEvent handler.
    public void onFormResponse(Player.Player_ player, int formId, String payload) {
        forms.handleResponse(player, formId, payload);
    }

    private Menu mainMenu() {
        return new Menu("Server Menu", "Pick an option.")
            .add("Rules", null, player -> tell(player, "1. Be respectful. 2. No cheating. 3. No griefing."))
            .add("Discord", null, player -> tell(player, "Join us: " + DISCORD_URL))
            .add("Help", null, player -> tell(player, "Use /menu any time to open this again."));
    }

    private static void tell(Player.Player_ player, String message) {
        player.sendSystemMessage(Text.TextComponent.text(message), false);
    }
}
