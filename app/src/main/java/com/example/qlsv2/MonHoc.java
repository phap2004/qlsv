package com.example.qlsv2;
public class MonHoc {
    private String mamon, tenmon;
    private int tinchi;

    public MonHoc(String mamon, String tenmon, int tinchi) {
        this.mamon = mamon;
        this.tenmon = tenmon;
        this.tinchi = tinchi;
    }

    public String getMamon() { return mamon; }
    public String getTenmon() { return tenmon; }
    public int getTinchi() { return tinchi; }
}
