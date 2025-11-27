package com.example.easygo.Admin;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.easygo.COMMON.Utility;

import com.example.scanandgo.R;
import com.google.android.material.textfield.TextInputLayout;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

public class AddProduct extends AppCompatActivity {

    // UI Components
    private TextInputLayout productNameLayout, productCategoryLayout, productPriceLayout, productDescriptionLayout;
    private EditText productNameInput, productCategoryInput, productPriceInput, productDescriptionInput;
    private Button uploadImageButton, addProductButton;
    private ImageView iv_product_image_preview;

    Uri imageUri;
    public static final int PICK_IMAGE = 1;
    public static final int PICK_Camera_IMAGE = 2;
    private Bitmap bitmap;
    String bal = "null";
    String qrCodeData = "";

//    String qrView="";
    String UpdatedQr="";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_product);

        // Binding UI components
        productNameInput = findViewById(R.id.input_product_name);
        productCategoryInput = findViewById(R.id.input_product_category);
        productPriceInput = findViewById(R.id.input_product_price);
        productDescriptionInput = findViewById(R.id.input_product_description);
        iv_product_image_preview = findViewById(R.id.iv_product_image_preview);
        uploadImageButton = findViewById(R.id.property_gal);
        addProductButton = findViewById(R.id.btn_add_product);

        // Upload Image Click Listener
        uploadImageButton.setOnClickListener(v -> {
            try {
                Intent gintent = new Intent();
                gintent.setType("image/*");
                gintent.setAction(Intent.ACTION_GET_CONTENT);
                startActivityForResult(Intent.createChooser(gintent, "Select Picture"), PICK_IMAGE);
            } catch (Exception e) {
                Toast.makeText(getApplicationContext(), e.getMessage(), Toast.LENGTH_LONG).show();
                Log.e(e.getClass().getName(), e.getMessage(), e);
            }
        });

        // Add Product Click Listener
        addProductButton.setOnClickListener(v -> validateAndAddProduct());


    }

    // Validate Fields and Add Product
    private void validateAndAddProduct() {
        String productName = productNameInput.getText().toString().trim();
        String productCategory = productCategoryInput.getText().toString().trim();
        String productPrice = productPriceInput.getText().toString().trim();
        String productDescription = productDescriptionInput.getText().toString().trim();

        // Reset Errors
        resetErrors();

        if (productName.isEmpty()) {
            productNameInput.setError("Product Name is required");
            return;
        }
        if (productCategory.isEmpty()) {
            productCategoryInput.setError("Product Category is required");
            return;
        }
        if (productPrice.isEmpty()) {
            productPriceInput.setError("Product Price is required");
            return;
        }
        if (productDescription.isEmpty()) {
            productDescriptionInput.setError("Product Description is required");
            return;
        }
        if (bitmap == null) {
            Toast.makeText(this, "Please upload a product image", Toast.LENGTH_SHORT).show();
            return;
        }

//         //Generate QR CODE
//        qrCodeData = "Name: " + productName + "\nCategory: " + productCategory + "\nPrice: " + productPrice + "\nDescription: " + productDescription;
//        generateQr(qrCodeData);
//

        // All validations passed
        proceedWithAddProduct(productName, productCategory, productPrice, productDescription, bal);
    }





    // Reset Input Errors
    private void resetErrors() {
        productNameInput.setError(null);
        productCategoryInput.setError(null);
        productPriceInput.setError(null);
        productDescriptionInput.setError(null);
    }

    // Proceed with adding product using Volley
    private void proceedWithAddProduct(String name, String category, String price, String description, String image) {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext());

        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (!response.trim().equals("failed")) {

                    Toast.makeText(getApplicationContext(), " Product Added Success", Toast.LENGTH_SHORT).show();

                   getproductId(name,category,price,description,image);



                } else {
                    Toast.makeText(getApplicationContext(), " Failed", Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Toast.makeText(getApplicationContext(), "my error :" + error, Toast.LENGTH_LONG).show();
                Log.i("My error", "" + error);
            }
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {


                SharedPreferences prefs = getApplicationContext().getSharedPreferences("sharedData", MODE_PRIVATE);
                final String uid = prefs.getString("reg_id", "No_idd");//"No name defined" is the default value.
                final String type = prefs.getString("type", "Notype");
                Map<String, String> params = new HashMap<>();


                params.put("key", "addProduct");

               params.put("name", name);
               params.put("category", category);
               params.put("price", price);
               params.put("description", description);
               params.put("image", image);
               //params.put("qrView", qrView);

                return params;
            }
        };
        queue.add(request);
    }

    private void getproductId(String name, String category, String price, String description, String image)
    {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext());

        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (!response.trim().equals("failed")) {


                    String productId = response;



                    // Toast.makeText(getApplicationContext(), " Product Added Success", Toast.LENGTH_SHORT).show();
                    qrCodeData = "Name: " + name + "\nCategory: " + category + "\nPrice: " + price + "\nDescription: " + description + "\nid: " +productId.trim();

                    System.out.println(qrCodeData);
                    generateQr(qrCodeData , productId.trim());

                  // setQrCode(productId);


                } else {
                    Toast.makeText(getApplicationContext(), " Failed", Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Toast.makeText(getApplicationContext(), "my error :" + error, Toast.LENGTH_LONG).show();
                Log.i("My error", "" + error);
            }
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {


                SharedPreferences prefs = getApplicationContext().getSharedPreferences("sharedData", MODE_PRIVATE);
                final String uid = prefs.getString("reg_id", "No_idd");//"No name defined" is the default value.
                final String type = prefs.getString("type", "Notype");
                Map<String, String> params = new HashMap<>();


                params.put("key", "getProductId");


                return params;
            }
        };
        queue.add(request);
    }



    private void generateQr(String qrCodeData, String productId) {


        QRCodeWriter writer = new QRCodeWriter();

        try {
            BitMatrix bitMatrix = writer.encode(qrCodeData.toString(), BarcodeFormat.QR_CODE, 512, 512);
            int width = bitMatrix.getWidth();
            int height = bitMatrix.getHeight();
            Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565);
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    bmp.setPixel(x, y, bitMatrix.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }


            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 100, baos); // bm is the bitmap object
            byte[] b = baos.toByteArray();
           String  qrView = android.util.Base64.encodeToString(b, android.util.Base64.DEFAULT);
            System.out.println("Bar_QRCode :" + bal);
            setQrCode(qrView, productId);





        } catch (WriterException e) {
            e.printStackTrace();
        }


    }

    private void setQrCode(String qr ,String productId)
    {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext());

        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (!response.trim().equals("failed")) {

                    //Toast.makeText(getApplicationContext(), " Product Added Success", Toast.LENGTH_SHORT).show();

                    iv_product_image_preview.setImageBitmap(null);
                    productNameInput.setText("");
                    productCategoryInput.setText("");
                    productPriceInput.setText("");
                    productDescriptionInput.setText("");



                } else {
                    Toast.makeText(getApplicationContext(), " Failed", Toast.LENGTH_SHORT).show();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {

                Toast.makeText(getApplicationContext(), "my error :" + error, Toast.LENGTH_LONG).show();
                Log.i("My error", "" + error);
            }
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {


                SharedPreferences prefs = getApplicationContext().getSharedPreferences("sharedData", MODE_PRIVATE);
                final String uid = prefs.getString("reg_id", "No_idd");//"No name defined" is the default value.
                final String type = prefs.getString("type", "Notype");
                Map<String, String> params = new HashMap<>();


                params.put("key", "addQr");

                params.put("qrView", qr);
                params.put("productId", productId);

                return params;
            }
        };
        queue.add(request);
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        Uri selectedImageUri = null;
        String filePath = null;

        if (resultCode == RESULT_OK) {
            switch (requestCode) {
                case PICK_IMAGE:
                    selectedImageUri = data.getData();
                    break;
                case PICK_Camera_IMAGE:
                    selectedImageUri = imageUri;
                    break;
            }

            if (selectedImageUri != null) {
                try {
                    String filemanagerstring = selectedImageUri.getPath();
                    String selectedImagePath = getPath(selectedImageUri);

                    if (selectedImagePath != null) {
                        filePath = selectedImagePath;
                    } else if (filemanagerstring != null) {
                        filePath = filemanagerstring;
                    } else {
                        Toast.makeText(getApplicationContext(), "Unknown path", Toast.LENGTH_LONG).show();
                    }

                    if (filePath != null) {
                        decodeFile(filePath);
                    } else {
                        bitmap = null;
                    }
                } catch (Exception e) {
                    Toast.makeText(getApplicationContext(), "Internal error", Toast.LENGTH_LONG).show();
                    Log.e(e.getClass().getName(), e.getMessage(), e);
                }
            }
        }
    }

    public void decodeFile(String filePath) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(filePath, o);

        final int REQUIRED_SIZE = 1024;
        int width_tmp = o.outWidth, height_tmp = o.outHeight;
        int scale = 1;
        while (width_tmp > REQUIRED_SIZE || height_tmp > REQUIRED_SIZE) {
            width_tmp /= 2;
            height_tmp /= 2;
            scale *= 2;
        }

        BitmapFactory.Options o2 = new BitmapFactory.Options();
        o2.inSampleSize = scale;
        bitmap = BitmapFactory.decodeFile(filePath, o2);
        iv_product_image_preview.setVisibility(View.VISIBLE);
        iv_product_image_preview.setImageBitmap(bitmap);

        ByteArrayOutputStream bao = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, bao);
        byte[] ba = bao.toByteArray();
        bal = android.util.Base64.encodeToString(ba, android.util.Base64.DEFAULT);
    }

    public String getPath(Uri uri) {
        String[] projection = {MediaStore.Images.Media.DATA};
        Cursor cursor = getContentResolver().query(uri, projection, null, null, null);
        cursor.moveToFirst();
        return cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA));
    }
}
