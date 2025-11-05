package com.example.qlsv2;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.text.Spanned;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlsv2.adapter.ChatAdapter;
import com.example.qlsv2.model.ChatMsg;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ChatActivity extends AppCompatActivity {
    private final List<ChatMsg> msgs = new ArrayList<>();
    private ChatAdapter adapter;
    private EditText et;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        username = getIntent().getStringExtra("username");

        DatabaseHelper db = new DatabaseHelper(this);
        String hoten = db.getHoTenSVbyUsername(username);

        RecyclerView rv = findViewById(R.id.rvChat);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ChatAdapter(msgs, this::handleLinkClick);
        rv.setAdapter(adapter);

        et = findViewById(R.id.etMessage);
        findViewById(R.id.btnSend).setOnClickListener(v -> send());

        addBot("Xin chào, " + hoten + "! Mình có thể giúp gì cho bạn?");
    }

    private void send() {
        String txt = et.getText().toString().trim();
        if (txt.isEmpty()) return;

        et.setText("");
        addUser(txt);

        String cleanTxt = txt.toLowerCase(Locale.ROOT).replaceAll("[^\\p{L}\\p{Nd}\\s]", "");
        botReply(cleanTxt);
    }


    private void addUser(String m) { add(ChatMsg.USER, m); }

    private void addBot(String m) { add(ChatMsg.BOT, m); }

    private void add(int type, String m) {
        msgs.add(new ChatMsg(type, m));
        adapter.notifyItemInserted(msgs.size() - 1);
        ((RecyclerView) findViewById(R.id.rvChat))
                .scrollToPosition(msgs.size() - 1);
    }

    private static final String INFO =
            "Mọi chi tiết thắc mắc vui lòng liên hệ trực tiếp phòng đào tạo của nhà trường" +
                    "hoặc gọi qua SĐT: 0987654321.";
    private void botReply(String t) {
        new Handler().postDelayed(() -> {
            if (t.contains("ky nay") ||t.contains("mon hoc")|| t.contains("dang ky")) {
                String html = "Bạn có thể đăng ký môn học <a href='dkmh'>tại đây</a>";
                addBot(html);
                addBot(INFO);
            } else if (t.contains("thong tin ca nhan")||t.contains("thong tin")) {
                String html = "Thông tin của bạn <a href='info'>tại đây</a>";
                addBot(html);
                addBot(INFO);
            } else if (t.contains("gpa") || t.contains("tong ket ") || t.contains("xem diem")) {
                String html = "Điểm tổng kết có thể xem <a href='gpa'>tại đây</a>";
                addBot(html);
                addBot(INFO);
            } else if (t.contains("doi mat khau") || t.contains("mat khau")) {
                String html = "Bạn có thể đổi mật khẩu <a href='changepass'>tại đây</a>";
                addBot(html);
                addBot(INFO);
            } else if (t.contains("chao") || t.contains("hello") || t.contains("hi")) {
                addBot("Xin chào! Mình có thể giúp gì cho bạn?");
            } else if (t.contains("cam on")||t.contains("thanks")) {
                addBot("Không có gì, chúc bạn học tốt!");
            } else {
                addBot("Mình chưa hiểu ý bạn, bạn thử hỏi câu khác nhé.");
                addBot(INFO);
            }
        }, 1000);
    }


    private void handleLinkClick(String href) {
        Intent i = null;
        switch (href) {
            case "dkmh":
                i = new Intent(this, DKMHActivity.class);
                break;
            case "info":
                i = new Intent(this, InforSVActivity.class);
                break;
            case "gpa":
                i = new Intent(this, GPAActivity.class);
                break;
            case "changepass":
                i = new Intent(this, DoiMkSvActivity.class);
                break;
            default:
                return;
        }
        if (i != null) {
            i.putExtra("username", getIntent().getStringExtra("username")); // truyền username
            startActivity(i);
        }
    }

}
