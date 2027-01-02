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

        // Restore progression while retaining the local owner's identity and role.
        UserResponse savedGame = LocalOfflineStorage.loadGame();
        if (savedGame != null) {
            localUser.vang = Math.max(0L, savedGame.vang);
            localUser.ngoc = Math.max(0L, savedGame.ngoc);
            localUser.sucManh = Math.max(0L, savedGame.sucManh);
            localUser.vangNapTuWeb = Math.max(0L, savedGame.vangNapTuWeb);
            localUser.ngocNapTuWeb = Math.max(0L, savedGame.ngocNapTuWeb);
            localUser.x = savedGame.x;
            localUser.y = savedGame.y;
            localUser.mapHienTai = savedGame.mapHienTai == null ? "traidat" : savedGame.mapHienTai;
            localUser.hanhTinh = savedGame.hanhTinh == null ? "traidat" : savedGame.hanhTinh;
            localUser.nhanVat = savedGame.nhanVat == null ? "Goku" : savedGame.nhanVat;
            localUser.daVaoTaiKhoanLanDau = savedGame.daVaoTaiKhoanLanDau;
        }

        State_Management.setOfflineMode(true);
        State_Management.setRole("OWNER_ADMIN");
        State_Management.setUserResponse(localUser);
        State_Management.setToken(null);
        return true;
    }
}
