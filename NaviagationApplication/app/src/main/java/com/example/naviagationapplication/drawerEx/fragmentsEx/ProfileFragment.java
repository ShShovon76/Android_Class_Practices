package com.example.naviagationapplication.drawerEx.fragmentsEx;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.naviagationapplication.R;
import com.example.naviagationapplication.drawerEx.DrawerExampleActivity;


public class ProfileFragment extends Fragment {



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view =inflater.inflate(R.layout.fragment_profile, container, false);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        ((DrawerExampleActivity) requireActivity()).setToolbarTitle("Profile");
    }
}