package com.example.qlsv2;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;

public class InforSVActivity extends AppCompatActivity {

    private ImageView imgAvatar;
    private Button   btnSelectImage;
    private TextView tvMasv, tvHoten, tvLop, tvNgaySinh, tvCccd, tvKhoa;

    private DatabaseHelper db;
    private String username;  // mã SV truyền qua Intent

    private final ActivityResultLauncher<Intent> pickImage =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        try {
                            Bitmap bm = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                            imgAvatar.setImageBitmap(bm);
                        } catch (IOException e) {
                            Toast.makeText(this, "Không thể đọc ảnh đã chọn", Toast.LENGTH_SHORT).show();
                        }
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_infor_svactivity);

        mapViews();
        db = new DatabaseHelper(this);

        username = getIntent().getStringExtra("username");

        showThongTin();

        btnSelectImage.setOnClickListener(v -> chooseImage());
    }

    private void showThongTin() {
        SinhVien sv = db.getThongTinSinhVien(username);
        if (sv == null) return;

        tvMasv.setText("Mã SV: "    + sv.getMaSv());
        tvHoten.setText("Họ tên: "  + sv.getHoTen());
        tvLop.setText("Lớp: "       + sv.getMaLop());
        tvNgaySinh.setText("Ngày sinh: " + sv.getNgaySinh());
        tvCccd.setText("CCCD: "     + sv.getCccd());

        String tenKhoa = db.getTenKhoaTheoMaLop(sv.getMaLop());
        tvKhoa.setText("Khoa: " + tenKhoa);
    }

    private void mapViews() {
        imgAvatar      = findViewById(R.id.imgAvatarGV);
        btnSelectImage = findViewById(R.id.btnSelectImage);
        tvMasv         = findViewById(R.id.tvMasv);
        tvHoten        = findViewById(R.id.tvHoten);
        tvLop          = findViewById(R.id.tvLop);
        tvNgaySinh     = findViewById(R.id.tvNgaySinh);
        tvCccd         = findViewById(R.id.tvCccd);
        tvKhoa         = findViewById(R.id.tvKhoa);
    }

    private void chooseImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        pickImage.launch(Intent.createChooser(intent, "Chọn ảnh đại diện"));
    }
}
