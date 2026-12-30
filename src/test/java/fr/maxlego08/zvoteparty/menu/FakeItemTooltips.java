package fr.maxlego08.zvoteparty.menu;

import com.crescentkingdom.cksmpcore.DialogUI.Tooltips;
import com.google.gson.JsonArray;
import com.google.gson.JsonPrimitive;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.DataComponentValue;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import net.kyori.adventure.text.serializer.gson.GsonDataComponentValue;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The same hover {@link ItemTooltips} makes, without a server: for sizes, previews and reading the text back. */
public final class FakeItemTooltips implements Tooltips.Converter {

    @Override
    public HoverEvent<?> convert(List<Component> lines, String style) {
        Map<Key, DataComponentValue> parts = new LinkedHashMap<>();
        parts.put(Key.key("tooltip_style"), GsonDataComponentValue.gsonDataComponentValue(new JsonPrimitive("cksmpcore:" + style)));
        parts.put(Key.key("item_name"), GsonDataComponentValue.gsonDataComponentValue(GsonComponentSerializer.gson().serializeToTree(lines.getFirst())));
        if (lines.size() > 1) {
            JsonArray lore = new JsonArray();
            for (Component line : lines.subList(1, lines.size())) lore.add(GsonComponentSerializer.gson().serializeToTree(line));
            parts.put(Key.key("lore"), GsonDataComponentValue.gsonDataComponentValue(lore));
        }
        return HoverEvent.showItem(Key.key("paper"), 1, parts);
    }
}
