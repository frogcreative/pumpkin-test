package servermenu;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import wit.imports.pumpkin.plugin.Player;

public final class Menu {
    public static final class Entry {
        final String label;
        final String iconUrl;
        final Consumer<Player.Player_> onSelect;

        Entry(String label, String iconUrl, Consumer<Player.Player_> onSelect) {
            this.label = label;
            this.iconUrl = iconUrl;
            this.onSelect = onSelect;
        }
    }

    final String title;
    final String content;
    final List<Entry> entries = new ArrayList<>();

    public Menu(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public Menu add(String label, String iconUrl, Consumer<Player.Player_> onSelect) {
        entries.add(new Entry(label, iconUrl, onSelect));
        return this;
    }
}
