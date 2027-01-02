package com.dang.dragonboy.network.DTO;

import java.util.*;

public class UserResponse {
    public Long id;
    public String username;
    public String gameName;

    // dữ liệu luu từ server
    public long vang;
    public long ngoc;
    public long sucManh;
    public long vangNapTuWeb;
    public long ngocNapTuWeb;

    public float x;
    public float y;
    public String mapHienTai;

    public boolean daVaoTaiKhoanLanDau;

    public String hanhTinh = "traidat";
    public String nhanVat = "Goku";

    public boolean coDeTu;

    public DeTuTheoUser deTu;

    public boolean biBan;
    public String role;

    public List<Integer> danhSachVatPhamWeb;

    /**
     * Creates the minimal local identity expected by the existing character
     * model. This is only a compatibility bridge for the offline port; it is
     * not an authenticated online account.
     */
    public static UserResponse createOfflineOwner(String localOwnerId, String displayName) {
        UserResponse user = new UserResponse();
        user.id = 0L;
        user.username = "offline-" + (localOwnerId == null ? "owner" : localOwnerId);
        user.gameName = (displayName == null || displayName.trim().isEmpty())
            ? "ChuNhan" : displayName.trim();
        user.vang = 0L;
        user.ngoc = 0L;
        user.sucManh = 0L;
        user.x = 0f;
        user.y = 0f;
        user.mapHienTai = "traidat";
        user.daVaoTaiKhoanLanDau = false;
        user.hanhTinh = "traidat";
        user.nhanVat = "Goku";
        user.coDeTu = false;
        user.biBan = false;
        user.role = "OWNER_ADMIN";
        user.danhSachVatPhamWeb = new ArrayList<>();
        return user;
    }
}
