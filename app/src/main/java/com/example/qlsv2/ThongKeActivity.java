package com.example.qlsv2;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;

public class ThongKeActivity extends AppCompatActivity {

    TextView txtSoLuongSinhVien, txtSoLuongGiaoVien, txtSoLuongUser, txtSoluongMh, txtSinhVienDaDangKy, txtSinhVienChuaDangKy;
    Button btnLamMoiThongKe;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_thong_ke);

        db = new DatabaseHelper(this);

        // Ánh xạ
        txtSoLuongSinhVien = findViewById(R.id.txtSoLuongSinhVien);
        txtSoLuongGiaoVien = findViewById(R.id.txtSoLuongGiaoVien);
        txtSoLuongUser = findViewById(R.id.txtSoLuongUser);
        txtSoluongMh = findViewById(R.id.txtSoLuongMh);
        txtSinhVienDaDangKy = findViewById(R.id.txtSinhVienDaDangKy);
        txtSinhVienChuaDangKy = findViewById(R.id.txtSinhVienChuaDangKy);
        btnLamMoiThongKe = findViewById(R.id.btnLamMoiThongKe);

        // Tải thống kê lần đầu
        loadThongKe();

        btnLamMoiThongKe.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadThongKe();
            }
        });
    }

    private void loadThongKe() {
        int soSV = db.demSinhVien();
        int soGV = db.demGiaoVien();
        int soUser = db.demUser();
        int soSVDaDK = db.demSinhVienDaDangKyMon();
        int soMonHoc = db.demMonhoc();
        int soSVChuaDK = soSV - soSVDaDK;

        txtSoLuongSinhVien.setText("Số lượng sinh viên: " + soSV);
        txtSoLuongGiaoVien.setText("Số lượng giảng viên: " + soGV);
        txtSoLuongUser.setText("Số lượng tài khoản user: " + soUser);
        txtSoluongMh.setText("Số lượng môn học: " + soMonHoc);
        txtSinhVienDaDangKy.setText("Sinh viên đã đăng ký môn học: " + soSVDaDK);
        txtSinhVienChuaDangKy.setText("Sinh viên chưa đăng ký môn học: " + soSVChuaDK);
    }
}
