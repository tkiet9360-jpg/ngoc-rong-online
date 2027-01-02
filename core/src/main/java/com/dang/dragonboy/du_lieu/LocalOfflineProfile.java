package com.dang.dragonboy.du_lieu;

import java.util.UUID;

/**
 * Minimal local-only owner profile for the offline single-player port.
 *
 * This is an on-device profile record, not a remote account and not a
 * server-side security boundary. The game must still enforce owner actions
 * in its local gameplay/admin code before exposing any admin operation.
 */
public class LocalOfflineProfile {
    public int schemaVersion = 1;
    public String ownerId;
    public String displayName;
    public String role = "OWNER_ADMIN";
    public long createdAtMillis;
    public long updatedAtMillis;

    public LocalOfflineProfile() {
        // Required by Gson.
    }

    public static LocalOfflineProfile createOwner(String displayName) {
        LocalOfflineProfile profile = new LocalOfflineProfile();
        profile.ownerId = UUID.randomUUID().toString();
        profile.displayName = normalizeDisplayName(displayName);
        profile.role = "OWNER_ADMIN";
        profile.createdAtMillis = System.currentTimeMillis();
        profile.updatedAtMillis = profile.createdAtMillis;
        return profile;
    }

    public boolean isOwnerAdmin() {
        return "OWNER_ADMIN".equals(role)
            && ownerId != null
            && !ownerId.trim().isEmpty();
    }

    private static String normalizeDisplayName(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "ChuNhan";
        }
        String cleaned = value.trim();
        return cleaned.length() > 24 ? cleaned.substring(0, 24) : cleaned;
    }
}
