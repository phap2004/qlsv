package com.example.qlsv2;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class XemSinhVienActivity extends AppCompatActivity {

    private Spinner  spinnerPhanCong;
    private ListView listViewSinhVien;
    private TextView txtSoLuongSinhVien;

    private DatabaseHelper db;
    private String magv;

    private ArrayList<PhanCong> danhSachPhanCong;
    private ArrayList<String>   danhSachSinhVien;

    private ArrayAdapter<PhanCong> spinnerAdapter;
    private ArrayAdapter<String>   listAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_xem_sinh_vien);

        // Ánh xạ
        spinnerPhanCong      = findViewById(R.id.spinnerPhanCong);
        listViewSinhVien     = findViewById(R.id.listViewSinhVien);
        txtSoLuongSinhVien   = findViewById(R.id.txtSoLuongSinhVien);

        db  = new DatabaseHelper(this);

        // Lấy mã GV từ Intent
        Intent intent = getIntent();
        magv = intent.getStringExtra("magv");
        Log.d("XemSinhVienActivity", "MAGV nhận được: " + magv);

        if (magv == null || magv.isEmpty()) {
            txtSoLuongSinhVien.setText("Không tìm thấy mã giảng viên");
            return;
        }

        loadPhanCong();

        spinnerPhanCong.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (!danhSachPhanCong.isEmpty()) {
                    PhanCong pc = danhSachPhanCong.get(position);
                    loadSinhVienTheoPhanCong(pc.getid());
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
    }

    //load spinner nhung mon duoc day (theo bang phancong)
    private void loadPhanCong() {
        danhSachPhanCong = db.getPhanCongByMagv(magv);

        spinnerAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                danhSachPhanCong // PhanCong.toString() sẽ hiển thị tên môn + HK + năm học
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPhanCong.setAdapter(spinnerAdapter);

        if (!danhSachPhanCong.isEmpty()) {
            loadSinhVienTheoPhanCong(danhSachPhanCong.get(0).getid());
        } else {
            danhSachSinhVien = new ArrayList<>();
            refreshListView();
        }
    }

    //load ds sv dua vao id phan cong
    private void loadSinhVienTheoPhanCong(int idPhanCong) {
        danhSachSinhVien = db.getSinhVienByPhanCong(idPhanCong);
        refreshListView();
    }

    //cap nhat lv
    private void refreshListView() {
        txtSoLuongSinhVien.setText("Số lượng sinh viên: " + danhSachSinhVien.size());
        listAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                danhSachSinhVien
        );
        listViewSinhVien.setAdapter(listAdapter);
    }
}
