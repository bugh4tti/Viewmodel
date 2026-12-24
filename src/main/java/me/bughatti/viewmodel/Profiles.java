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
        /* posX, posY, posZ, rotX, rotY, rotZ, escala */
        public float[] v = {0, 0, 0, 0, 0, 0, 1};

        public Profile(String name) {
            this.name = name;
        }
    }

    public static class Data {
        public int active = 0;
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
