package com.shivam.medpulsespringboot.UI.Patient;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.shivam.medpulsespringboot.Auth.Login;
import com.shivam.medpulsespringboot.Auth.PatientLogin;
import com.shivam.medpulsespringboot.R;

public class ProfileFragment extends Fragment {

    private Button btnLogout;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.activity_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // 1. Button ko Bind karo
        btnLogout = view.findViewById(R.id.btnLogout);

        // 2. Logout Logic
        btnLogout.setOnClickListener(v -> {
            // Firebase se sign out
            FirebaseAuth.getInstance().signOut();

            // SharedPreferences clear karna (zaroori hai taaki purana ID hat jaye)
            requireActivity().getSharedPreferences("MedPulsePrefs", getContext().MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();

            // Login Screen par bhej do
            Intent intent = new Intent(getActivity(), Login.class);

            // Flags set karna taaki user back button daba kar wapis profile na aa sake
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
        });
    }
}