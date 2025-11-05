package com.example.qlsv2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class AdminActivity extends AppCompatActivity {

    Button btnTaiKhoan, btnMonHoc, btnPhanCong, btnThongKe, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(AdminActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        btnTaiKhoan = findViewById(R.id.btnTaiKhoan);
        btnTaiKhoan.setOnClickListener(v -> {
            show_activity_qltk();
        });

        btnMonHoc = findViewById(R.id.btnMonHoc);
        btnMonHoc.setOnClickListener(v -> {
            show_activity_Subject();
        });
        btnPhanCong = findViewById(R.id.btnPhanCong);
        btnPhanCong.setOnClickListener(v -> {
            show_activity_assignment();
        });
        btnThongKe = findViewById(R.id.btnThongKe);
        btnThongKe.setOnClickListener(v -> {
            show_activity_thongke();
        });
    }
    private void show_activity_Subject() {
        Intent intent = new Intent(AdminActivity.this, SubjectActivity.class);
        startActivity(intent);
    }
    private void show_activity_qltk() {
        Intent intent = new Intent(AdminActivity.this, QltkActivity.class);
        startActivity(intent);
    }
    private void show_activity_assignment() {
        Intent intent = new Intent(AdminActivity.this, AssignmentActivity.class);
        startActivity(intent);
    }

    private void show_activity_thongke() {
        Intent intent = new Intent(AdminActivity.this, ThongKeActivity.class);
        startActivity(intent);
    }
}
