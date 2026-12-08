package com.unsia.pawmood.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.unsia.pawmood.R;
import com.unsia.pawmood.data.PawRepository;
import com.unsia.pawmood.model.CatSignal;

/**
 * Layar detail bahasa tubuh kucing.
 * Menerapkan Explicit Intent Extras, Up Navigation, Floating Context Menu, & 3 Implicit Intents.
 */
public class SignalDetailActivity extends AppCompatActivity {

    private static final String TAG = SignalDetailActivity.class.getSimpleName();
    public static final String EXTRA_SIGNAL_ID = "com.unsia.pawmood.EXTRA_SIGNAL_ID";

    private CatSignal currentSignal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate() SignalDetailActivity");
        setContentView(R.layout.activity_signal_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        String id = getIntent().getStringExtra(EXTRA_SIGNAL_ID);
        currentSignal = PawRepository.getInstance().findSignalById(id);
        if (currentSignal == null) {
            finish();
            return;
        }

        TextView tvEmoji = findViewById(R.id.tv_detail_emoji);
        TextView tvTitle = findViewById(R.id.tv_detail_title);
        TextView tvCategory = findViewById(R.id.tv_detail_category);
        TextView tvMeaning = findViewById(R.id.tv_detail_meaning);
        TextView tvExplanation = findViewById(R.id.tv_detail_explanation);
        TextView tvTips = findViewById(R.id.tv_detail_tips);

        tvEmoji.setText(currentSignal.getEmojiBadge());
        tvTitle.setText(currentSignal.getTitle());
        tvCategory.setText(currentSignal.getCategory() + "  •  Mood: " + currentSignal.getMoodLevel());
        tvMeaning.setText(currentSignal.getShortMeaning());
        tvExplanation.setText(currentSignal.getDetailExplanation());
        tvTips.setText(currentSignal.getOwnerTips());

        // Sesi 5 (4.3): Floating Context Menu pada kotak Tips Pemilik
        registerForContextMenu(tvTips);

        // 3 Implicit Intents (Sesi 3)
        findViewById(R.id.btn_share_signal).setOnClickListener(v -> shareSignal());
        findViewById(R.id.btn_open_source).setOnClickListener(v -> {
            Intent web = new Intent(Intent.ACTION_VIEW, Uri.parse(currentSignal.getReferenceUrl()));
            if (web.resolveActivity(getPackageManager()) != null) startActivity(web);
        });
        findViewById(R.id.btn_find_vet_detail).setOnClickListener(v -> {
            Intent map = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=dokter+hewan+terdekat"));
            if (map.resolveActivity(getPackageManager()) != null) startActivity(map);
        });
    }

    private void shareSignal() {
        String msg = "PawMood 🐱 — " + currentSignal.getTitle()
                + "\nArti: " + currentSignal.getShortMeaning()
                + "\nTips Pemilik: " + currentSignal.getOwnerTips();
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, msg);
        startActivity(Intent.createChooser(share, getString(R.string.share_via)));
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.menu_context, menu);
        menu.setHeaderTitle("Aksi Tips Perawatan");
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.context_copy) {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Tips PawMood", currentSignal.getOwnerTips()));
                Toast.makeText(this, "Tips disalin ke clipboard 📋", Toast.LENGTH_SHORT).show();
            }
            return true;
        } else if (id == R.id.context_share) {
            shareSignal();
            return true;
        }
        return super.onContextItemSelected(item);
    }
}
