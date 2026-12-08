package com.unsia.pawmood.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.unsia.pawmood.R;
import com.unsia.pawmood.data.PawRepository;
import com.unsia.pawmood.model.CareLog;
import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
/**
 * Activity utama PawMood — Panduan Bahasa Tubuh Kucing & Kalkulator Usia Anabul.
 * Menerapkan seluruh materi Sesi 1–5 dengan UI ceria & animasi ringan.
 */
public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {

    private static final String TAG = MainActivity.class.getSimpleName();
    private static final String KEY_TAB = "active_paw_tab";
    private static final String CHANNEL_REMINDER_ID = "pawmood_care_reminder";

    private DrawerLayout drawerLayout;
    private ViewPager2 viewPager;
    private PawPagerAdapter pagerAdapter;
    private int savedTab = 0;

    private final ActivityResultLauncher<Intent> addCareLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            CareLog log = (CareLog) result.getData()
                                    .getSerializableExtra(AddCareLogActivity.EXTRA_CARE_LOG);
                            if (log != null) {
                                PawRepository.getInstance().addCareLog(log);
                                pagerAdapter.refreshAll();
                                viewPager.setCurrentItem(3, true);
                                Log.i(TAG, "Catatan baru ditambahkan untuk: " + log.getCatName());
                                Toast.makeText(this, "Jadwal " + log.getCatName() + " tersimpan! 🐾", Toast.LENGTH_SHORT).show();
                                if (log.isReminderEnabled()) {
                                    showCareReminderNotification(log);
                                }
                            }
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "Lifecycle: onCreate()");
        setContentView(R.layout.activity_main);
        createReminderNotificationChannel();

        if (savedInstanceState != null) {
            savedTab = savedInstanceState.getInt(KEY_TAB, 0);
            Log.d(TAG, "Memulihkan tab aktif dari Bundle: " + savedTab);
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navView = findViewById(R.id.nav_view);
        navView.setNavigationItemSelectedListener(this);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.nav_open, R.string.nav_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        TabLayout tabLayout = findViewById(R.id.tab_layout);
        viewPager = findViewById(R.id.view_pager);
        pagerAdapter = new PawPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        String[] titles = {"Ekor", "Telinga & Mata", "Suara & Sikap", "Log Anabul"};
        new TabLayoutMediator(tabLayout, viewPager,
                (tab, pos) -> tab.setText(titles[pos])
        ).attach();
        viewPager.setCurrentItem(savedTab, false);

        FloatingActionButton fab = findViewById(R.id.fab_add_care);
        fab.setOnClickListener(v -> {
            v.animate().rotationBy(90f).setDuration(150).start();
            addCareLauncher.launch(new Intent(MainActivity.this, AddCareLogActivity.class));
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_age_calc) {
            startActivity(new Intent(this, AgeCalculatorActivity.class));
            return true;
        } else if (id == R.id.action_find_vet) {
            openNearbyVetInMaps();
            return true;
        } else if (id == R.id.action_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_tail) viewPager.setCurrentItem(0, true);
        else if (id == R.id.nav_ears) viewPager.setCurrentItem(1, true);
        else if (id == R.id.nav_sound) viewPager.setCurrentItem(2, true);
        else if (id == R.id.nav_care_logs) viewPager.setCurrentItem(3, true);
        else if (id == R.id.nav_calculator) startActivity(new Intent(this, AgeCalculatorActivity.class));
        else if (id == R.id.nav_vet_maps) openNearbyVetInMaps();
        else if (id == R.id.nav_about) showAboutDialog();
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    // Sesi 3 (2.3): Implicit Intent geo: URI untuk mencari dokter hewan terdekat di Maps
    private void openNearbyVetInMaps() {
        Uri geoUri = Uri.parse("geo:0,0?q=dokter+hewan+terdekat");
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(this, "Aplikasi Maps tidak ditemukan", Toast.LENGTH_SHORT).show();
        }
    }
    private void createReminderNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_REMINDER_ID,
                    "Pengingat Perawatan Anabul",
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription("Notifikasi jadwal vaksin, grooming, dan perawatan kucing");
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) {
                nm.createNotificationChannel(channel);
            }
        }
    }

    private void showCareReminderNotification(CareLog log) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            return;
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_REMINDER_ID)
                .setSmallIcon(R.drawable.ic_paw_white)
                .setContentTitle("Pengingat PawMood: " + log.getCatName())
                .setContentText(log.getCareType() + " • " + log.getFormattedSchedule())
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat.from(this).notify((int) System.currentTimeMillis(), builder.build());
    }
    
    private void showAboutDialog() {
        int favCount = PawRepository.getInstance().countFavorites();
        new AlertDialog.Builder(this)
                .setTitle("Tentang PawMood 🐱")
                .setMessage(getString(R.string.about_pawmood) + "\n\nSinyal Favorit Tersimpan: " + favCount)
                .setPositiveButton("Oke", null)
                .show();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (viewPager != null) {
            outState.putInt(KEY_TAB, viewPager.getCurrentItem());
            Log.d(TAG, "onSaveInstanceState() menyimpan tab: " + viewPager.getCurrentItem());
        }
    }

    @Override protected void onStart()   { super.onStart();   Log.d(TAG, "Lifecycle: onStart()"); }
    @Override protected void onRestart() { super.onRestart(); Log.d(TAG, "Lifecycle: onRestart()"); }
    @Override protected void onResume()  { super.onResume();  Log.d(TAG, "Lifecycle: onResume()"); if (pagerAdapter != null) pagerAdapter.refreshAll(); }
    @Override protected void onPause()   { super.onPause();   Log.d(TAG, "Lifecycle: onPause()"); }
    @Override protected void onStop()    { super.onStop();    Log.d(TAG, "Lifecycle: onStop()"); }
    @Override protected void onDestroy() { super.onDestroy(); Log.d(TAG, "Lifecycle: onDestroy()"); }
}
