package com.example.easygo.User;

import static android.content.Context.MODE_PRIVATE;

import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.easygo.COMMON.Utility;
import com.example.scanandgo.R;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.Map;

public class feedback_fragment extends Fragment {

    private RatingBar ratingBar;
    private EditText etReview;
    private Button btnSubmitReview;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_feedback_fragment, container, false);

        // Initialize Views
        ratingBar = root.findViewById(R.id.rating_bar);
        etReview = root.findViewById(R.id.et_review);
        btnSubmitReview = root.findViewById(R.id.btn_submit_review);

        // Set Click Listener
        btnSubmitReview.setOnClickListener(v -> validateAndSubmitReview());

        return root;
    }

    private void validateAndSubmitReview() {
        String reviewText = etReview.getText().toString().trim();
        float rating = ratingBar.getRating();

        if (rating == 0) {
            Toast.makeText(requireContext(), "⭐ Please provide a rating", Toast.LENGTH_SHORT).show();
            return;
        }

        if (reviewText.isEmpty()) {
            Toast.makeText(requireContext(), "📝 Please write your feedback", Toast.LENGTH_SHORT).show();
            return;
        }

        // Call function to send data to the server
        submitReviewToServer(rating, reviewText);
    }

    private void submitReviewToServer(float rating, String reviewText) {
        RequestQueue queue = Volley.newRequestQueue(getContext());

        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, response -> {
            if (!response.trim().equals("failed")) {
                Toast.makeText(getContext(), "✅ Review Submitted Successfully!", Toast.LENGTH_SHORT).show();
               etReview.setText("");
                ratingBar.setRating(0); // Reset rating
            } else {
                Toast.makeText(getContext(), "❌ Failed to submit review", Toast.LENGTH_SHORT).show();
            }
        }, error -> Toast.makeText(getContext(), "⚠️ Error: " + error, Toast.LENGTH_LONG).show()) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                SharedPreferences prefs = getContext().getSharedPreferences("sharedData", MODE_PRIVATE);
                final String reg_id = prefs.getString("reg_id", "No_id");
                final String type = prefs.getString("type", "NO-Type");
                Map<String, String> params = new HashMap<>();
                params.put("key", "submitReview");
                params.put("rating", String.valueOf(rating));
                params.put("review", reviewText);
                params.put("reg_id", reg_id);
                return params;
            }
        };

        queue.add(request);
    }
    }

