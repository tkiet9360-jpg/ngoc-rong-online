package com.dang.dragonboy.du_lieu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.google.gson.Gson;
import com.dang.dragonboy.network.DTO.UserResponse;
import com.dang.dragonboy.network.DTO.ItemCanLuu;
import java.util.List;
import java.util.ArrayList;

/**
 * Stores the first-run local owner profile in the app-private LibGDX
 * local-files directory. This deliberately does not read or write online
 * access tokens.
 */
public final class LocalOfflineStorage {
    private static final String PROFILE_PATH = "DragonBoy/offline_owner.json";
    private static final String GAME_SAVE_PATH = "DragonBoy/offline_game_save.json";
    private static final Gson GSON = new Gson();

    private LocalOfflineStorage() {
    }

    /**
     * Loads the existing owner profile or creates one on first launch.
     * Call only after LibGDX has initialized Gdx.files.
     */
    public static synchronized LocalOfflineProfile loadOrCreateOwner(String displayName) {
        FileHandle file = Gdx.files.local(PROFILE_PATH);

        if (file.exists()) {
            try {
                LocalOfflineProfile profile =
                    GSON.fromJson(file.readString("UTF-8"), LocalOfflineProfile.class);

                if (profile != null && profile.isOwnerAdmin()) {
                    if (profile.displayName == null || profile.displayName.trim().isEmpty()) {
                        profile.displayName = "ChuNhan";
                    }
                    profile.updatedAtMillis = System.currentTimeMillis();
                    writeProfile(file, profile);
                    return profile;
                }
            } catch (Exception e) {
                System.err.println("Không đọc được hồ sơ offline; không ghi đè file cũ: "
                    + e.getMessage());
                return null;
            }

            // Do not silently replace a malformed or non-owner profile.
            System.err.println("Hồ sơ offline không hợp lệ; giữ nguyên để tránh mất dữ liệu.");
            return null;
        }

        LocalOfflineProfile profile = LocalOfflineProfile.createOwner(displayName);
        writeProfile(file, profile);
        return profile;
    }

    /** Saves the local game progression without contacting any server. */
    public static synchronized boolean saveGame(UserResponse user) {
        if (user == null) return false;
        try {
            FileHandle file = Gdx.files.local(GAME_SAVE_PATH);
            file.parent().mkdirs();
            FileHandle temp = Gdx.files.local(GAME_SAVE_PATH + ".tmp");
            temp.writeString(GSON.toJson(user), false, "UTF-8");
            if (file.exists()) file.delete();
            temp.moveTo(file);
            return true;
        } catch (Exception e) {
            System.err.println("Không thể lưu tiến trình offline: " + e.getMessage());
            return false;
        }
    }

    private static final String DEFEATED_MONSTERS_PATH = "DragonBoy/offline_defeated_monsters.json";

    /** Saves defeated local monster IDs so re-entering a map cannot farm the same reward. */
    public static synchronized boolean saveDefeatedMonsterIds(List<String> ids) {
        try {
            FileHandle file = Gdx.files.local(DEFEATED_MONSTERS_PATH);
            file.parent().mkdirs();
            FileHandle temp = Gdx.files.local(DEFEATED_MONSTERS_PATH + ".tmp");
            temp.writeString(GSON.toJson(ids == null ? new ArrayList<String>() : ids), false, "UTF-8");
            if (file.exists()) file.delete();
            temp.moveTo(file);
            return true;
        } catch (Exception e) {
            System.err.println("Không thể lưu trạng thái quái offline: " + e.getMessage());
            return false;
        }
    }

    /** Loads defeated local monster IDs. */
    public static synchronized List<String> loadDefeatedMonsterIds() {
        FileHandle file = Gdx.files.local(DEFEATED_MONSTERS_PATH);
        if (!file.exists()) return new ArrayList<>();
        try {
            String[] ids = GSON.fromJson(file.readString("UTF-8"), String[].class);
            List<String> result = new ArrayList<>();
            if (ids != null) for (String id : ids) if (id != null && !id.trim().isEmpty()) result.add(id);
            return result;
        } catch (Exception e) {
            System.err.println("Không đọc được trạng thái quái offline: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /** Stores the character progression snapshot on the device. */
    public static synchronized boolean saveCharacterStats(LocalOfflineCharacterStats stats) {
        if (stats == null) return false;
        try {
            FileHandle file = Gdx.files.local("DragonBoy/offline_character.json");
            file.parent().mkdirs();
            FileHandle temp = Gdx.files.local("DragonBoy/offline_character.json.tmp");
            temp.writeString(GSON.toJson(stats), false, "UTF-8");
            if (file.exists()) file.delete();
            temp.moveTo(file);
            return true;
        } catch (Exception e) {
            System.err.println("Không thể lưu chỉ số nhân vật offline: " + e.getMessage());
            return false;
        }
    }

    /** Loads the last character progression snapshot. */
    public static synchronized LocalOfflineCharacterStats loadCharacterStats() {
        FileHandle file = Gdx.files.local("DragonBoy/offline_character.json");
        if (!file.exists()) return null;
        try {
            LocalOfflineCharacterStats stats =
                GSON.fromJson(file.readString("UTF-8"), LocalOfflineCharacterStats.class);
            return stats != null && stats.version == 1 ? stats : null;
        } catch (Exception e) {
            System.err.println("Không đọc được chỉ số nhân vật offline: " + e.getMessage());
            return null;
        }
    }

    /** Persists inventory/equipment/chest records as local JSON. */
    public static synchronized boolean saveItems(List<ItemCanLuu> items) {
        try {
            FileHandle file = Gdx.files.local("DragonBoy/offline_items.json");
            file.parent().mkdirs();
            FileHandle temp = Gdx.files.local("DragonBoy/offline_items.json.tmp");
            temp.writeString(GSON.toJson(items == null ? new ArrayList<ItemCanLuu>() : items), false, "UTF-8");
            if (file.exists()) file.delete();
            temp.moveTo(file);
            return true;
        } catch (Exception e) {
            System.err.println("Không thể lưu hành trang offline: " + e.getMessage());
            return false;
        }
    }

    /** Loads local inventory records; an empty list is returned on first launch. */
    public static synchronized List<ItemCanLuu> loadItems() {
        FileHandle file = Gdx.files.local("DragonBoy/offline_items.json");
        if (!file.exists()) return new ArrayList<>();
        try {
            ItemCanLuu[] items = GSON.fromJson(file.readString("UTF-8"), ItemCanLuu[].class);
            List<ItemCanLuu> result = new ArrayList<>();
            if (items != null) {
                for (ItemCanLuu item : items) if (item != null) result.add(item);
            }
            return result;
        } catch (Exception e) {
            System.err.println("Không đọc được hành trang offline: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /** Returns the last local game snapshot, or null on first launch/corrupt data. */
    public static synchronized UserResponse loadGame() {
        FileHandle file = Gdx.files.local(GAME_SAVE_PATH);
        if (!file.exists()) return null;
        try {
            return GSON.fromJson(file.readString("UTF-8"), UserResponse.class);
        } catch (Exception e) {
            System.err.println("Không đọc được bản lưu offline: " + e.getMessage());
            return null;
        }
    }

    public static synchronized boolean saveOwnerProfile(LocalOfflineProfile profile) {
        if (profile == null || !profile.isOwnerAdmin()) {
            return false;
        }

        profile.updatedAtMillis = System.currentTimeMillis();
        writeProfile(Gdx.files.local(PROFILE_PATH), profile);
        return true;
    }

    private static void writeProfile(FileHandle file, LocalOfflineProfile profile) {
        try {
            file.parent().mkdirs();
            FileHandle temp = Gdx.files.local(PROFILE_PATH + ".tmp");
            temp.writeString(GSON.toJson(profile), false, "UTF-8");
            if (file.exists()) {
                file.delete();
            }
            temp.moveTo(file);
        } catch (Exception e) {
            throw new RuntimeException("Không thể lưu hồ sơ offline", e);
        }
    }
}
