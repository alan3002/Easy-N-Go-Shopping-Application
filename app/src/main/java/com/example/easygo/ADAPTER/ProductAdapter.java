package com.example.easygo.ADAPTER;

import android.app.Activity;
import android.graphics.BitmapFactory;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.example.easygo.COMMON.Base64;
import com.example.easygo.COMMON.RequestPojo;
import com.example.scanandgo.R;


import java.io.IOException;
import java.util.List;

public class ProductAdapter extends ArrayAdapter<RequestPojo> {


    Activity context;
    List<RequestPojo> package_list;
    String base , qr;


    public ProductAdapter(Activity context, List<RequestPojo> package_list) {
        super(context, R.layout.activity_product_adapter, package_list);
        this.context = context;
        this.package_list = package_list;
    }



    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {

        LayoutInflater inflater = context.getLayoutInflater();
        View view = inflater.inflate(R.layout.activity_product_adapter, null, true);

        ImageView iv_product_image = view.findViewById(R.id.iv_product_image);
        ImageView iv_qr_code = view.findViewById(R.id.iv_qr_code);
        TextView tv_product_name = view.findViewById(R.id.tv_product_name);
        TextView Category = view.findViewById(R.id.tv_product_category);
        TextView tv_product_price = view.findViewById(R.id.tv_product_price);
        TextView tv_product_description = view.findViewById(R.id.tv_product_description);



            base = package_list.get(position).getPr_image();
            qr = package_list.get(position).getPr_qr_code();
        tv_product_name.setText(package_list.get(position).getPr_name());
        Category.setText(package_list.get(position).getPr_category());
        tv_product_price.setText(  package_list.get(position).getPr_price());
        tv_product_description.setText(package_list.get(position).getPr_description());





        try {
            byte[] imageAsBytes = Base64.decode(base.getBytes());
            iv_product_image.setImageBitmap(BitmapFactory.decodeByteArray(imageAsBytes, 0, imageAsBytes.length));
        } catch (IOException e) {
            e.printStackTrace();
        }


        try {
            byte[] imageAsBytes = Base64.decode(qr.getBytes());
            iv_qr_code.setImageBitmap(BitmapFactory.decodeByteArray(imageAsBytes, 0, imageAsBytes.length));
        } catch (IOException e) {
            e.printStackTrace();
        }






        return view;
    }

}