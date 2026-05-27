package com.shivam.medpulsespringboot.UI.Patient;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.shivam.medpulsespringboot.R;
import com.shivam.medpulsespringboot.UI.Medicine.AddMedicineActivity;
import com.shivam.medpulsespringboot.UI.Report.ReportsFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);

        // 1. Default Screen (App khulte hi HomeFragment dikhega)
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new HomeFragment()).commit();
        }

        // 2. Listener - Screen Change karne ke liye
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                switchFragment(new HomeFragment());
                return true;

            } else if (id == R.id.nav_reports) {
                switchFragment(new ReportsFragment());
                return true;

            } else if (id == R.id.nav_add) {
                Intent intent = new Intent(MainActivity.this, AddMedicineActivity.class);
                startActivity(intent);
                return false;

            } else if (id == R.id.nav_profile) {
                switchFragment(new ProfileFragment());
                return true;
            }

            return false;
        });
    }

    private void switchFragment(Fragment fragment) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}