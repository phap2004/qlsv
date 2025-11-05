package com.example.qlsv2;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;
import android.database.Cursor;
import androidx.appcompat.app.AlertDialog;



import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class TksvActivity extends AppCompatActivity {

    Spinner spnMalop;
    TableLayout tableLayout;
    DatabaseHelper dbHelper;

    EditText edtMasv, edtHoten, edtNgaysinh, edttimsv, edtCCCD;
    Button btnthemsv, btnxoasv, btnsuasv, btntimsv, btnResetPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tksv);

        // Khởi tạo các view
        edtMasv = findViewById(R.id.edtMasv);
        edtHoten = findViewById(R.id.edtHoten);
        edtNgaysinh = findViewById(R.id.edtNgaysinh);
        edtCCCD = findViewById(R.id.edtCCCD);
        edttimsv = findViewById(R.id.edttimsv);

        btnthemsv = findViewById(R.id.btnthemsv);
        btnxoasv = findViewById(R.id.btnxoasv);
        btnsuasv = findViewById(R.id.btnsuasv);
        btntimsv = findViewById(R.id.btnTimsv);
        btnResetPassword = findViewById(R.id.btnResetPassword);

        spnMalop = findViewById(R.id.spnMalop);
        tableLayout = findViewById(R.id.tableSinhVien);
        dbHelper = new DatabaseHelper(this);

        loadSpinnerMaLop();
        loadTableSV();
        setNextMaSV();

        btnthemsv.setOnClickListener(v -> {
            String masv      = dbHelper.getNextMaSV();
            String hoten     = edtHoten.getText().toString().trim();
            String ngaysinh  = edtNgaysinh.getText().toString().trim();
            String malop     = spnMalop.getSelectedItem().toString();
            String cccd      = edtCCCD.getText().toString().trim();
            String username  = masv;
            String password  = cccd;

            if (hoten.isEmpty() || ngaysinh.isEmpty() || malop.isEmpty() || cccd.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (dbHelper.isCccdExistsSinhVien(cccd, masv) ||   // bỏ qua bản ghi chính nó
                    dbHelper.isCccdExistsGiaoVien(cccd, null)) {
                Toast.makeText(this, "CCCD đã tồn tại!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Không cần check isUsernameExists vì mã luôn mới.
            boolean sinhvienSuccess = dbHelper.insertSinhVien(masv, hoten, ngaysinh, malop, cccd);
            boolean userSuccess     = dbHelper.insertUser(username, password, "student", masv, null);

            if (sinhvienSuccess && userSuccess) {
                Toast.makeText(this, "Thêm sinh viên thành công", Toast.LENGTH_SHORT).show();
                loadTableSV();
                clearForm();        // sẽ tự đặt mã mới
            } else {
                Toast.makeText(this, "Thêm thất bại!", Toast.LENGTH_SHORT).show();
            }
        });


        btnxoasv.setOnClickListener(v -> {
            String masv = edtMasv.getText().toString().trim();

            // 1) Kiểm tra nhập liệu
            if (masv.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập Mã SV để xoá!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 2) Kiểm tra mã SV tồn tại?
            if (!dbHelper.checkmasv(masv)) {
                Toast.makeText(this, "Mã SV không tồn tại!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 3) Chỉ cần 1 lệnh xoá (hàm đã xử lý bảng con + users)
            boolean success = dbHelper.deleteSinhVien(masv);

            // 4) Thông báo & refresh
            if (success) {
                Toast.makeText(this, "Xoá sinh viên thành công!", Toast.LENGTH_SHORT).show();
                loadTableSV();
                clearForm();
            } else {
                Toast.makeText(this, "Xoá thất bại!", Toast.LENGTH_SHORT).show();
            }
        });


        btnsuasv.setOnClickListener(v->{
            String masv = edtMasv.getText().toString().trim();
            String hoten = edtHoten.getText().toString().trim();
            String ngaysinh = edtNgaysinh.getText().toString().trim();
            String malop = spnMalop.getSelectedItem().toString();
            String cccd = edtCCCD.getText().toString().trim();

            if (masv.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập Mã SV để xoá!", Toast.LENGTH_SHORT).show();
                return;
            }
            // Kiểm tra xem mã sinh viên có tồn tại không
            if (!dbHelper.checkmasv(masv)) {
                Toast.makeText(this, "Mã SV không tồn tại!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (dbHelper.isCccdExistsSinhVien(cccd, masv)) {
                Toast.makeText(this, "CCCD đã tồn tại!", Toast.LENGTH_SHORT).show();
                return;
            }
            // Cập nhật sinh viên
            boolean updateSV = dbHelper.updateSinhVien(masv, hoten, ngaysinh, malop, cccd);

            // Cập nhật tài khoản người dùng (password = CCCD)
            boolean updateUser = dbHelper.updateUserPassword(masv, cccd);
            if (updateSV && updateUser) {
                Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                loadTableSV();
                clearForm();
            } else {
                Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
            }
        });

        btntimsv.setOnClickListener(v -> {
            String masv = edttimsv.getText().toString().trim();

            if (masv.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mã sinh viên cần tìm!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Tìm sinh viên theo mã
            Cursor cursor = dbHelper.getUserByMaSV(masv);
            if (cursor != null && cursor.moveToFirst()) {
                // Lấy dữ liệu và hiển thị lên form
                String hoten = cursor.getString(cursor.getColumnIndexOrThrow("hoten"));
                String ngaysinh = cursor.getString(cursor.getColumnIndexOrThrow("ngaysinh"));
                String cccd = cursor.getString(cursor.getColumnIndexOrThrow("cccd"));
                String malop = cursor.getString(cursor.getColumnIndexOrThrow("malop"));

                edtMasv.setText(masv);
                edtHoten.setText(hoten);
                edtNgaysinh.setText(ngaysinh);
                edtCCCD.setText(cccd);

                // Đặt spinner malop
                for (int i = 0; i < spnMalop.getCount(); i++) {
                    if (spnMalop.getItemAtPosition(i).toString().equals(malop)) {
                        spnMalop.setSelection(i);
                        break;
                    }
                }

                cursor.close();
            } else {
                Toast.makeText(this, "Không tìm thấy sinh viên!", Toast.LENGTH_SHORT).show();
            }
        });


        btnResetPassword.setOnClickListener(v -> {
            String masv = edtMasv.getText().toString().trim();

            if (masv.isEmpty()) {
                Toast.makeText(v.getContext(), "Vui lòng nhập mã sinh viên", Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Xác nhận đặt lại mật khẩu")
                    .setMessage("Mật khẩu sẽ được đặt lại thành CCCD của sinh viên. Bạn chắc chắn?")
                    .setPositiveButton("Đồng ý", (dialog, which) -> {
                        boolean success = dbHelper.datLaiMatKhauSV(masv);
                        if (success) {
                            Toast.makeText(v.getContext(), "Đặt lại mật khẩu thành công!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(v.getContext(), "Không tìm thấy sinh viên!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Huỷ", null)
                    .show();
        });

    }

    private void loadSpinnerMaLop() {
        List<String> maLopList = dbHelper.getAllMaLop();
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, maLopList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spnMalop.setAdapter(adapter);
    }

    private void loadTableSV() {
        List<SinhVien> sinhVienList = dbHelper.getAllSinhVien();

        if (tableLayout.getChildCount() > 1) {
            tableLayout.removeViews(1, tableLayout.getChildCount() - 1);
        }

        for (SinhVien sv : sinhVienList) {
            TableRow row = new TableRow(this);

            TextView tvMa = new TextView(this);
            tvMa.setText(sv.getMaSv());
            tvMa.setPadding(8, 8, 8, 8);

            TextView tvTen = new TextView(this);
            tvTen.setText(sv.getHoTen());
            tvTen.setPadding(8, 8, 8, 8);

            TextView tvNgaySinh = new TextView(this);
            tvNgaySinh.setText(sv.getNgaySinh());
            tvNgaySinh.setPadding(8, 8, 8, 8);

            TextView tvLop = new TextView(this);
            tvLop.setText(sv.getMaLop());
            tvLop.setPadding(8, 8, 8, 8);

            TextView tvCccd = new TextView(this);
            tvCccd.setText(sv.getCccd());
            tvCccd.setPadding(8, 8, 8, 8);

            row.addView(tvMa);
            row.addView(tvTen);
            row.addView(tvNgaySinh);
            row.addView(tvLop);
            row.addView(tvCccd);

            row.setOnClickListener(view -> {
                edtMasv.setText(sv.getMaSv());
                edtHoten.setText(sv.getHoTen());
                edtNgaysinh.setText(sv.getNgaySinh());
                edtCCCD.setText(sv.getCccd());

                // Set spinner mã lớp
                ArrayAdapter<String> adapter = (ArrayAdapter<String>) spnMalop.getAdapter();
                int position = adapter.getPosition(sv.getMaLop());
                if (position >= 0) {
                    spnMalop.setSelection(position);
                }
            });

            tableLayout.addView(row);
        }
    }

    private void setNextMaSV() {
        String newId = dbHelper.getNextMaSV();
        edtMasv.setText(newId);
        edtMasv.setEnabled(false);
    }


    private void clearForm() {
        edtHoten.setText("");
        edtNgaysinh.setText("");
        edtCCCD.setText("");
        spnMalop.setSelection(0);
        setNextMaSV();
    }

}
