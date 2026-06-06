package com.aqil.electricitybill;

import android.content.Context;
import android.view.*;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.List;

public class BillAdapter extends ArrayAdapter<String[]> {

    private final Context ctx;
    private final List<String[]> data;

    public BillAdapter(Context context, List<String[]> data) {
        super(context, R.layout.list_item_bill, data);
        this.ctx  = context;
        this.data = data;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(ctx)
                    .inflate(R.layout.list_item_bill, parent, false);
        }
        String[] row = data.get(position);
        // row: [0]=id, [1]=month, [2]=units, [3]=rebate, [4]=totalCharges, [5]=finalCost

        TextView tvMonth     = convertView.findViewById(R.id.tvItemMonth);
        TextView tvFinalCost = convertView.findViewById(R.id.tvItemFinalCost);

        tvMonth.setText("📅 " + row[1]);
        tvFinalCost.setText(String.format("RM %.2f", Double.parseDouble(row[5])));

        return convertView;
    }
}