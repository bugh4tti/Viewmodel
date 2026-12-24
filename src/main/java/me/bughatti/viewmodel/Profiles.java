package me.bughatti.viewmodel;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Profiles {
    public static class Profile {
        public String name;
        /* posX, posY, posZ, rotX, rotY, rotZ, escala, tamaño ítem, velocidad golpe */
        public float[] v = {0, 0, 0, 0, 0, 0, 1, 1, 1};

        public Profile(String name) {
            this.name = name;
        }
    }

    public static class Data {
        public int active = 0;
        public boolean preset = false;
        public List<Profile> list = new ArrayList<>();
    }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("viewmodel.json");
    public static Data data = new Data();

    public static Profile active() {
        return data.list.get(data.active);
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) data = new Gson().fromJson(Files.readString(FILE), Data.class);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (data == null || data.list == null) data = new Data();
        if (data.list.isEmpty()) data.list.add(new Profile("Default"));
        for (Profile p : data.list) {
            if (p.v.length < 9) {
                float[] nuevo = {0, 0, 0, 0, 0, 0, 1, 1, 1};
                System.arraycopy(p.v, 0, nuevo, 0, p.v.length);
                p.v = nuevo;
            }
        }
        // Set que viene ya editado: mano baja y pequeña, golpe más rápido
        if (!data.preset && data.list.size() < 6) {
            Profile pvp = new Profile("PvP Bajo");
            pvp.v = new float[]{0.10f, -0.15f, -0.10f, 0, 0, 0, 0.85f, 0.80f, 1.30f};
            data.list.add(pvp);
            data.preset = true;
            save();
        }
        if (data.active < 0 || data.active >= data.list.size()) data.active = 0;
    }

    public static void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(data));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
