package com.example.easygo.Admin;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.easygo.ADAPTER.ProductAdapter;
import com.example.easygo.COMMON.RequestPojo;
import com.example.easygo.COMMON.Utility;

import com.example.scanandgo.R;
import com.google.gson.Gson;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ViewProduct extends AppCompatActivity {

    ListView listView;
    List<RequestPojo> packageList;
    AlertDialog.Builder builder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_product);

        listView = findViewById(R.id.viewProductlist);
        builder = new AlertDialog.Builder(this);

        getProduct();

        // Handle List Item Clicks
//        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
//            @Override
//            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
//                showOptionsDialog(position);
//            }
//        });
    }

    /**
     * Fetch Product Data from Server
     */
    private void getProduct() {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext());
        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (!response.trim().equals("failed")) {
                    Gson gson = new Gson();
                    packageList = Arrays.asList(gson.fromJson(response, RequestPojo[].class));
                    ProductAdapter adapter = new ProductAdapter(ViewProduct.this, packageList);
                    listView.setAdapter(adapter);
                    registerForContextMenu(listView);
                } else {
                    Toast.makeText(getApplicationContext(), "No Data Found", Toast.LENGTH_SHORT).show();
                }
            }

        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getApplicationContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                SharedPreferences prefs = getApplicationContext().getSharedPreferences("sharedData", MODE_PRIVATE);
                final String reg_id = prefs.getString("reg_id", "No_id");
                final String type = prefs.getString("type", "NO-Type");
                Map<String, String> map = new HashMap<>();
                map.put("key", "viewProduct");
                return map;
            }
        };
        queue.add(request);
    }

    /**
     * Show Dialog with Update and Delete Options
     */
//    private void showOptionsDialog(int position) {
//        AlertDialog.Builder builder = new AlertDialog.Builder(this);
//        builder.setTitle("Choose Action")
//                .setItems(new String[]{"Update", "Delete"}, new DialogInterface.OnClickListener() {
//                    @Override
//                    public void onClick(DialogInterface dialog, int which) {
//                        switch (which) {
//                            case 0:
//                                navigateToUpdatePage(position);
//                                break;
//
//                        }
//                    }
//                })
//                .show();
//    }

//    /**
//     * Navigate to Update Activity
//     */
//    private void navigateToUpdatePage(int position) {
//        Intent intent = new Intent(ViewProduct.this, UpdateProduct.class);
//
//        // Passing product details using Bundle
//        Bundle bundle = new Bundle();
//        bundle.putString("id", packageList.get(position).getPr_id());
//        bundle.putString("name", packageList.get(position).getPr_name());
//        bundle.putString("category", packageList.get(position).getPr_category());
//        bundle.putString("price", packageList.get(position).getPr_price());
//        bundle.putString("description", packageList.get(position).getPr_description());
//        bundle.putString("image", packageList.get(position).getPr_image());
//
//        intent.putExtras(bundle);
//        startActivity(intent);
//    }


}
