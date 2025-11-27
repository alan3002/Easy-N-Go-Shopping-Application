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

public class UserAdapter extends ArrayAdapter<RequestPojo> {


    Activity context;
    List<RequestPojo> package_list;

    public UserAdapter(Activity context, List<RequestPojo> package_list) {

        super(context, R.layout.activity_user_adapter, package_list);
        this.context = context;
        this.package_list = package_list;

    }



    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = context.getLayoutInflater();
        View view = inflater.inflate(R.layout.activity_user_adapter, null, true);

        // UI Components
        TextView tv_user_name = view.findViewById(R.id.tv_user_name);
        TextView tv_user_email = view.findViewById(R.id.tv_user_email);
        TextView tv_user_gender = view.findViewById(R.id.tv_user_gender);
        TextView tv_user_phone = view.findViewById(R.id.tv_user_phone);
        TextView tv_user_status = view.findViewById(R.id.tv_user_status);


        // Set Product Details
        tv_user_name.setText(package_list.get(position).getUser_name());
        tv_user_email.setText(package_list.get(position).getUser_email());
        tv_user_gender.setText(package_list.get(position).getUser_gender());
        tv_user_phone.setText(package_list.get(position).getUser_phone());



        if(package_list.get(position).getUser_status().equals("1"))
        {
            tv_user_status.setText("Active");
        }

        else
        {
            tv_user_status.setText("Blocked");
        }




        return view;
    }
}