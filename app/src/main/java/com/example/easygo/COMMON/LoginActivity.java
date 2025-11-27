package com.example.easygo.COMMON;

import androidx.appcompat.app.AppCompatActivity;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.easygo.Admin.AdminHome;

import com.example.easygo.User.UserHome;
import com.example.scanandgo.R;
import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.Map;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout emailLayout, passwordLayout;
    private EditText emailInput, passwordInput;
    private Button loginButton;
    private TextView Userlink_register;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Binding UI Components
        emailLayout = findViewById(R.id.emailLayout);
        passwordLayout = findViewById(R.id.passwordLayout);
        emailInput = findViewById(R.id.input_Lemail);
        passwordInput = findViewById(R.id.input_Lpassword);
        loginButton = findViewById(R.id.user_loginButton);
        Userlink_register = findViewById(R.id.Userlink_register);

        // Handle Registration Link Click
        Userlink_register.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), RegistrationActivity.class));
        });

        // Handle Login Button Click
        loginButton.setOnClickListener(view -> validateAndLogin());
    }

    private void validateAndLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        emailLayout.setError(null);
        passwordLayout.setError(null);

        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError("Valid Email is required");
            return;
        }

        if (password.isEmpty() || password.length() < 5) {
            passwordLayout.setError("Password must be at least 6 characters");
            return;
        }

        proceedWithLogin(email, password);
    }

    private void proceedWithLogin(String email, String password) {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext());
        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (!response.trim().equals("failed")) {

                    String DATA = response;
                    String resArr[] = DATA.trim().split("#");

                    SharedPreferences.Editor editor = getSharedPreferences("sharedData", MODE_PRIVATE).edit();
                    editor.putString("reg_id", "" + resArr[0]);
                    editor.putString("type", "" + resArr[1]);
                    System.out.println(resArr[0]);
                    editor.commit();

                    if (resArr[1].equals("ADMIN")) {
                        startActivity(new Intent(LoginActivity.this, AdminHome.class));
                        Toast.makeText(LoginActivity.this, "Login Success", Toast.LENGTH_SHORT).show();

                    }


                    if (resArr[1].equals("USER")) {
                        startActivity(new Intent(LoginActivity.this, UserHome.class));
                        Toast.makeText(LoginActivity.this, "Login Success", Toast.LENGTH_SHORT).show();

                    }

                } else {
                    Toast.makeText(LoginActivity.this, "Login Failed!!", Toast.LENGTH_SHORT).show();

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
                Map<String, String> map = new HashMap<String, String>();
                map.put("key", "login");
                map.put("email", email);
                map.put("password", password);
                return map;
            }
        };
        queue.add(request);
    }


    @Override
    public void onBackPressed() {
        // Show a confirmation dialog when the back button is pressed
        new AlertDialog.Builder(this)
                .setMessage("Are you sure you want to exit the app?")
                .setCancelable(false)  // Prevent the dialog from being canceled by tapping outside
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        // If the user confirms, close the app
                        finishAffinity();// Close the current activity
                    }
                })
                .setNegativeButton("No", null)  // If the user declines, do nothing
                .show();
    }
}
