package com.example.easygo.ADAPTER;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;


import com.example.easygo.COMMON.RequestPojo;
import com.example.scanandgo.R;

import java.util.List;

public class feedbackAdapter extends ArrayAdapter<RequestPojo> {

    private Activity context;
    private List<RequestPojo> rest_List;

    public feedbackAdapter(Activity context, List<RequestPojo> rest_List) {
        super(context, R.layout.activity_feedbacjk_adapter, rest_List);
        this.context = context;
        this.rest_List = rest_List;
    }

    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        LayoutInflater inflater = context.getLayoutInflater();
        View view = inflater.inflate(R.layout.activity_feedbacjk_adapter, parent, false);

        // Bind UI elements
        TextView user_name = view.findViewById(R.id.user_name);
        TextView feedback_date = view.findViewById(R.id.feedback_date);
        RatingBar feedback_rating = view.findViewById(R.id.feedback_rating);
        TextView feedback_text = view.findViewById(R.id.feedback_text);

        // Get feedback data from list
        RequestPojo feedback = rest_List.get(position);

        user_name.setText(feedback.getUser_name());
        feedback_date.setText(feedback.getFeedback_date());
        feedback_text.setText(feedback.getFeedback());

        // Convert String rating to float & set in RatingBar
        try {
            float rating = Float.parseFloat(feedback.getFeedback_rating());
            feedback_rating.setRating(rating);
        } catch (NumberFormatException e) {
            feedback_rating.setRating(0); // Default if conversion fails
        }

        return view;
    }
}
