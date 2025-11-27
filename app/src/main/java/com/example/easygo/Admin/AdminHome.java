package com.example.easygo.Admin;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.example.easygo.COMMON.LoginActivity;
import com.example.scanandgo.R;


public class AdminHome extends AppCompatActivity {


    Button btn_add_product,btn_view_products, btn_manage_users , Logout , btn_payment , btn_manage_feedback , btn_offer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);


        btn_add_product= findViewById(R.id.btn_add_product);
        btn_view_products= findViewById(R.id.btn_view_products);
        btn_manage_users= findViewById(R.id.btn_manage_users);
        Logout= findViewById(R.id.btn_logout);
        btn_payment= findViewById(R.id.btn_payment);
        btn_manage_feedback= findViewById(R.id.btn_manage_feedback);
        btn_offer= findViewById(R.id.btn_offer);



        btn_add_product.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getApplicationContext(), AddProduct.class));
            }
        });
        btn_view_products.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getApplicationContext(), ViewProduct.class));
            }
        });
        btn_manage_users.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getApplicationContext(), ManageUsers.class));
            }
        });
        Logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getApplicationContext(), LoginActivity.class));
            }
        });

        btn_payment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getApplicationContext(), PaymentAdmin.class));
            }
        });
        btn_manage_feedback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getApplicationContext(), feedbackAdmin.class));
            }
        });
        btn_offer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(getApplicationContext(), AddOffer.class));
            }
        });

    }


    @Override
    public void onBackPressed() {
        Toast.makeText(getApplicationContext(), "Please Logout", Toast.LENGTH_SHORT).show();
    }
}