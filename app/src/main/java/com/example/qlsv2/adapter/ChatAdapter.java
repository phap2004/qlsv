package com.example.qlsv2.adapter;

import android.text.Html;
import android.text.method.LinkMovementMethod;
import android.text.Spanned;
import android.text.style.ClickableSpan;
import android.text.SpannableString;
import android.text.SpannedString;
import android.text.Spannable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.text.style.URLSpan;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.qlsv2.model.ChatMsg;
import com.example.qlsv2.R;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ChatViewHolder> {

    public interface OnLinkClickListener {
        void onLinkClick(String href);
    }

    private final List<ChatMsg> messages;
    private final OnLinkClickListener linkClickListener;

    public ChatAdapter(List<ChatMsg> messages, OnLinkClickListener listener) {
        this.messages = messages;
        this.linkClickListener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).type;
    }

    @NonNull
    @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = (viewType == ChatMsg.USER)
                ? R.layout.item_message_user
                : R.layout.item_message_bot;
        View v = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new ChatViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        ChatMsg msg = messages.get(position);
        if (msg.text.contains("<a")) {
            Spanned spanned = Html.fromHtml(msg.text);
            SpannableString spannable = new SpannableString(spanned);
            URLSpan[] urls = spannable.getSpans(0, spannable.length(), URLSpan.class);
            for (URLSpan urlSpan : urls) {
                int start = spannable.getSpanStart(urlSpan);
                int end = spannable.getSpanEnd(urlSpan);
                spannable.removeSpan(urlSpan);
                spannable.setSpan(new ClickableSpan() {
                    @Override
                    public void onClick(@NonNull View widget) {
                        linkClickListener.onLinkClick(urlSpan.getURL());
                    }
                }, start, end, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            holder.tvMsg.setText(spannable);
            holder.tvMsg.setMovementMethod(LinkMovementMethod.getInstance());
        } else {
            holder.tvMsg.setText(msg.text);
            holder.tvMsg.setMovementMethod(null);
        }
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        final TextView tvMsg;
        ChatViewHolder(View v) {
            super(v);
            tvMsg = v.findViewById(R.id.tvMsg);
        }
    }
}
