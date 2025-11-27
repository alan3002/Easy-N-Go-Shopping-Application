package com.example.easygo.ADAPTER;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.easygo.COMMON.Base64;
import com.example.easygo.COMMON.RequestPojo;
import com.example.easygo.COMMON.Utility;
import com.example.scanandgo.R;


import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartAdapter extends ArrayAdapter<RequestPojo> {

    public interface OnCartItemRemovedListener {
        void onCartItemRemoved(int position);
    }

    private Activity context;
    private List<RequestPojo> package_list;
    private OnCartItemRemovedListener listener;

    public CartAdapter(Activity context, List<RequestPojo> package_list, OnCartItemRemovedListener listener) {
        super(context, R.layout.activity_cart_adapter, package_list);
        this.context = context;
        this.package_list = package_list;
        this.listener = listener;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = context.getLayoutInflater();
        View view = inflater.inflate(R.layout.activity_cart_adapter, null, true);

        // UI Components
        ImageView iv_product_image = view.findViewById(R.id.iv_product_image);
        TextView tv_product_name = view.findViewById(R.id.tv_product_name);
        TextView tv_product_category = view.findViewById(R.id.tv_product_category);
        TextView tv_product_price = view.findViewById(R.id.tv_product_price);
        TextView tv_product_description = view.findViewById(R.id.tv_product_description);
        ImageButton btn_remove_from_cart = view.findViewById(R.id.btn_remove_from_cart);

        // Set Product Details
        tv_product_name.setText(package_list.get(position).getPr_name());
        tv_product_category.setText(package_list.get(position).getPr_category());
        tv_product_price.setText("₹" + package_list.get(position).getPr_price());
        tv_product_description.setText(package_list.get(position).getPr_description());

        try {
            byte[] imageAsBytes = Base64.decode(package_list.get(position).getPr_image().getBytes());
            iv_product_image.setImageBitmap(BitmapFactory.decodeByteArray(imageAsBytes, 0, imageAsBytes.length));
        } catch (IOException e) {
            e.printStackTrace();
        }

        btn_remove_from_cart.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Remove Item")
                    .setMessage("Are you sure you want to remove this item from the cart?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        String cartId = package_list.get(position).getCart_id();
                        deleteCartItem(cartId, position);
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        return view;
    }

    private void deleteCartItem(String cartId, int position) {
        RequestQueue queue = Volley.newRequestQueue(context);

        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, response -> {
            if (response.trim().equals("success")) {
                // Notify listener to update the cart
                listener.onCartItemRemoved(position);
                Toast.makeText(context, "Item removed successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Item removed successfully", Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            Toast.makeText(context, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
        }) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("key", "deleteCartItem"); // API key for server-side recognition
                params.put("cartId", cartId);       // Pass the cart ID to identify the item
                return params;
            }
        };

        // Add the request to the Volley queue
        queue.add(request);
    }

}
