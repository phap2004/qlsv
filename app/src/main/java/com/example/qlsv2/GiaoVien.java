package com.example.qlsv2;

public class GiaoVien {
    private String magv;
    private String hoten;
    private String email;
    private String cccd;

    public GiaoVien(String magv, String hoten, String email, String cccd) {
        this.magv = magv;
        this.hoten = hoten;
        this.email = email;
        this.cccd = cccd;
    }

    public String getMaGv() { return magv; }
    public String getHoTen() { return hoten; }
    public String getEmail() { return email; }

    public String getCccd() { return cccd; }
}
