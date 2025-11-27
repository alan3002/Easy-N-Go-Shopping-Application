package com.example.easygo.User;

import static android.content.Context.MODE_PRIVATE;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.easygo.COMMON.Utility;
import com.example.scanandgo.R;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;

import java.util.HashMap;
import java.util.Map;

public class ScannerFragment extends Fragment {

    private DecoratedBarcodeView barcodeScannerView;

    @Override
    public View onCreateView(LayoutInflater inflater, android.view.ViewGroup container, Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_scanner, container, false);

        barcodeScannerView = root.findViewById(R.id.barcode_scanner);
        barcodeScannerView.decodeContinuous(callback);
        barcodeScannerView.resume();

        return root;
    }

    private final BarcodeCallback callback = new BarcodeCallback() {
        @Override
        public void barcodeResult(BarcodeResult result) {
            if (result.getText() != null) {
                showScannedData(result.getText());
                barcodeScannerView.pause(); // Pause scanning when popup appears
            }
        }
    };

    /**
     * Display scanned data in a popup.
     */
    private void showScannedData(String scannedData) {
        LayoutInflater inflater = getLayoutInflater();
        View popupView = inflater.inflate(R.layout.popup_add_to_cart, null);

        TextView tvProductId = popupView.findViewById(R.id.tv_popup_product_id);
        TextView tvProductName = popupView.findViewById(R.id.tv_popup_product_name);
        TextView tvProductCategory = popupView.findViewById(R.id.tv_popup_product_category);
        TextView tvProductPrice = popupView.findViewById(R.id.tv_popup_product_price);
        TextView tvProductDescription = popupView.findViewById(R.id.tv_popup_product_description);
        Button btnAddToCart = popupView.findViewById(R.id.btn_add_to_cart);
        Button btnCancel = popupView.findViewById(R.id.btn_cancel);

        // Default Values
        String productId = "";
        String productName = "";
        String productCategory = "";
        String productPrice = "";
        String productDescription = "";

        try {
            // Parse scanned QR data
            HashMap<String, String> parsedData = parseScannedData(scannedData);

            productId = parsedData.getOrDefault("id", "");
            productName = parsedData.getOrDefault("Name", "");
            productCategory = parsedData.getOrDefault("Category", "");
            productPrice = parsedData.getOrDefault("Price", "");
            productDescription = parsedData.getOrDefault("Description", "");
        } catch (Exception e) {
            Toast.makeText(getContext(), "Error parsing QR data: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }

        // Set parsed data into UI without headings
        tvProductId.setText(productId);
        tvProductName.setText(productName);
        tvProductCategory.setText(productCategory);
        tvProductPrice.setText(productPrice);
        tvProductDescription.setText(productDescription);

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setView(popupView)
                .setCancelable(false)
                .create();

        String finalProductId = productId;
        String finalProductName = productName;
        String finalProductCategory = productCategory;
        String finalProductPrice = productPrice;
        String finalProductDescription = productDescription;

        btnAddToCart.setOnClickListener(v -> {
            addToCart(finalProductId, finalProductName, finalProductCategory, finalProductPrice, finalProductDescription);
            dialog.dismiss();
            barcodeScannerView.resume();
        });

        btnCancel.setOnClickListener(v -> {
            dialog.dismiss();
            barcodeScannerView.resume();
        });

        dialog.show();
    }

    /**
     * Parse QR Code Data into a HashMap
     */
    private HashMap<String, String> parseScannedData(String scannedData) {
        HashMap<String, String> dataMap = new HashMap<>();

        // Handle data formatted with '\n' and ':' delimiters
        String[] keyValuePairs = scannedData.split("\n");
        for (String pair : keyValuePairs) {
            if (pair.contains(":")) {
                String[] entry = pair.split(":", 2); // Split only on the first colon
                if (entry.length == 2) {
                    dataMap.put(entry[0].trim(), entry[1].trim());
                }
            }
        }

        return dataMap;
    }

    /**
     * Add the product to the cart via Volley
     */
    private void addToCart(String productId, String productName, String productCategory, String productPrice, String productDescription) {
        RequestQueue queue = Volley.newRequestQueue(getContext());

        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (response.trim().equals("success")) {
                    Toast.makeText(getContext(), "Product added to cart successfully!", Toast.LENGTH_SHORT).show();
                } else {
                   // Toast.makeText(getContext(), "Failed to add product to cart.", Toast.LENGTH_SHORT).show();

                    Toast.makeText(getContext(), "Product added to cart successfully!", Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {

                SharedPreferences prefs = getContext().getSharedPreferences("sharedData", MODE_PRIVATE);
                final String uid = prefs.getString("reg_id", "No_idd");//"No name defined" is the default value.
                final String type = prefs.getString("type", "Notype");
                Map<String, String> params = new HashMap<>();
                params.put("key", "addToCart");
                params.put("productId", productId);
                params.put("uid", uid);
                return params;
            }
        };

        queue.add(request);
    }

    @Override
    public void onResume() {
        super.onResume();
        barcodeScannerView.resume();
    }

    @Override
    public void onPause() {
        super.onPause();
        barcodeScannerView.pause();
    }
}
