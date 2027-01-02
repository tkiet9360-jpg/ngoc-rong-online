package com.dang.dragonboy.du_lieu;

import com.dang.dragonboy.network.DTO.UserResponse;

/**
 * Bridges the app-private offline owner record to the legacy character model,
 * which currently expects a UserResponse in State_Management.
 */
public final class LocalOfflineBootstrap {
    private LocalOfflineBootstrap() {
    }

    /**
     * Creates or loads the local owner and installs a local-only UserResponse.
     * Returns false if the stored owner profile is invalid or cannot be read.
     */
    public static boolean initialize(String displayName) {
        LocalOfflineProfile profile =
            LocalOfflineStorage.loadOrCreateOwner(displayName);

        if (profile == null || !profile.isOwnerAdmin()) {
            return false;
        }

        UserResponse localUser =
            UserResponse.createOfflineOwner(profile.ownerId, profile.displayName);

        State_Management.setOfflineMode(true);
        State_Management.setUserResponse(localUser);
        State_Management.setToken(null);
        return true;
    }
}
