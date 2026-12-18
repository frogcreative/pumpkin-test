package servermenu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import wit.imports.pumpkin.plugin.Forms;
import wit.imports.pumpkin.plugin.Player;
import wit.imports.pumpkin.plugin.Text;

public final class MenuForms {
    private final Map<String, Menu> pending = new HashMap<>();

    public boolean open(Player.Player_ player, Menu menu) {
        Optional<Player.BedrockPlayer> bedrock = bedrockOf(player);
        // Java clients can't render forms.
        if (bedrock.isEmpty()) {
            return false;
        }
        pending.put(player.getName(), menu);
        bedrock.get().sendForm(toForm(menu));
        return true;
    }

    public void handleResponse(Player.Player_ player, String payload) {
        Menu menu = pending.remove(player.getName());
        if (menu == null || payload == null) {
            return;
        }
        int index;
        try {
            index = Integer.parseInt(payload.trim());
        } catch (NumberFormatException e) {
            // A closed form arrives as null or a non-number.
            return;
        }
        if (index < 0 || index >= menu.entries.size()) {
            return;
        }
        menu.entries.get(index).onSelect.accept(player);
    }

    private static Optional<Player.BedrockPlayer> bedrockOf(Player.Player_ player) {
        return player.asBedrock();
    }

    private static Forms.Form toForm(Menu menu) {
        List<Forms.SimpleFormButton> buttons = new ArrayList<>();
        for (Menu.Entry entry : menu.entries) {
            Optional<Forms.FormImage> image = entry.iconUrl == null
                ? Optional.empty()
                : Optional.of(new Forms.FormImage(Forms.ImageType.URL, entry.iconUrl));
            buttons.add(new Forms.SimpleFormButton(Text.TextComponent.text(entry.label), image));
        }
        return Forms.Form.simple(new Forms.SimpleForm(
            Text.TextComponent.text(menu.title),
            Text.TextComponent.text(menu.content),
            buttons
        ));
    }
}
