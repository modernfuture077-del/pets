package pets;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Properties;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pets.properties");

    public static PetType pet = PetType.DOG;
    public static float size = 0.7f;
    private static final EnumMap<PetType, Integer> COLORS = new EnumMap<>(PetType.class);

    public static int color(PetType type) {
        return COLORS.getOrDefault(type, type.defaultColor);
    }

    public static void setColor(PetType type, int rgb) {
        COLORS.put(type, rgb & 0xFFFFFF);
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            p.load(in);
            pet = PetType.valueOf(p.getProperty("pet", "DOG"));
            size = Math.max(0.4f, Math.min(1.0f, Float.parseFloat(p.getProperty("size", "0.7"))));
            for (PetType t : PetType.values()) {
                String c = p.getProperty("color." + t.name());
                if (c != null) setColor(t, Integer.parseInt(c));
            }
        } catch (IOException | IllegalArgumentException e) {
            System.err.println("[Pets] Не удалось прочитать настройки: " + e);
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("pet", pet.name());
        p.setProperty("size", Float.toString(size));
        COLORS.forEach((t, c) -> p.setProperty("color." + t.name(), Integer.toString(c)));
        try (Writer out = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
            p.store(out, "Pets");
        } catch (IOException e) {
            System.err.println("[Pets] Не удалось сохранить настройки: " + e);
        }
    }
}
