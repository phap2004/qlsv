package com.example.qlsv2;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


public class GPAActivity extends AppCompatActivity {

    private TextView txtInfoSV, txtGPAHK, txtGPANam, txtXepLoaiHK;
    private Spinner spnHocKy, spnNamHoc;
    private ListView lvMonHocDiem;

    private DatabaseHelper db;
    private String masv;

    private ArrayAdapter<String> hkAdapter, nhAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gpaactivity);

        txtInfoSV    = findViewById(R.id.txtInfoSV);
        txtGPAHK     = findViewById(R.id.txtGPA);
        txtGPANam    = findViewById(R.id.txtGPANam);
        txtXepLoaiHK = findViewById(R.id.txtXepLoai);
        lvMonHocDiem = findViewById(R.id.lvMonHocDiem);
        spnHocKy     = findViewById(R.id.spnHocKy);
        spnNamHoc    = findViewById(R.id.spnNamHoc);

        Intent intent = getIntent();
        masv = intent.getStringExtra("masv");
        if (masv == null || masv.isEmpty()) masv = intent.getStringExtra("username");
        if (masv == null || masv.isEmpty()) {
            Toast.makeText(this, "Không nhận được mã sinh viên", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        db = new DatabaseHelper(this);
        initSpinners();
        loadThongTinVaGPA();
    }

    //load dữ liệu vào spinner
    private void initSpinners() {
        List<String> listHK = db.getDistinctHocKy();
        if (listHK.isEmpty()) listHK.add("HK1");
        hkAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listHK);
        hkAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnHocKy.setAdapter(hkAdapter);

        List<String> listNH = db.getDistinctNamHoc();
        if (listNH.isEmpty()) listNH.add("2025-2026");
        nhAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listNH);
        nhAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnNamHoc.setAdapter(nhAdapter);

        AdapterView.OnItemSelectedListener reload = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { loadThongTinVaGPA(); }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        };
        spnHocKy.setOnItemSelectedListener(reload);
        spnNamHoc.setOnItemSelectedListener(reload);
    }

    private void loadThongTinVaGPA() {
        String hk = getSelected(spnHocKy);
        String nh = getSelected(spnNamHoc);
        if (hk.isEmpty() || nh.isEmpty()) return;

        String tenSV = db.getTenSinhVienByMa(masv);
        txtInfoSV.setText(String.format("Sinh viên: %s (%s)", tenSV, masv));

        ArrayList<String> bangDiem = db.getBangDiemChiTiet(masv, hk, nh);
        lvMonHocDiem.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, bangDiem));

        double gpaHK = db.tinhGPA(masv, hk, nh);
        txtGPAHK.setText(String.format(Locale.US, "GPA HK: %.2f", gpaHK));
        txtXepLoaiHK.setText("Xếp loại HK: " + xepLoai(gpaHK));

        double gpaNam = db.tinhGPATheoNam(masv, nh);
        txtGPANam.setText(String.format(Locale.US, "GPA Năm: %.2f", gpaNam));
    }

    private String getSelected(Spinner sp) {
        return sp.getSelectedItem() == null ? "" : sp.getSelectedItem().toString();
    }

    private String xepLoai(double gpa) {
        if (gpa >= 8.0)        return "Giỏi";
        if (gpa >= 6.5)        return "Khá";
        if (gpa >= 5.0)        return "Trung bình";
        if (gpa >= 3.5)        return "Yếu";
        return "Kém";
    }
}
