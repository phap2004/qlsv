package com.example.qlsv2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class TeacherActivity extends AppCompatActivity {

    String username, magv;
    Button btnXemMonHoc, btnThongtinGV, btnXemSinhVien, btnNhapDiem, btnDoimkgv, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher);

        btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(TeacherActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish(); // Kết thúc TeacherActivity
            }
        });

        username = getIntent().getStringExtra("username");
        magv = getIntent().getStringExtra("magv");
        DatabaseHelper db = new DatabaseHelper(this);
        String hoten = db.getHoTenGVbyUsername(username);

        TextView txtWelcome = findViewById(R.id.txtWelcomeTeacher);
        txtWelcome.setText("Chào giảng viên: " + hoten);

        btnThongtinGV = findViewById(R.id.btnThongTinGV);
        btnXemMonHoc = findViewById(R.id.btnXemMonHoc);
        btnXemSinhVien = findViewById(R.id.btnXemSinhVien);
        btnNhapDiem = findViewById(R.id.btnNhapDiem);
        btnDoimkgv = findViewById(R.id.btnDoimkgv);

        btnThongtinGV.setOnClickListener(v -> {
            Intent intent = new Intent(TeacherActivity.this, InforGVActivity.class);
            intent.putExtra("magv", username);
            startActivity(intent);
        });

        btnXemMonHoc.setOnClickListener(v -> {
            Intent intent = new Intent(TeacherActivity.this, TeacherMonHocActivity.class);
            intent.putExtra("magv", username);
            startActivity(intent);
        });

        btnXemSinhVien.setOnClickListener(v -> {
            Intent intent = new Intent(TeacherActivity.this, XemSinhVienActivity.class);
            intent.putExtra("magv", username);
            startActivity(intent);

        });

        btnNhapDiem.setOnClickListener(v -> {
            Intent intent = new Intent(TeacherActivity.this, NhapDiemActivity.class);
            intent.putExtra("magv", username);
            startActivity(intent);
        });

        btnDoimkgv.setOnClickListener(v -> {
            Intent intent = new Intent(TeacherActivity.this, DoiMkGvActivity.class);
            intent.putExtra("magv", username);
            startActivity(intent);
        });

    }
}

