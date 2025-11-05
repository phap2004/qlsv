package com.example.qlsv2;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class AssignmentActivity extends AppCompatActivity {

    Spinner spnGV, spnMonHoc, spnHocKy;
    EditText edtNamHoc;
    Button btnThem, btnXoa, btnSua;
    ListView lvPhanCong;

    ArrayAdapter<String> gvAdapter, mhAdapter, pcAdapter, hkAdapter;
    List<String> listGV,   listMH,  listPC;
    DatabaseHelper db;
    int selectedId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assignment);

        db          = new DatabaseHelper(this);

        spnGV       = findViewById(R.id.spnGV);
        spnMonHoc   = findViewById(R.id.spnMonHoc);
        spnHocKy    = findViewById(R.id.spnHocKy);
        edtNamHoc   = findViewById(R.id.edtNamHoc);
        btnThem     = findViewById(R.id.btnthempc);
        btnXoa      = findViewById(R.id.btnxoapc);
        btnSua      = findViewById(R.id.btnsuapc);
        lvPhanCong  = findViewById(R.id.lvPhanCong);

        //HK
        hkAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item,
                new String[]{"HK1", "HK2", "HK3"});
        hkAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnHocKy.setAdapter(hkAdapter);

        loadSpinners();
        loadPhanCong();

        btnThem.setOnClickListener(v -> {
            String magv  = spnGV.getSelectedItem().toString().split(" - ")[0].trim();
            String mamon = spnMonHoc.getSelectedItem().toString().split(" - ")[0].trim();
            String hocky  = spnHocKy.getSelectedItem().toString();
            String namhoc = edtNamHoc.getText().toString().trim();

            if (magv.isEmpty() || mamon.isEmpty() || namhoc.isEmpty()) {
                Toast.makeText(this,"Nhập đủ thông tin!",Toast.LENGTH_SHORT).show();
                return;
            }
            if (db.monDaCoGV(mamon, hocky, namhoc)) {
                Toast.makeText(this,"Môn đã có GV ở kỳ này!",Toast.LENGTH_SHORT).show();
                return;
            }

            boolean ok = db.insertPhanCong(magv, mamon, hocky, namhoc);
            Toast.makeText(this, ok?"Thêm thành công":"Thêm thất bại", Toast.LENGTH_SHORT).show();
            if (ok) { reloadAll(); }
        });

        btnXoa.setOnClickListener(v -> {
            if (selectedId == -1) {
                Toast.makeText(this, "Chọn dòng để xoá", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean ok = db.deletePhanCong(selectedId);
            Toast.makeText(this, ok ? "Đã xoá" : "Xoá thất bại!", Toast.LENGTH_SHORT).show();
            if (ok) reloadAll();
        });

        btnSua.setOnClickListener(v -> {
            if (selectedId == -1) { Toast.makeText(this,"Chọn dòng để sửa",Toast.LENGTH_SHORT).show(); return; }
            String magv   = spnGV.getSelectedItem().toString();
            String mamon  = spnMonHoc.getSelectedItem().toString();
            String hocky  = spnHocKy.getSelectedItem().toString();
            String namhoc = edtNamHoc.getText().toString().trim();
            //check gv
            if (db.monDaCoGV(mamon, hocky, namhoc) &&
                    !db.isSameRecord(selectedId, mamon, hocky, namhoc)) {
                Toast.makeText(this,"Đã có GV cho môn/kỳ này!",Toast.LENGTH_SHORT).show();
                return;
            }

            db.updatePhanCong(selectedId, magv, mamon, hocky, namhoc);
            Toast.makeText(this,"Đã sửa",Toast.LENGTH_SHORT).show();
            reloadAll();
        });


        lvPhanCong.setOnItemClickListener((a, v, i, l) -> {
            String item = listPC.get(i);
            selectedId  = Integer.parseInt(item.split(" - ")[0].trim()); // ID

            String magv   = item.split("GV: ")[1].split(" \\|")[0];      // GV001
            String mamon  = item.split("Môn: ")[1].split(" \\|")[0];     // MH001
            String hocky  = item.split("Học kỳ: ")[1].split(" \\|")[0];  // HK1
            String namhoc = item.split("Năm: ")[1].trim();               // 2024-2025

            spnGV.setSelection(indexStartsWith(listGV, magv));   // ← tìm bằng prefix
            spnMonHoc.setSelection(indexStartsWith(listMH, mamon));
            spnHocKy.setSelection(hkAdapter.getPosition(hocky));
            edtNamHoc.setText(namhoc);
        });

    }

    void loadSpinners() {
        listGV = db.getMagv();
        listMH = db.getMamon();

        gvAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listGV);
        mhAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, listMH);
        gvAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        mhAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spnGV.setAdapter(gvAdapter);
        spnMonHoc.setAdapter(mhAdapter);
    }

    void loadPhanCong() {
        listPC = db.getAllPhanCong();   //lay list pc
        pcAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listPC);
        lvPhanCong.setAdapter(pcAdapter);
    }

    void clearInput() {
        spnGV.setSelection(0);
        spnMonHoc.setSelection(0);
        spnHocKy.setSelection(0);
        edtNamHoc.setText("");
        selectedId = -1;
    }
    private int indexStartsWith(List<String> list, String code){
        for (int i = 0; i < list.size(); i++){
            if (list.get(i).startsWith(code)) return i;
        }
        return -1;
    }

    void reloadAll() { loadPhanCong(); loadSpinners(); clearInput(); }
}
