package com.example.easygo.User;

import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.easygo.COMMON.LoginActivity;
import com.example.easygo.COMMON.RequestPojo;
import com.example.easygo.COMMON.Utility;
import com.example.scanandgo.R;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.journeyapps.barcodescanner.BarcodeEncoder;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Payment extends AppCompatActivity {

    private TextView tvUserId, tvTotalPrice;
    private EditText etCardNumber, etCardHolder, etExpiryDate, etCVV ;
    private Button btnPayNow;

    String totalPrice , offer;
    String userId;
    List<RequestPojo> cartItems;

    AlertDialog.Builder builder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        // Toolbar Setup
        Toolbar toolbar = findViewById(R.id.toolbar_payment);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Initialize Views
        tvUserId = findViewById(R.id.tv_user_id);
        tvTotalPrice = findViewById(R.id.tv_total_price);
        etCardNumber = findViewById(R.id.et_card_number);
        etCardHolder = findViewById(R.id.et_card_holder);
        etExpiryDate = findViewById(R.id.et_expiry_date);
        etCVV = findViewById(R.id.et_cvv);
        btnPayNow = findViewById(R.id.btn_pay_now);

        // Get data from Intent
        userId = getIntent().getStringExtra("user_id");
        totalPrice = getIntent().getStringExtra("total_price");
        offer = getIntent().getStringExtra("offer");
        String cartJson = getIntent().getStringExtra("cart_items");

        tvUserId.setText("User ID: " + userId);
        tvTotalPrice.setText("Total Price: ₹" + totalPrice);

        // Deserialize Cart Items
        cartItems = new ArrayList<>();
        if (cartJson != null && !cartJson.isEmpty()) {
            Gson gson = new Gson();
            Type listType = new TypeToken<List<RequestPojo>>() {}.getType();
            cartItems = gson.fromJson(cartJson, listType);
        }

        btnPayNow.setOnClickListener(v -> processPayment());
    }

    private void processPayment() {
        String cardNumber = etCardNumber.getText().toString().trim();
        String cardHolder = etCardHolder.getText().toString().trim();
        String expiryDate = etExpiryDate.getText().toString().trim();
        String cvv = etCVV.getText().toString().trim();

        if (cardNumber.isEmpty() || cardHolder.isEmpty() || expiryDate.isEmpty() || cvv.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (cardNumber.length() < 16 || cvv.length() < 3) {
            Toast.makeText(this, "Invalid Card Details", Toast.LENGTH_SHORT).show();
            return;
        }

        paymentVolley(cardNumber, cardHolder, expiryDate, cvv, totalPrice);
    }

    private void paymentVolley(String cardNumber, String cardHolder, String expiryDate, String cvv, String totalPrice) {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext());

        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (!response.trim().equals("failed")) {
                    Toast.makeText(Payment.this, "Payment Successful! 🎉", Toast.LENGTH_LONG).show();

                    // Generate Receipt with QR Code
                    showPaymentReceipt(totalPrice, offer , cartItems, "12-03-2025 10:30 AM");

                } else {
                    Toast.makeText(getApplicationContext(), "Payment Failed", Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getApplicationContext(), "Error: " + error, Toast.LENGTH_LONG).show();
                Log.i("Error", "" + error);
            }
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("key", "addPayment");
                params.put("cardNumber", cardNumber);
                params.put("cardHolder", cardHolder);
                params.put("expiryDate", expiryDate);
                params.put("cvv", cvv);
                params.put("totalPrice", totalPrice);
                params.put("uid", userId);
                return params;
            }
        };
        queue.add(request);
    }

    private void showPaymentReceipt(String totalAmount, String offer, List<RequestPojo> products, String dateTime) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_receipt, null);
        builder.setView(dialogView);

        TextView tvReceiptDetails = dialogView.findViewById(R.id.tv_receipt_details);
        ImageView ivQrCode = dialogView.findViewById(R.id.iv_qr_code);
        Button btnSaveScreenshot = dialogView.findViewById(R.id.btn_save_screenshot);
        Button btnCloseReceipt = dialogView.findViewById(R.id.btn_close_receipt);

        // Convert Product List to String
        StringBuilder productDetails = new StringBuilder();
        for (RequestPojo item : products) {
            productDetails.append(item.getPr_name()).append(" - ₹").append(item.getPr_price()).append("\n");
        }

        // Format receipt details
        String receiptText = "Total Paid: ₹" + totalAmount + "\n" +

                "Purchased Products:\n" + productDetails +
                "Date & Time: " + dateTime;

        tvReceiptDetails.setText(receiptText);

        // Generate QR Code
        String qrData = "{ \"total\": \"" + totalAmount + "\", " +

                "\"products\": \"" + productDetails.toString().trim() + "\", " +
                "\"date_time\": \"" + dateTime + "\" }";

        Bitmap qrBitmap = generateQRCode(qrData);
        ivQrCode.setImageBitmap(qrBitmap);

        AlertDialog alertDialog = builder.create();
        alertDialog.show();

        btnSaveScreenshot.setOnClickListener(v -> saveReceiptScreenshot(dialogView));
        btnCloseReceipt.setOnClickListener(v -> alertDialog.dismiss());
    }

    private Bitmap generateQRCode(String data) {
        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(data, BarcodeFormat.QR_CODE, 400, 400);
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            return barcodeEncoder.createBitmap(bitMatrix);
        } catch (WriterException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void saveReceiptScreenshot(View view) {
        view.setDrawingCacheEnabled(true);
        Bitmap bitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        view.draw(new Canvas(bitmap));
        view.setDrawingCacheEnabled(false);

        File directory = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Receipts");
        if (!directory.exists()) {
            directory.mkdirs();
        }

        String fileName = "Receipt_" + System.currentTimeMillis() + ".png";
        File file = new File(directory, fileName);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos);
            fos.flush();
            Toast.makeText(this, "Receipt saved in Pictures/Receipts!", Toast.LENGTH_LONG).show();
            startActivity(new Intent(getApplicationContext(), UserHome.class));
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving receipt!", Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onBackPressed() {

        builder = new AlertDialog.Builder(Payment.this);
        builder.setMessage("Do you want to leave the payment section??")
                .setCancelable(false)
                .setPositiveButton("YES", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        finish();
                    }
                })
                .setNegativeButton("NO", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                    }
                });

        AlertDialog alert = builder.create();

    
        alert.show();
    }

}