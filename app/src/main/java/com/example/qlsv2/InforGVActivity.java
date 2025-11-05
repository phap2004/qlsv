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

public class InforGVActivity extends AppCompatActivity {

    private ImageView imgAvatar;
    private Button    btnSelectImage;
    private TextView  tvMagv, tvHoten, tvEmail, tvCccd;

    private DatabaseHelper db;
    private String username;   // mã GV truyền qua Intent

    private final ActivityResultLauncher<Intent> pickImage =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(), result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            Uri uri = result.getData().getData();
                            if (uri != null) {
                                try {
                                    Bitmap bm = MediaStore.Images.Media.getBitmap(getContentResolver(), uri);
                                    imgAvatar.setImageBitmap(bm);   // hiển thị ảnh
                                    // TODO: Lưu avatar vào DB hoặc bộ nhớ tùy yêu cầu của bạn
                                } catch (IOException e) {
                                    Toast.makeText(this, "Không thể đọc ảnh đã chọn", Toast.LENGTH_SHORT).show();
                                }
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_infor_gvactivity);

        mapViews();
        db = new DatabaseHelper(this);


        username = getIntent().getStringExtra("magv");

        showThongTin();

        btnSelectImage.setOnClickListener(v -> chooseImage());
    }

    private void showThongTin() {
        GiaoVien gv = db.getThongTinGiaoVien(username);
        if (gv == null) return;

        tvMagv.setText("Mã GV: " + gv.getMaGv());
        tvHoten.setText("Họ tên: " + gv.getHoTen());
        tvEmail.setText("Email: " + gv.getEmail());
        tvCccd.setText("CCCD: " + gv.getCccd());
    }

    private void mapViews() {
        imgAvatar     = findViewById(R.id.imgAvatarGV);
        btnSelectImage= findViewById(R.id.btnSelectImage);
        tvMagv        = findViewById(R.id.tvMagv);
        tvHoten       = findViewById(R.id.tvHoten);
        tvEmail       = findViewById(R.id.tvEmail);
        tvCccd        = findViewById(R.id.tvCccd);
    }

    private void chooseImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        pickImage.launch(Intent.createChooser(intent, "Chọn ảnh đại diện"));
    }
}
