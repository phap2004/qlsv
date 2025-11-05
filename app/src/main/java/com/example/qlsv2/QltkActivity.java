package com.example.qlsv2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class QltkActivity extends AppCompatActivity {
    private Button btnStudent, btnTeacher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_qltk);

        btnStudent = findViewById(R.id.btnstudent);
        btnTeacher = findViewById(R.id.btnteacher);

        btnStudent.setOnClickListener(v -> {
            Intent intent = new Intent(QltkActivity.this, TksvActivity.class);
            startActivity(intent);
        });

        btnTeacher.setOnClickListener(v -> {
            Intent intent = new Intent(QltkActivity.this, TkgvActivity.class);
            startActivity(intent);
        });
    }
}



