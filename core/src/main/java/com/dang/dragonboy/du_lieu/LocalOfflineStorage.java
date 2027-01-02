package com.dang.dragonboy.du_lieu;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.google.gson.Gson;

/**
 * Stores the first-run local owner profile in the app-private LibGDX
 * local-files directory. This deliberately does not read or write online
 * access tokens.
 */
public final class LocalOfflineStorage {
    private static final String PROFILE_PATH = "DragonBoy/offline_owner.json";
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
