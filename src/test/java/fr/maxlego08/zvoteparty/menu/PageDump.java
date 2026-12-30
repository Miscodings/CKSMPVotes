package fr.maxlego08.zvoteparty.menu;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saves a page as the JSON the client would get, for tools/dialog-ui/preview.py. */
public final class PageDump {

    private static final Path DIR = Path.of("build", "dialog-ui");

    private PageDump() {}

    public static void write(String name, Component title, Component body) {
        JsonObject page = new JsonObject();
        page.addProperty("width", 400);
        page.add("title", json(title));
        page.add("body", json(body));
        try {
            Files.createDirectories(DIR);
            Files.writeString(DIR.resolve(name + ".json"), page.toString());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static JsonElement json(Component component) {
        return GsonComponentSerializer.gson().serializeToTree(component);
    }
}
