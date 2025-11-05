package com.example.qlsv2.model;

public class ChatMsg {
    public static final int USER = 0;
    public static final int BOT = 1;

    public int type;
    public String text;

    public ChatMsg(int type, String text) {
        this.type = type;
        this.text = text;
    }
}
