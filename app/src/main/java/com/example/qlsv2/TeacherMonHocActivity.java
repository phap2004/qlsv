package com.example.qlsv2;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import android.widget.ListView;
import android.widget.ArrayAdapter;
import android.database.Cursor;

import java.util.ArrayList;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.content.Intent;

public class TeacherMonHocActivity extends AppCompatActivity {

    ListView lvMonHoc;
    ArrayAdapter<String> adapter;
    ArrayList<String> list;
    DatabaseHelper dbHelper;
    String magv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_mon_hoc);

        lvMonHoc = findViewById(R.id.listViewMonHocGV);
        dbHelper = new DatabaseHelper(this);
        list = new ArrayList<>();

        // Lấy magv từ Intent
        Intent intent = getIntent();
        magv = intent.getStringExtra("magv");

        loadMonHoc();
    }

    private void loadMonHoc() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT mh.mamon, mh.tenmon, mh.tinchi, pc.hocky, pc.namhoc " +
                        "FROM phancong pc " +
                        "JOIN monhoc mh ON pc.mamon = mh.mamon " +
                        "WHERE pc.magv = ?", new String[]{magv}
        );

        list.clear();
        while (cursor.moveToNext()) {
            String mamon = cursor.getString(0);
            String tenmon = cursor.getString(1);
            int tinchi = cursor.getInt(2);
            String hocky = cursor.getString(3);
            String namhoc = cursor.getString(4);
            list.add(mamon + " - " + tenmon + " (" + tinchi + " TC) - " + hocky + " - " + namhoc);
        }
        cursor.close();

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, list);
        lvMonHoc.setAdapter(adapter);
    }
}
