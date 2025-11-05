package com.example.qlsv2.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.qlsv2.DatabaseHelper;
import com.example.qlsv2.MonHoc;

import java.util.List;

public class MonHocAdapter extends ArrayAdapter<MonHoc> {

    public MonHocAdapter(Context context, List<MonHoc> monHocList, DatabaseHelper dbHelper) {
        super(context, 0, monHocList);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        MonHoc mon = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
        }

        TextView text1 = convertView.findViewById(android.R.id.text1);
        TextView text2 = convertView.findViewById(android.R.id.text2);


        text1.setText(mon.getTenmon());
        text2.setText("Mã môn: " + mon.getMamon() + " | Tín chỉ: " + mon.getTinchi());

        return convertView;
    }

}
