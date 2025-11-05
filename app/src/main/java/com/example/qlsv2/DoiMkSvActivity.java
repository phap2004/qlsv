package com.example.qlsv2;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class DoiMkSvActivity extends AppCompatActivity {

    private EditText edtOldPassword, edtNewPassword;
    private Button btnXacNhan;
    private DatabaseHelper dbHelper;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_doi_mk_sv);

        edtOldPassword = findViewById(R.id.edtOldPassword);
        edtNewPassword = findViewById(R.id.edtNewPassword);
        btnXacNhan     = findViewById(R.id.btnXacNhanDoiMK);

        dbHelper = new DatabaseHelper(this);
        username = getIntent().getStringExtra("username");

        btnXacNhan.setOnClickListener(v -> doiMatKhau());
    }

    private void doiMatKhau() {
        String oldPass = edtOldPassword.getText().toString();
        String newPass = edtNewPassword.getText().toString();

        String role = dbHelper.checkLogin(username, oldPass);
        if (role == null || !role.equals("student")) {
            Toast.makeText(this, "Sai mật khẩu cũ!", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean ok = dbHelper.doiMatKhau(username, newPass);
        Toast.makeText(this,
                ok ? "Đổi mật khẩu thành công!" : "Đổi mật khẩu thất bại!",
                Toast.LENGTH_SHORT).show();
        if (ok) finish();
    }
}
