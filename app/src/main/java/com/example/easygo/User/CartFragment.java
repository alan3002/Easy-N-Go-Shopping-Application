package com.example.easygo.User;

import static android.content.Context.MODE_PRIVATE;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.easygo.ADAPTER.CartAdapter;
import com.example.easygo.COMMON.RequestPojo;
import com.example.easygo.COMMON.Utility;
import com.example.scanandgo.R;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CartFragment extends Fragment implements CartAdapter.OnCartItemRemovedListener {

    private ListView listView;
    private TextView tvTotalPrice, tvOfferPrice , tv_offer_label;
    private List<RequestPojo> packageList;
    private CartAdapter adapter;
    private Button btnProceedPayment;
    private double offerPercentage = 0.0;
    private String desc = "NO OFFER";
    private boolean isOfferApplied = false; // Track if an offer is applied

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_cart, container, false);

        getOffer();

        // Initialize views
        listView = root.findViewById(R.id.viewProductlistCart);
        tvTotalPrice = root.findViewById(R.id.tv_total_price);
        tvOfferPrice = root.findViewById(R.id.tv_offer_price);
        btnProceedPayment = root.findViewById(R.id.btn_proceed_payment);
        tv_offer_label = root.findViewById(R.id.tv_offer_label);

        // Initialize list and adapter
        packageList = new ArrayList<>();
        adapter = new CartAdapter(requireActivity(), packageList, this);
        listView.setAdapter(adapter);

        // Fetch Cart Data after Offer
        getCart();

        tvOfferPrice.setOnClickListener(v -> {
            if (isOfferApplied) {
                showOfferPopup();
            }
        });

        btnProceedPayment.setOnClickListener(v -> {
            if (packageList == null || packageList.isEmpty()) {
                Toast.makeText(getContext(), "Cart is empty! Add items before proceeding.", Toast.LENGTH_SHORT).show();
            } else {
                proceedToPayment();
         }
});

        return root;
    }

    /**
     * Fetch Offer and Apply Discount
     */
    private void getOffer() {
        RequestQueue queue = Volley.newRequestQueue(requireContext());

        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, response -> {
            if (!response.trim().equals("failed")) {
                Gson gson = new Gson();
                List<RequestPojo> list = Arrays.asList(gson.fromJson(response, RequestPojo[].class));

                // Extract offer details
                RequestPojo requestPOJO = list.get(0);
                String offer = requestPOJO.getUser_name();  // Offer Percentage (e.g., "50.0")
                String Descc = requestPOJO.getUser_id();    // Offer Description

                if (offer.equalsIgnoreCase("NO OFFER") || Descc.equalsIgnoreCase("NO OFFER")) {
                    offerPercentage = 0.0;
                    desc = "NO OFFER";
                    isOfferApplied = false;
                    tv_offer_label.setVisibility(View.GONE);
                } else {
                    try {
                        offerPercentage = Double.parseDouble(offer);
                        desc = Descc;
                        isOfferApplied = true;
                        showOfferPopup();
                    } catch (NumberFormatException e) {
                        offerPercentage = 0.0;
                        desc = "NO OFFER";
                        isOfferApplied = false;
                    }
                }

                // Now recalculate total price after fetching the offer
                calculateTotalPrice();
            } else {
                offerPercentage = 0.0;
                desc = "NO OFFER";
                isOfferApplied = false;
            }
        }, error -> {
            offerPercentage = 0.0;
            desc = "NO OFFER";
            isOfferApplied = false;
        }) {
            @Override
            protected Map<String, String> getParams() {
                SharedPreferences prefs = requireContext().getSharedPreferences("sharedData", MODE_PRIVATE);
                final String reg_id = prefs.getString("reg_id", "No_id");
                Map<String, String> map = new HashMap<>();
                map.put("key", "getOffer");
                return map;
            }
        };

        queue.add(request);
    }

    /**
     * Calculate Total Price from Cart Items with Discount
     */
    public void calculateTotalPrice() {
        if (packageList == null || packageList.isEmpty()) {
            tvTotalPrice.setText("₹0.00");
            tvOfferPrice.setText("- ₹0.00");
            tvOfferPrice.setVisibility(View.GONE);
            return;
        }

        double totalPrice = 0.0;
        for (RequestPojo item : packageList) {
            try {
                String priceText = item.getPr_price().replaceAll("[^0-9.]", "");
                if (!priceText.isEmpty()) {
                    totalPrice += Double.parseDouble(priceText);
                }
            } catch (NumberFormatException e) {
                Toast.makeText(getContext(), "Invalid price format for item: " + item.getPr_name(), Toast.LENGTH_SHORT).show();
            }
        }

        if (!isOfferApplied) {
            // Hide Discount
            tvOfferPrice.setVisibility(View.GONE);
            tvTotalPrice.setText("₹" + String.format("%.2f", totalPrice));
        } else {
            // Calculate Discount
            double discountAmount = (totalPrice * offerPercentage) / 100;
            double finalAmount = totalPrice - discountAmount;

            // Show Discount
            tvOfferPrice.setVisibility(View.VISIBLE);
            tvOfferPrice.setText("- ₹" + String.format("%.2f", discountAmount));
            tvTotalPrice.setText("₹" + String.format("%.2f", finalAmount));
        }
    }

    /**
     * Proceed to Payment with Final Price after Discount
     */
    private void proceedToPayment() {
        SharedPreferences prefs = requireContext().getSharedPreferences("sharedData", MODE_PRIVATE);
        String userId = prefs.getString("reg_id", "No_id");
        String totalPrice = tvTotalPrice.getText().toString().replace("₹", "").trim();

        // Convert Cart List to JSON
        Gson gson = new Gson();
        String cartJson = gson.toJson(packageList);  // Serialize cart items to JSON

        Intent intent = new Intent(getContext(), Payment.class);
        intent.putExtra("user_id", userId);
        intent.putExtra("total_price", totalPrice);
        intent.putExtra("offer", offerPercentage);
        intent.putExtra("cart_items", cartJson); // Passing cart items

        if (isOfferApplied) {
            intent.putExtra("offer_description", desc);
            intent.putExtra("offer_percentage", offerPercentage);
        } else {
            intent.putExtra("offer_description", "NO OFFER");
            intent.putExtra("offer_percentage", 0.0);
        }

        startActivity(intent);
    }



    /**
     * Show Offer Popup (Only if Offer is Applied)
     */
    private void showOfferPopup() {
        if (!isOfferApplied) return;

        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(requireContext());
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_offer_details, null);
        builder.setView(dialogView);

        TextView tvOfferTitle = dialogView.findViewById(R.id.tv_offer_title);
        TextView tvOfferDesc = dialogView.findViewById(R.id.tv_offer_desc);
        TextView tvOfferPercent = dialogView.findViewById(R.id.tv_offer_percentage);
        ImageView ivOfferImage = dialogView.findViewById(R.id.iv_offer_image);
        Button btnClose = dialogView.findViewById(R.id.btn_close_offer);

        tvOfferTitle.setText("Special Offer Applied!");
        tvOfferDesc.setText("You've received a " + desc + " discount.");
        tvOfferPercent.setText("Discount: " + offerPercentage + "%");
        ivOfferImage.setImageResource(R.drawable.gift);

        android.app.AlertDialog alertDialog = builder.create();
        alertDialog.show();

        btnClose.setOnClickListener(v -> alertDialog.dismiss());
    }


    private void getCart() {
        RequestQueue queue = Volley.newRequestQueue(requireContext());

        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, response -> {
            if (!response.trim().equals("failed")) {
                Gson gson = new Gson();
                packageList.clear();
                packageList.addAll(Arrays.asList(gson.fromJson(response, RequestPojo[].class)));
                adapter.notifyDataSetChanged();
                calculateTotalPrice();
            } else {
                Toast.makeText(getContext(), "No Data Found in Cart", Toast.LENGTH_SHORT).show();
                tvTotalPrice.setText("₹0.00");
                tvOfferPrice.setText("- ₹0.00");
            }
        }, error -> {
            Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            tvTotalPrice.setText("₹0.00");
            tvOfferPrice.setText("- ₹0.00");
        }) {
            @Override
            protected Map<String, String> getParams() {
                SharedPreferences prefs = requireContext().getSharedPreferences("sharedData", MODE_PRIVATE);
                final String reg_id = prefs.getString("reg_id", "No_id");
                Map<String, String> map = new HashMap<>();
                map.put("key", "viewProductCart");
                map.put("reg_id", reg_id);
                return map;
            }
        };

        queue.add(request);
    }

    @Override
    public void onCartItemRemoved(int position) {

    }
}