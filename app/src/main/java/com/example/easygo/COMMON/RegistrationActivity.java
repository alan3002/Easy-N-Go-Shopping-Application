package com.example.easygo.COMMON;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import com.example.scanandgo.R;
import com.google.android.material.textfield.TextInputLayout;

import java.util.HashMap;
import java.util.Map;

public class RegistrationActivity extends AppCompatActivity {

    // Global Variables Declaration
    private TextInputLayout nameLayout, emailLayout, phoneLayout, passwordLayout, confirmPasswordLayout;
    private EditText nameInput, emailInput, phoneInput, passwordInput, confirmPasswordInput;
    private RadioGroup genderGroup;
    private RadioButton selectedGender;
    private CheckBox termsCheckBox;
    private Button registerButton;
    private TextView loginLink;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registration);

        // Binding UI Components
        nameLayout = findViewById(R.id.input_name_layout);
        emailLayout = findViewById(R.id.input_email_layout);
        phoneLayout = findViewById(R.id.input_phone_layout);
        passwordLayout = findViewById(R.id.input_password_layout);
        confirmPasswordLayout = findViewById(R.id.input_confirm_password_layout);

        nameInput = findViewById(R.id.input_name);
        emailInput = findViewById(R.id.input_email);
        phoneInput = findViewById(R.id.input_phone);
        passwordInput = findViewById(R.id.input_password);
        confirmPasswordInput = findViewById(R.id.input_confirm_password);

        genderGroup = findViewById(R.id.gender_group);
        termsCheckBox = findViewById(R.id.checkbox_terms);

        registerButton = findViewById(R.id.register_button);
        loginLink = findViewById(R.id.login_link);

        // Register Button Click Listener
        registerButton.setOnClickListener(v -> validateAndRegister());




        // Login Link Click Listener
        loginLink.setOnClickListener(v -> {
            Intent intent = new Intent(RegistrationActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    /**
     * Validate User Input and Proceed with Registration
     */
    private void validateAndRegister() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();
        String confirmPassword = confirmPasswordInput.getText().toString().trim();
        int selectedGenderId = genderGroup.getCheckedRadioButtonId();

        // Reset Errors
        nameLayout.setError(null);
        emailLayout.setError(null);
        phoneLayout.setError(null);
        passwordLayout.setError(null);
        confirmPasswordLayout.setError(null);

        // Validation Logic
        if (name.isEmpty()) {
            nameLayout.setError("Full Name is required");
            return;
        }

        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError("Valid Email is required");
            return;
        }

        if (phone.isEmpty() || phone.length() < 10) {
            phoneLayout.setError("Valid Phone Number is required");
            return;
        }

        if (selectedGenderId == -1) {
            Toast.makeText(this, "Please select a Gender", Toast.LENGTH_SHORT).show();
            return;
        } else {
            selectedGender = findViewById(selectedGenderId);
        }

        if (password.isEmpty() || password.length() < 6) {
            passwordLayout.setError("Password must be at least 6 characters");
            return;
        }

        if (!password.equals(confirmPassword)) {
            confirmPasswordLayout.setError("Passwords do not match");
            return;
        }

        if (!termsCheckBox.isChecked()) {
            Toast.makeText(this, "Please accept Terms and Conditions", Toast.LENGTH_SHORT).show();
            return;
        }

        // All validations passed
        proceedWithRegistration(name, email, phone, selectedGender.getText().toString(), password);
    }

    /**
     * Proceed with Registration via Backend API
     */
    private void proceedWithRegistration(String name, String email, String phone, String gender, String password) {
        RequestQueue queue = Volley.newRequestQueue(getApplicationContext());

        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                if (response.trim().equals("Already Exist")) {

                    Toast.makeText(getApplicationContext(), " Already Exists", Toast.LENGTH_SHORT).show();

                } else if (!response.trim().equals("failed")) {

                    Toast.makeText(getApplicationContext(), "Success ..!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(getApplicationContext(), LoginActivity.class);
                    startActivity(intent);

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

                Map<String, String> map = new HashMap<String, String>();
                map.put("key", "userRegister");
                map.put("name", name);
                map.put("email", email);
                map.put("phone", phone);
                map.put("gender", gender);
                map.put("password", password);
                return map;
            }
        };
        queue.add(request);
    }





}
