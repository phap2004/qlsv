package com.example.qlsv2;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.example.qlsv2.adapter.MonHocAdapter;

import java.util.List;

public class SubjectActivity extends AppCompatActivity {

    EditText edtMamon, edtTenmon, edtTinchi, txtTimMon;
    Button   btnThemMon, btnSuaMon, btnXoaMon, btnTimMon;
    ListView lvMonhoc;

    ArrayAdapter<String> listViewAdapter;     // dùng cho kết quả tìm kiếm

    DatabaseHelper dbHelper;
    List<MonHoc>   monhocList;
    MonHocAdapter monHocAdapter;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject);

        dbHelper   = new DatabaseHelper(this);
        edtMamon   = findViewById(R.id.edtMamon);
        edtTenmon  = findViewById(R.id.edtTenmon);
        edtTinchi  = findViewById(R.id.edtTinchi);
        txtTimMon  = findViewById(R.id.txtTimMon);
        btnThemMon = findViewById(R.id.btnThemMon);
        btnSuaMon  = findViewById(R.id.btnSuaMon);
        btnXoaMon  = findViewById(R.id.btnXoaMon);
        btnTimMon  = findViewById(R.id.btnTimMon);
        lvMonhoc   = findViewById(R.id.lvMonhoc);

        setNextMaMon();
        loadMonHoc();

        btnThemMon.setOnClickListener(v -> {
            String mamon  = dbHelper.getNextMaMon();
            String tenmon = edtTenmon.getText().toString().trim();
            String tinStr = edtTinchi.getText().toString().trim();

            if (tenmon.isEmpty() || tinStr.isEmpty()) {
                Toast.makeText(this, "Nhập tên môn & tín chỉ!", Toast.LENGTH_SHORT).show();
                return;
            }
            int tinchi = Integer.parseInt(tinStr);

            if (dbHelper.themMonHoc(mamon, tenmon, tinchi)) {
                Toast.makeText(this, "Đã thêm " + mamon, Toast.LENGTH_SHORT).show();
                resetForm();
            } else {
                Toast.makeText(this, "Thêm thất bại (trùng mã?)", Toast.LENGTH_SHORT).show();
            }
        });

        btnSuaMon.setOnClickListener(v -> {
            String mamon  = edtMamon.getText().toString();
            String tenmon = edtTenmon.getText().toString().trim();
            String tinStr = edtTinchi.getText().toString().trim();

            if (tenmon.isEmpty() || tinStr.isEmpty()) {
                Toast.makeText(this, "Nhập tên môn & tín chỉ!", Toast.LENGTH_SHORT).show();
                return;
            }
            int tinchi = Integer.parseInt(tinStr);

            if (dbHelper.capNhatMonHoc(mamon, tenmon, tinchi)) {
                Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                resetForm();
            } else {
                Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
            }
        });

        btnXoaMon.setOnClickListener(v -> {
            String mamon = edtMamon.getText().toString();
            if (dbHelper.xoaMonHoc(mamon)) {
                Toast.makeText(this, "Đã xoá " + mamon, Toast.LENGTH_SHORT).show();
                resetForm();
            } else {
                Toast.makeText(this, "Xoá thất bại!", Toast.LENGTH_SHORT).show();
            }
        });

        btnTimMon.setOnClickListener(v -> {
            String keyword = txtTimMon.getText().toString().trim();
            List<String> kq = dbHelper.timMonHoc(keyword);   // hàm cũ trả List<String>
            updateListView(kq);
        });

        lvMonhoc.setOnItemClickListener((parent, view, pos, id) -> {
            MonHoc mon = monhocList.get(pos);
            edtMamon.setText(mon.getMamon());
            edtTenmon.setText(mon.getTenmon());
            edtTinchi.setText(String.valueOf(mon.getTinchi()));
            edtMamon.setEnabled(false);          // không cho sửa mã
        });
    }


    private void loadMonHoc() {
        monhocList   = dbHelper.getAllMonHoc();
        monHocAdapter = new MonHocAdapter(this, monhocList, dbHelper);
        lvMonhoc.setAdapter(monHocAdapter);
    }

    private void updateListView(List<String> list) {
        listViewAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, list);
        lvMonhoc.setAdapter(listViewAdapter);
    }

    private void setNextMaMon() {
        String newId = dbHelper.getNextMaMon();
        edtMamon.setText(newId);
        edtMamon.setEnabled(false);
    }

    private void resetForm() {
        edtTenmon.setText("");
        edtTinchi.setText("");
        txtTimMon.setText("");
        setNextMaMon();
        loadMonHoc();
    }
}
