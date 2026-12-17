package fr.pierremontage.bdm.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.pierremontage.bdm.BlindDeafMuteMod;
import fr.pierremontage.bdm.Role;
import net.minecraft.client.MinecraftClient;
import net.minecraft.resource.Resource;
import net.minecraft.util.Identifier;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Charge assets/blind_deaf_mute/accessories/accessories.json (généré par tools/gen_accessories.py). */
public final class AccessoryLibrary {
    private static final Identifier FILE = Identifier.of(BlindDeafMuteMod.MOD_ID, "accessories/accessories.json");

    private static final Map<Role, List<AccessoryBox>> BY_ROLE = new EnumMap<>(Role.class);
    private static boolean loaded = false;

    private AccessoryLibrary() {}

    /** Accessoires (communs + propres au rôle). Liste vide pour NONE. */
    public static List<AccessoryBox> forRole(Role role) {
        if (role == Role.NONE) return List.of();
        if (!loaded) load();
        return BY_ROLE.getOrDefault(role, List.of());
    }

    /** À appeler si les ressources sont rechargées (F3+T). */
    public static void invalidate() {
        loaded = false;
        BY_ROLE.clear();
    }

    private static void load() {
        loaded = true; // même en cas d'échec : on ne retente pas à chaque image
        BY_ROLE.clear();
        try {
            Optional<Resource> res = MinecraftClient.getInstance().getResourceManager().getResource(FILE);
            if (res.isEmpty()) {
                System.err.println("[bdm] accessories.json introuvable : accessoires 3D désactivés");
                return;
            }
            JsonObject root;
            try (BufferedReader reader = res.get().getReader()) {
                root = JsonParser.parseReader(reader).getAsJsonObject();
            }
            List<AccessoryBox> common = parseList(root.getAsJsonArray("common"));
            JsonObject roles = root.getAsJsonObject("roles");
            for (Role role : Role.values()) {
                if (role == Role.NONE) continue;
                String key = role.name().toLowerCase();
                List<AccessoryBox> all = new ArrayList<>(common);
                if (roles.has(key)) all.addAll(parseList(roles.getAsJsonArray(key)));
                BY_ROLE.put(role, List.copyOf(all));
            }
        } catch (Exception e) {
            System.err.println("[bdm] erreur de lecture accessories.json : " + e);
        }
    }

    private static List<AccessoryBox> parseList(JsonArray array) {
        List<AccessoryBox> out = new ArrayList<>();
        if (array == null) return out;
        for (JsonElement el : array) {
            JsonObject o = el.getAsJsonObject();
            float[] pos = floats(o.getAsJsonArray("pos"));
            float[] size = floats(o.getAsJsonArray("size"));
            float[] rot = o.has("rot") ? floats(o.getAsJsonArray("rot")) : new float[3];
            int rgb = Integer.parseInt(o.get("color").getAsString().substring(1), 16);
            AccessoryBox.Anim anim = AccessoryBox.Anim.NONE;
            if (o.has("anim")) {
                anim = switch (o.get("anim").getAsString()) {
                    case "bob" -> AccessoryBox.Anim.BOB;
                    case "wag" -> AccessoryBox.Anim.WAG;
                    default -> AccessoryBox.Anim.NONE;
                };
            }
            out.add(new AccessoryBox(
                "head".equals(o.get("frame").getAsString()),
                pos[0], pos[1], pos[2], size[0], size[1], size[2],
                rot[0], rot[1], rot[2], 0xFF000000 | rgb, anim));
        }
        return out;
    }

    private static float[] floats(JsonArray a) {
        float[] f = new float[3];
        for (int i = 0; i < 3; i++) f[i] = a.get(i).getAsFloat();
        return f;
    }
}
