package com.example.qlsv2;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import java.util.List;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;



import androidx.appcompat.app.AppCompatActivity;

public class TkgvActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private TableLayout tableLayout;
    private EditText edtMagv, edtHoten, edtEmail, edtCCCD, edttimgv;
    private Button btnthemgv, btnxoagv, btnsuagv, btntimgv,btnResetPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tkgv);

        dbHelper = new DatabaseHelper(this);

        // Ánh xạ view
        edtMagv = findViewById(R.id.edtMagv);
        edtHoten = findViewById(R.id.edtHoten);
        edtEmail = findViewById(R.id.edtEmail);
        edtCCCD = findViewById(R.id.edtCCCD);
        edttimgv = findViewById(R.id.edttimgv);
        btnthemgv = findViewById(R.id.btnthemgv);
        btnxoagv = findViewById(R.id.btnxoagv);
        btnsuagv = findViewById(R.id.btnsuagv);
        btntimgv = findViewById(R.id.btntimgv);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        tableLayout = findViewById(R.id.tableGV);

        loadTableGV();
        setNextMaGV();

        btnthemgv.setOnClickListener(v -> {
            String magv   = dbHelper.getNextMaGV();
            String hoten  = edtHoten.getText().toString().trim();
            String email  = edtEmail.getText().toString().trim();
            String cccd   = edtCCCD.getText().toString().trim();

            String username = magv;
            String password = cccd;

            if (hoten.isEmpty() || email.isEmpty() || cccd.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (dbHelper.isCccdExistsSinhVien(cccd, null) ||
                    dbHelper.isCccdExistsGiaoVien(cccd, null)) {
                Toast.makeText(this, "CCCD đã tồn tại ở GV hoặc SV khác!", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean giaovienSuccess = dbHelper.insertGiaoVien(magv, hoten, email, cccd);
            boolean userSuccess     = dbHelper.insertUser(username, password, "teacher", null, magv);

            if (giaovienSuccess && userSuccess) {
                Toast.makeText(this, "Thêm giảng viên thành công", Toast.LENGTH_SHORT).show();
                loadTableGV();
                clearFormGV();
            } else {
                Toast.makeText(this, "Thêm thất bại!", Toast.LENGTH_SHORT).show();
            }
        });


        btnxoagv.setOnClickListener(v -> {
            String magv = edtMagv.getText().toString().trim();

            // 1) Kiểm tra nhập liệu
            if (magv.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập Mã GV để xoá!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 2) Kiểm tra mã GV có tồn tại không
            if (!dbHelper.checkmagv(magv)) {
                Toast.makeText(this, "Mã GV không tồn tại!", Toast.LENGTH_SHORT).show();
                return;
            }

            // 3) Xoá – chỉ cần GỌI MỘT HÀM
            boolean success = dbHelper.deleteGiaoVien(magv);   // đã xoá users, phancong, dangkymon bên trong

            // 4) Thông báo & làm mới giao diện
            if (success) {
                Toast.makeText(this, "Xoá giảng viên thành công!", Toast.LENGTH_SHORT).show();
                loadTableGV();
                clearFormGV();
            } else {
                Toast.makeText(this, "Xoá thất bại!", Toast.LENGTH_SHORT).show();
            }
        });


        btnsuagv.setOnClickListener(v -> {
            String magv  = edtMagv.getText().toString().trim();
            String hoten = edtHoten.getText().toString().trim();
            String email = edtEmail.getText().toString().trim();
            String cccd  = edtCCCD.getText().toString().trim();

            if (magv.isEmpty() || hoten.isEmpty() || email.isEmpty() || cccd.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!dbHelper.checkmagv(magv)) {
                Toast.makeText(this, "Mã GV không tồn tại!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (dbHelper.isCccdExistsSinhVien(cccd, null) ||   // bỏ qua bản ghi chính nó
                    dbHelper.isCccdExistsGiaoVien(cccd, magv)) {
                Toast.makeText(this, "CCCD đã tồn tại!", Toast.LENGTH_SHORT).show();
                return;
            }
            /* 1. Cập nhật bảng giaovien */
            boolean updateGV = dbHelper.updateGiaoVien(magv, hoten, email, cccd);

            /* 2. Luôn đặt lại mật khẩu = CCCD mới */
            boolean updateUser = dbHelper.updateUserPassword(magv, cccd);

            if (updateGV && updateUser) {
                Toast.makeText(this, "Cập nhật thành công!", Toast.LENGTH_SHORT).show();
                loadTableGV();
                clearFormGV();
            } else {
                Toast.makeText(this, "Cập nhật thất bại!", Toast.LENGTH_SHORT).show();
            }
        });


        btntimgv.setOnClickListener(v -> {
            String magv = edttimgv.getText().toString().trim();


            if (magv.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mã giao vien cần tìm!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Tìm sinh viên theo mã
            Cursor cursor = dbHelper.getUserByMaGV(magv);
            if (cursor != null && cursor.moveToFirst()) {
                // Lấy dữ liệu và hiển thị lên form
                String hoten = cursor.getString(cursor.getColumnIndexOrThrow("hoten"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                String cccd = cursor.getString(cursor.getColumnIndexOrThrow("cccd"));

                edtMagv.setText(magv);
                edtHoten.setText(hoten);
                edtEmail.setText(email);
                edtCCCD.setText(cccd);

                cursor.close();
            } else {
                Toast.makeText(this, "Không tìm thấy sinh viên!", Toast.LENGTH_SHORT).show();
            }
        });

        btnResetPassword.setOnClickListener(v -> {
            String magv = edtMagv.getText().toString().trim();

            if (magv.isEmpty()) {
                Toast.makeText(v.getContext(), "Vui lòng nhập mã giảng viên", Toast.LENGTH_SHORT).show();
                return;
            }

            new AlertDialog.Builder(v.getContext())
                    .setTitle("Xác nhận đặt lại mật khẩu")
                    .setMessage("Mật khẩu sẽ được đặt lại thành CCCD. Bạn chắc chắn?")
                    .setPositiveButton("Đồng ý", (dialog, which) -> {
                        boolean success = dbHelper.datLaiMatKhauGV(magv);
                        if (success) {
                            Toast.makeText(v.getContext(), "Đặt lại mật khẩu thành công!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(v.getContext(), "Không tìm thấy hoặc thất bại!", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Huỷ", null)
                    .show();
        });

    }

    private void loadTableGV() {
        List<GiaoVien> giaoVienList = dbHelper.getAllGiaoVien();
        TableLayout tableLayout = findViewById(R.id.tableGV);

        tableLayout.removeViews(1, tableLayout.getChildCount() - 1); // Giữ lại header

        for (GiaoVien gv : giaoVienList) {
            TableRow row = new TableRow(this);

            TextView tvMa = new TextView(this);
            tvMa.setText(gv.getMaGv());
            tvMa.setPadding(8, 8, 8, 8);

            TextView tvTen = new TextView(this);
            tvTen.setText(gv.getHoTen());
            tvTen.setPadding(8, 8, 8, 8);

            TextView tvEmail = new TextView(this);
            tvEmail.setText(gv.getEmail());
            tvEmail.setPadding(8, 8, 8, 8);

            TextView tvCccd = new TextView(this);
            tvCccd.setText(gv.getCccd());
            tvCccd.setPadding(8, 8, 8, 8);

            row.addView(tvMa);
            row.addView(tvTen);
            row.addView(tvEmail);
            row.addView(tvCccd);

            // Xử lý sự kiện khi click vào dòng
            row.setOnClickListener(view -> {
                edtMagv.setText(gv.getMaGv());
                edtHoten.setText(gv.getHoTen());
                edtEmail.setText(gv.getEmail());
                edtCCCD.setText(gv.getCccd());
            });

            tableLayout.addView(row);
        }
    }

    private void setNextMaGV() {
        String newId = dbHelper.getNextMaGV();
        edtMagv.setText(newId);
        edtMagv.setEnabled(false);      // không cho sửa khi THÊM
    }

    private void clearFormGV() {
        edtMagv.setText("");
        edtHoten.setText("");
        edtEmail.setText("");
        edtCCCD.setText("");
    }
}
