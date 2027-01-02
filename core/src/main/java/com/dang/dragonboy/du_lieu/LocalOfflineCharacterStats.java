package com.dang.dragonboy.du_lieu;

import com.dang.dragonboy.nhan_vat.NhanVat;

/** Versioned, plain-data snapshot of the local single-player character progression. */
public class LocalOfflineCharacterStats {
    public int version = 1;
    public long sucManh;
    public int theLuc;
    public int hpGoc, kiGoc;
    public float hpToiDa, kiToiDa, hpHienTai, kiHienTai;
    public int sucDanhGoc, giapGoc, chiMangGoc, chiMang;
    public float sucDanh;
    public int giap, satThuongChiMang, giamSatThuong;
    public long tiemNang, vang, ngoc;
    public int diemSoiDong, capCayDau, soDauThan;
    public String capBac;
    public int[] capSkill = new int[9];

    /** Uses the live player-data model, which owns progression during gameplay. */
    public static LocalOfflineCharacterStats from(DuLieuNguoiChoi data) {
        if (data == null) return null;
        LocalOfflineCharacterStats s = new LocalOfflineCharacterStats();
        s.sucManh = data.getSucManh();
        s.theLuc = data.getTheLuc();
        s.hpGoc = data.getHpGoc();
        s.kiGoc = data.getKiGoc();
        s.hpToiDa = data.getHpToiDa();
        s.kiToiDa = data.getKiToiDa();
        s.hpHienTai = data.getHpHienTai();
        s.kiHienTai = data.getKiHienTai();
        s.sucDanhGoc = data.getSucDanhGoc();
        s.sucDanh = data.getSucDanhNhanVat();
        s.giapGoc = data.getGiapGoc();
        s.giap = data.getGiapNhanVat();
        s.chiMangGoc = data.getChiMangGoc();
        s.chiMang = data.getChiMangNhanVat();
        s.satThuongChiMang = data.getSatThuongChiMang();
        s.giamSatThuong = data.getGiamSatThuongNhanVat();
        s.tiemNang = data.getTiemNangNhanVat();
        s.diemSoiDong = data.getDiemSoiDongNhanVat();
        s.capCayDau = data.getCapCayDau();
        s.soDauThan = data.getSoDauThan();
        s.vang = data.getVang();
        s.ngoc = data.getNgoc();
        s.capBac = data.getCapBac();
        for (int i = 0; i < 9; i++) s.capSkill[i] = Math.max(0, data.getCapSkill(i));
        return s;
    }

    public static LocalOfflineCharacterStats from(NhanVat nv) {
        if (nv == null) return null;
        LocalOfflineCharacterStats s = new LocalOfflineCharacterStats();
        s.sucManh = nv.getSucManh();
        s.theLuc = nv.getTheLuc();
        s.hpGoc = nv.getHpGoc();
        s.kiGoc = nv.getKiGoc();
        s.hpToiDa = nv.getHpToiDa();
        s.kiToiDa = nv.getKiToiDa();
        s.hpHienTai = nv.getHpHienTai();
        s.kiHienTai = nv.getKiHienTai();
        s.sucDanhGoc = nv.getSucDanhGoc();
        s.sucDanh = nv.getSucDanhNhanVat();
        s.giapGoc = nv.getGiapGoc();
        s.giap = nv.getGiapNhanVat();
        s.chiMangGoc = nv.getChiMangGoc();
        s.chiMang = nv.getChiMangNhanVat();
        s.satThuongChiMang = nv.getSatThuongChiMang();
        s.giamSatThuong = nv.getGiamSatThuongNhanVat();
        s.tiemNang = nv.getTiemNangNhanVat();
        s.diemSoiDong = nv.getDiemSoiDongNhanVat();
        s.capCayDau = nv.getCapcaydau();
        s.soDauThan = nv.getSoDauThan();
        s.vang = nv.getVang();
        s.ngoc = nv.getNgoc();
        s.capBac = nv.getCapBac();
        for (int i = 0; i < 9; i++) s.capSkill[i] = nv.getCapSkill(i + 1);
        return s;
    }
}
