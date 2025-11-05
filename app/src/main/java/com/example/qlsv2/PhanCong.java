package com.example.qlsv2;

public class PhanCong {
    private int id;
    private String magv;
    private String mamon;
    private String hocky;
    private String namhoc;

    private String tenmon;

    public PhanCong(int id,
                    String magv,
                    String mamon,
                    String tenmon,
                    String hocky,
                    String namhoc) {
        this.id     = id;
        this.magv   = magv;
        this.mamon  = mamon;
        this.tenmon = tenmon;
        this.hocky  = hocky;
        this.namhoc = namhoc;
    }



    public String getMamon() {
        return mamon;
    }
    public int getid() {
        return id;
    }
    public String gettenmon() {
        return tenmon;
    }

    public void setId(int id) {
        this.id = id;
    }
    @Override
    public String toString() {
        return tenmon + " - " + hocky + " - " + namhoc;
    }


}
