package com.example.easygo.Admin;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.easygo.COMMON.Utility;
import com.example.scanandgo.R;

import java.util.HashMap;
import java.util.Map;

public class AddOffer extends AppCompatActivity {

    private EditText inputOfferDesc, inputOfferPercent;
    private Button btnAddOffer;
    private ImageView ivOfferImagePreview;
    private TextView tvNoOffer;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_offer);

        // Initialize views
        inputOfferDesc = findViewById(R.id.input_offer_desc);
        inputOfferPercent = findViewById(R.id.input_offer_percent);
        btnAddOffer = findViewById(R.id.btn_add_offer);
        ivOfferImagePreview = findViewById(R.id.iv_offer_image_preview);
        tvNoOffer = findViewById(R.id.tv_no_offer);

        // Add offer button click event
        btnAddOffer.setOnClickListener(v -> addOffer());

        // No Offer click event
        tvNoOffer.setOnClickListener(v -> showNoOfferConfirmationDialog());
    }

    /**
     * Show confirmation alert before setting No Offer
     */
    private void showNoOfferConfirmationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Confirm No Offer");
        builder.setMessage("Are you sure you want to remove the offer?");
        builder.setPositiveButton("Yes", (dialog, which) -> removeOffer());
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.show();
    }

    /**
     * Remove the existing offer by calling the server
     */
    private void removeOffer() {
        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, response -> {
            if (response.trim().equals("success")) {
                Toast.makeText(AddOffer.this, "Offer Removed Successfully!", Toast.LENGTH_SHORT).show();
                inputOfferDesc.setText("");
                inputOfferPercent.setText("");
                ivOfferImagePreview.setVisibility(View.GONE);
            } else {
                Toast.makeText(AddOffer.this, "Failed to remove offer", Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            Toast.makeText(AddOffer.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
        }) {
            @Override
            protected Map<String, String> getParams() {
                SharedPreferences prefs = getSharedPreferences("sharedData", MODE_PRIVATE);
                String adminId = prefs.getString("admin_id", "No_id");
                Map<String, String> map = new HashMap<>();
                map.put("key", "removeOffer");
                map.put("offer_desc", "NO OFFER");
                map.put("offer_percent", "NO OFFER");
                return map;
            }
        };

        queue.add(request);
    }

    /**
     * Add an Offer
     */
    private void addOffer() {
        String offerDesc = inputOfferDesc.getText().toString().trim();
        String offerPercent = inputOfferPercent.getText().toString().trim();

        if (offerDesc.isEmpty() || offerPercent.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        RequestQueue queue = Volley.newRequestQueue(this);

        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, response -> {
            if (response.trim().equals("success")) {
                Toast.makeText(AddOffer.this, "Offer Added Successfully!", Toast.LENGTH_SHORT).show();
                inputOfferDesc.setText("");
                inputOfferPercent.setText("");
            } else {
                Toast.makeText(AddOffer.this, "Failed to add offer", Toast.LENGTH_SHORT).show();
            }
        }, error -> {
            Toast.makeText(AddOffer.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
        }) {
            @Override
            protected Map<String, String> getParams() {
                SharedPreferences prefs = getSharedPreferences("sharedData", MODE_PRIVATE);
                String adminId = prefs.getString("admin_id", "No_id");
                Map<String, String> map = new HashMap<>();
                map.put("key", "addOffer");
                map.put("admin_id", adminId);
                map.put("offer_desc", offerDesc);
                map.put("offer_percent", offerPercent);
                return map;
            }
        };

        queue.add(request);
    }
}
