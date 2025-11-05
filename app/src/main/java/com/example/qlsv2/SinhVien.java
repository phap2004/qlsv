package com.example.qlsv2;


public class SinhVien {
    private String maSv;
    private String hoTen;
    private String ngaySinh;
    private String cccd;
    private String maLop;


    public SinhVien(String maSv, String hoTen, String ngaySinh,String cccd, String maLop) {
        this.maSv = maSv;
        this.hoTen = hoTen;
        this.ngaySinh = ngaySinh;
        this.cccd = cccd;
        this.maLop = maLop;
    }

    public String getMaSv() { return maSv; }
    public String getHoTen() { return hoTen; }
    public String getNgaySinh() { return ngaySinh; }

    public String getCccd() { return cccd; }
    public String getMaLop() { return maLop; }

}
