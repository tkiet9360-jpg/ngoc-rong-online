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
