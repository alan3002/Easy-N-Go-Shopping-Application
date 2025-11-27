package com.example.easygo.Admin;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.ListView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.easygo.ADAPTER.UserAdapter;
import com.example.easygo.COMMON.RequestPojo;
import com.example.easygo.COMMON.Utility;

import com.example.scanandgo.R;
import com.google.gson.Gson;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ManageUsers extends AppCompatActivity {


    ListView listView;
    List<RequestPojo> packageList;
    AlertDialog.Builder builder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_users);


        listView = findViewById(R.id.viewUserlist);
        builder = new AlertDialog.Builder(this);



        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // Inflate the custom alert dialog layout
                LayoutInflater inflater = getLayoutInflater();
                View dialogView = inflater.inflate(R.layout.custom_alert_dialog, null);

                // Set up the AlertDialog builder with the custom view
                builder.setView(dialogView);

                // Initialize the alert dialog here
                AlertDialog alert = builder.create();

                // Access buttons and other views in the custom layout
                Button acceptButton = dialogView.findViewById(R.id.btnApprove);
                Button blockButton = dialogView.findViewById(R.id.btnBlock);
                Button cancelButton = dialogView.findViewById(R.id.btnCancel);

                // Set up button actions
                acceptButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String reg_id = packageList.get(position).getUser_id();

                        acceptUser(reg_id);
                        alert.dismiss();
                    }
                });

                blockButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String reg_id = packageList.get(position).getUser_id();

                        blockUser(reg_id);
                        alert.dismiss();
                    }
                });

                cancelButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        alert.dismiss();
                    }
                });

                // Show the dialog
                alert.show();
            }
        });


        getUsers();
    }

    private void blockUser(String regId)
    {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext());
        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (!response.trim().equals("failed")) {

                    Toast.makeText(getApplicationContext(), "Blocked!!!", Toast.LENGTH_SHORT).show();
                    recreate();


                } else {
                    Toast.makeText(getApplicationContext(), "cant accpet now", Toast.LENGTH_SHORT).show();
                }
            }

        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getApplicationContext(), "" + error, Toast.LENGTH_SHORT).show();
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> map = new HashMap<String, String>();
                map.put("key", "blockUser");
                map.put("reg_id", regId);

                return map;
            }

        };
        queue.add(request);
    }

    private void acceptUser(String regId)
    {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext());
        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (!response.trim().equals("failed")) {

                    Toast.makeText(getApplicationContext(), "Accepted!!!", Toast.LENGTH_SHORT).show();
                    recreate();


                } else {
                    Toast.makeText(getApplicationContext(), "cant accpet now", Toast.LENGTH_SHORT).show();
                }
            }

        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(getApplicationContext(), "" + error, Toast.LENGTH_SHORT).show();
            }
        }
        ) {
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> map = new HashMap<String, String>();
                map.put("key", "approveUser");
                map.put("reg_id", regId);

                return map;
            }

        };
        queue.add(request);
    }

    private void getUsers()
    {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext());
        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (!response.trim().equals("failed")) {
                    Gson gson = new Gson();
                    packageList = Arrays.asList(gson.fromJson(response, RequestPojo[].class));
                    UserAdapter adapter = new UserAdapter(ManageUsers.this, packageList);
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
                map.put("key", "getUsers");
                return map;
            }
        };
        queue.add(request);
    }
}