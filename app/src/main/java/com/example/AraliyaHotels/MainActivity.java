package com.example.AraliyaHotels;

import android.content.Intent;
import android.os.Bundle;
import android.widget.FrameLayout;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import com.google.android.material.navigation.NavigationView;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import com.google.android.material.tabs.TabLayout;
import com.example.AraliyaHotels.Fragment.HomeFragment;
import com.example.AraliyaHotels.Fragment.RoomCategoriesFragment;
import com.example.AraliyaHotels.Fragment.ServicesFragment;
import com.example.AraliyaHotels.Fragment.BookingFragment;
import com.example.AraliyaHotels.R;

public class MainActivity extends AppCompatActivity {

    FrameLayout frameLayout;
    TabLayout tabLayout;
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    Toolbar toolbar;
    ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.main);
        navigationView = findViewById(R.id.navigationView);

        toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        frameLayout = findViewById(R.id.frameLayout);
        tabLayout = findViewById(R.id.tablayout);

        getSupportFragmentManager().beginTransaction()
                .replace(R.id.frameLayout, new HomeFragment())
                .addToBackStack(null)
                .commit();

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                Fragment fragment = null;
                switch (tab.getPosition()) {
                    case 0:
                        fragment = new HomeFragment();
                        break;
                    case 1:
                        fragment = new RoomCategoriesFragment();
                        break;
                    case 2:
                        fragment = new ServicesFragment();
                        break;
                    case 3:
                        fragment = new BookingFragment();
                        break;
                }
                if (fragment != null) {
                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.frameLayout, fragment)
                            .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                            .commit();
                }
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_offers) {
                Intent intent = new Intent(MainActivity.this, OffersActivity.class);
                startActivity(intent);
            } else if (id == R.id.nav_beach_resort) {
                Intent intent = new Intent(MainActivity.this, BeachResortActivity.class);
                startActivity(intent);
            }else if (id == R.id.nav_green_city) {
                Intent intent = new Intent(MainActivity.this, GreenCityActivity.class);
                startActivity(intent);
            }else if (id == R.id.nav_beach_hill) {
                Intent intent = new Intent(MainActivity.this, GreenHillsActivity.class);
                startActivity(intent);
            }else if (id == R.id.nav_red) {
                Intent intent = new Intent(MainActivity.this, AraliyaRedActivity.class);
                startActivity(intent);
            }else if (id == R.id.nav_sudu_araliya) {
                Intent intent = new Intent(MainActivity.this, SuduAraliyaActivity.class);
                startActivity(intent);
            }else if (id == R.id.signout) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
            }else if (id == R.id.profile) {
                Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                startActivity(intent);
            }

            drawerLayout.closeDrawers();
            return true;
        });
    }
}

