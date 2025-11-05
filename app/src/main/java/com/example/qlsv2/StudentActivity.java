package com.example.qlsv2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class StudentActivity extends AppCompatActivity {

    String username;
    Button btnThongTin, btnDangkymon, btnGPA, btnDoimksv, btnChat, btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student);

        username = getIntent().getStringExtra("username");
        DatabaseHelper db = new DatabaseHelper(this);
        String hoten = db.getHoTenSVbyUsername(username);

        btnLogout = findViewById(R.id.btnLogout);
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(StudentActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        TextView txtWelcome = findViewById(R.id.txtWelcomeStudent);
        txtWelcome.setText("Chào sinh viên: " + hoten);

        btnThongTin = findViewById(R.id.btnThongTin);
        btnDangkymon = findViewById(R.id.btnDangkymon);
        btnGPA = findViewById(R.id.btnGPA);
        btnChat = findViewById(R.id.btnChat);
        btnDoimksv = findViewById(R.id.btnDoimksv);

        btnThongTin.setOnClickListener(v -> {
            Intent intent = new Intent(StudentActivity.this, InforSVActivity.class);
            intent.putExtra("username", username);
            startActivity(intent);
        });

        btnChat.setOnClickListener(v -> {
            Intent intent = new Intent(StudentActivity.this, ChatActivity.class);
            intent.putExtra("username", username);
            startActivity(intent);
        });
        btnDangkymon.setOnClickListener(v -> {
            Intent intent = new Intent(StudentActivity.this, DKMHActivity.class);
            intent.putExtra("username", username);
            startActivity(intent);
        });
        btnGPA.setOnClickListener(v -> {
            Intent intent = new Intent(StudentActivity.this, GPAActivity.class);
            intent.putExtra("masv", username);
            startActivity(intent);
        });
        btnDoimksv.setOnClickListener(v -> {
            Intent intent = new Intent(StudentActivity.this, DoiMkSvActivity.class);
            intent.putExtra("username", username);
            startActivity(intent);
        });

    }
}