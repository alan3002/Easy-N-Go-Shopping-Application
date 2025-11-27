package com.example.easygo.ADAPTER;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import com.example.easygo.COMMON.RequestPojo;
import com.example.scanandgo.R;


import java.util.List;

public class PaymentAdapter extends ArrayAdapter<RequestPojo> {


    Activity context;
    List<RequestPojo> package_list;

    public PaymentAdapter(Activity context, List<RequestPojo> package_list) {
        super(context, R.layout.activity_payment_adapter, package_list);
        this.context = context;
        this.package_list = package_list;

    }




    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = context.getLayoutInflater();
        View view = inflater.inflate(R.layout.activity_payment_adapter, null, true);

        // UI Components
        TextView tv_user_name = view.findViewById(R.id.tv_user_name);
        TextView tv_user_email = view.findViewById(R.id.tv_user_email);

        TextView tv_user_phone = view.findViewById(R.id.tv_user_phone);

     // UI Components
        TextView tv_card_holder_name = view.findViewById(R.id.tv_card_holder_name);
        TextView tv_card_number = view.findViewById(R.id.tv_card_number);

        TextView tv_payment_status = view.findViewById(R.id.tv_payment_status);
        TextView tv_total_amount = view.findViewById(R.id.tv_total_amount);


        // Set Product Details
        tv_user_name.setText(package_list.get(position).getUser_name());
        tv_user_email.setText(package_list.get(position).getUser_email());
        tv_user_phone.setText(package_list.get(position).getUser_phone());


        tv_card_holder_name.setText(package_list.get(position).getUser_name());
        tv_card_number.setText(package_list.get(position).getCardNumber());

        tv_total_amount.setText("₹" +package_list.get(position).getTotalPrice());






        return view;
    }


}