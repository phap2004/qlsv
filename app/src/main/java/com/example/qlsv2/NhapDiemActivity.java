package com.example.qlsv2;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;


public class NhapDiemActivity extends AppCompatActivity {

    private Spinner spinnerMonHoc;
    private ListView listViewSinhVien;
    private TextView txtThongTin;
    private EditText edtDiem;
    private Button btnThemDiem;

    private DatabaseHelper db;
    private String magv;

    private ArrayList<PhanCong> danhSachMon;
    private ArrayList<String> danhSachSV;

    private int    selectedIdPhanCong = -1;
    private String selectedMasv       = "";
    private String selectedTenMon     = "";
    private String selectedTensv      = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_nhap_diem);

        // Ánh xạ view
        spinnerMonHoc   = findViewById(R.id.spinnerMonHoc);
        listViewSinhVien = findViewById(R.id.listViewSinhVien);
        txtThongTin     = findViewById(R.id.txtThongTin);
        edtDiem         = findViewById(R.id.edtDiem);
        btnThemDiem     = findViewById(R.id.btnThemDiem);

        // Khởi tạo DB
        db = new DatabaseHelper(this);

        // Lấy mã giảng viên được truyền từ Intent
        magv = getIntent().getStringExtra("magv");
        if (magv == null || magv.isEmpty()) {
            Toast.makeText(this, "Không lấy được mã giảng viên", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Nạp spinner môn học
        loadMonHoc();

        // Khi chọn một phân công (môn-học kỳ-năm học)
        spinnerMonHoc.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                PhanCong pc        = danhSachMon.get(position);
                selectedIdPhanCong = pc.getid();
                selectedTenMon     = pc.gettenmon();

                // Reset thông tin
                selectedMasv  = "";
                selectedTensv = "";
                edtDiem.setText("");
                txtThongTin.setText("Chọn sinh viên để nhập điểm");

                // Nạp danh sách SV đăng ký đúng idPhanCong
                loadSinhVienDangKy(selectedIdPhanCong);
            }

            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });

        // Khi bấm vào sinh viên trong ListView
        listViewSinhVien.setOnItemClickListener((parent, view, position, id) -> {
            String info  = danhSachSV.get(position);     // "SV001 - Nguyễn Văn A"
            String[] arr = info.split(" - ", 2);
            selectedMasv  = arr[0];
            selectedTensv = arr.length > 1 ? arr[1] : "";

            txtThongTin.setText("Nhập điểm cho " + selectedTensv + " (" + selectedMasv + ") - " + selectedTenMon);
        });

        // Nút lưu điểm
        btnThemDiem.setOnClickListener(v -> {
            String diemStr = edtDiem.getText().toString().trim();

            if (selectedIdPhanCong == -1 || selectedMasv.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn môn và sinh viên", Toast.LENGTH_SHORT).show();
                return;
            }
            if (diemStr.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập điểm", Toast.LENGTH_SHORT).show();
                return;
            }

            float diem;
            try {
                diem = Float.parseFloat(diemStr);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Điểm không hợp lệ", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean ok = db.capNhatDiem(selectedIdPhanCong, selectedMasv, diem);
            if (ok) {
                Toast.makeText(this, "Đã lưu điểm!", Toast.LENGTH_SHORT).show();
                edtDiem.setText("");
                loadSinhVienDangKy(selectedIdPhanCong);   // refresh list
            } else {
                Toast.makeText(this, "Lỗi khi lưu điểm!", Toast.LENGTH_SHORT).show();
            }
        });
    }


     //load spinner danh sách môn (theo phân công) của giảng viên
    private void loadMonHoc() {
        danhSachMon = db.getPhanCongByMagv(magv);
        ArrayAdapter<PhanCong> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                danhSachMon
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonHoc.setAdapter(adapter);
    }

    //load ListView sinh viên theo idPhanCong
    private void loadSinhVienDangKy(int idPhanCong) {
        danhSachSV = db.getSinhVienByPhanCong(idPhanCong);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                danhSachSV
        );
        listViewSinhVien.setAdapter(adapter);
    }
}
