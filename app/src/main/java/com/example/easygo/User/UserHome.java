package com.example.easygo.User;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;


import com.example.easygo.COMMON.LoginActivity;
import com.example.scanandgo.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class UserHome extends AppCompatActivity {

    AlertDialog.Builder builder;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_home);

        bottomNavigationView = findViewById(R.id.bottom_navigation_user);

        bottomNavigationView.setOnNavigationItemSelectedListener(
                new BottomNavigationView.OnNavigationItemSelectedListener() {
                    @Override
                    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                        Fragment selectedFragment = null;

                        int itemId = item.getItemId();

                        if (itemId == R.id.action_scenner) {
                            selectedFragment = new ScannerFragment();
                        } else if (itemId == R.id.action_cart) {
                            selectedFragment = new CartFragment();
                        } else if (itemId == R.id.action_history) {
                            selectedFragment = new HistoryFragment();
                        }else if (itemId == R.id.action_feedback) {
                            selectedFragment = new feedback_fragment();
                        }

                        if (selectedFragment != null) {
                            FragmentManager fragmentManager = getSupportFragmentManager();
                            FragmentTransaction transaction = fragmentManager.beginTransaction();
                            transaction.replace(R.id.fragment_container_User, selectedFragment);
                            transaction.commit();
                        }

                        return true;
                    }
                });

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container_User, new ScannerFragment())
                .commit();
    }

    /**
     * Show Logout Confirmation Dialog on Back Press
     */
    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
                .setTitle("Logout Confirmation")
                .setMessage("Do you want to logout and return to the login page?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        Intent intent = new Intent(UserHome.this, LoginActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                })
                .setNegativeButton("No", null)
                .setCancelable(false)
                .show();
    }
}
