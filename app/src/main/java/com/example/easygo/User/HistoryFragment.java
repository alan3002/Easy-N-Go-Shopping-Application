package com.example.easygo.User;

import static android.content.Context.MODE_PRIVATE;

import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.easygo.ADAPTER.HsitoryAdapter;
import com.example.easygo.COMMON.RequestPojo;
import com.example.easygo.COMMON.Utility;

import com.example.scanandgo.R;
import com.google.gson.Gson;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class HistoryFragment extends Fragment {



    private ListView listView;
    private TextView tvTotalPrice;
    private List<RequestPojo> packageList;
    private HsitoryAdapter adapter;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

      View root=   inflater.inflate(R.layout.fragment_history, container, false);
        listView = root.findViewById(R.id.viewProductlistHistory);


        getHistory();

        return root;
    }

    private void getHistory()
    {
        RequestQueue queue = Volley.newRequestQueue(requireContext());

        StringRequest request = new StringRequest(Request.Method.POST, Utility.SERVERUrl, response -> {
            if (!response.trim().equals("failed")) {
                Gson gson = new Gson();
                packageList = Arrays.asList(gson.fromJson(response, RequestPojo[].class));
                HsitoryAdapter adapter = new HsitoryAdapter(getActivity(), packageList);
                listView.setAdapter(adapter);
                registerForContextMenu(listView);

            } else {
                Toast.makeText(getContext(), "No Data Found in History", Toast.LENGTH_SHORT).show();

            }
        }, error -> {
            Toast.makeText(getContext(), "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();

        }) {
            @Override
            protected Map<String, String> getParams() {
                SharedPreferences prefs = requireContext().getSharedPreferences("sharedData", MODE_PRIVATE);
                final String reg_id = prefs.getString("reg_id", "No_id");
                Map<String, String> map = new HashMap<>();
                map.put("key", "viewProductHistory");
                map.put("reg_id", reg_id);
                return map;
            }
        };

        queue.add(request);
    }
}