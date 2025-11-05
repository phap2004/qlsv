package com.example.qlsv2;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class DKMHActivity extends AppCompatActivity {

    private Spinner spnHocKy, spnNamHoc, spnMonHoc;
    private ListView lvMonDaDangKy;
    private DatabaseHelper dbHelper;
    private String maSV;                       // mã sinh viên nhận từ Intent

    private ArrayAdapter<String> hkAdapter, nhAdapter, monAdapter, daDKAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dkmh);

        spnHocKy       = findViewById(R.id.spnHocKy);
        spnNamHoc      = findViewById(R.id.spnNamHoc);
        spnMonHoc      = findViewById(R.id.spnMonHoc);
        lvMonDaDangKy  = findViewById(R.id.lvMonDaDangKy);

        dbHelper = new DatabaseHelper(this);

        maSV = getIntent().getStringExtra("username");
        if (maSV == null || maSV.isEmpty()) {
            Toast.makeText(this, "Không nhận được mã sinh viên", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        initSpinners();
        initDangKyButton();   // chỉ còn nút Đăng ký
    }

    // ---------- KHỞI TẠO SPINNER & LIST ----------
    private void initSpinners() {
        hkAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                dbHelper.getDistinctHocKy());
        hkAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spnHocKy.setAdapter(hkAdapter);

        nhAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                dbHelper.getDistinctNamHoc());
        nhAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spnNamHoc.setAdapter(nhAdapter);

        monAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new ArrayList<>());
        monAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spnMonHoc.setAdapter(monAdapter);

        daDKAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1,
                new ArrayList<>());
        lvMonDaDangKy.setAdapter(daDKAdapter);

        AdapterView.OnItemSelectedListener reloadListener =
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(AdapterView<?> parent,
                                               View view,
                                               int position,
                                               long id) {
                        loadMonHocData();
                    }
                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {}
                };
        spnHocKy.setOnItemSelectedListener(reloadListener);
        spnNamHoc.setOnItemSelectedListener(reloadListener);

        loadMonHocData();
    }

    private void loadMonHocData() {
        String hk = getSelected(spnHocKy);
        String nh = getSelected(spnNamHoc);

        List<String> chuaDK = dbHelper.getTenMonHocChuaDangKy(maSV, hk, nh);
        monAdapter.clear();
        monAdapter.addAll(chuaDK);
        monAdapter.notifyDataSetChanged();

        List<String> daDK = dbHelper.getTenMonDaDangKy(maSV, hk, nh);
        daDKAdapter.clear();
        daDKAdapter.addAll(daDK);
        daDKAdapter.notifyDataSetChanged();
    }

    private void initDangKyButton() {
        findViewById(R.id.btnDangKy).setOnClickListener(v -> {
            String hk = getSelected(spnHocKy);
            String nh = getSelected(spnNamHoc);
            String tenMon = getSelected(spnMonHoc);
            if (tenMon.isEmpty()) {
                Toast.makeText(this, "Chưa chọn môn", Toast.LENGTH_SHORT).show();
                return;
            }
            String mamon = dbHelper.getMaMonTuTen(tenMon);
            boolean ok = dbHelper.dangKyMon(maSV, mamon, hk, nh);
            Toast.makeText(this,
                    ok ? "Đăng ký thành công"
                            : "Bạn đã đăng ký/không tìm thấy lớp",
                    Toast.LENGTH_SHORT).show();
            loadMonHocData();
        });
    }

    private String getSelected(Spinner sp) {
        return sp.getSelectedItem() == null
                ? ""
                : sp.getSelectedItem().toString();
    }
}
