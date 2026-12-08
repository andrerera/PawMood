package com.unsia.pawmood.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

import com.google.android.material.textfield.TextInputEditText;
import com.unsia.pawmood.R;
import com.unsia.pawmood.util.CareLogValidator;
import com.unsia.pawmood.util.CatAgeCalculator;

import java.util.Locale;

/**
 * Kalkulator Usia Kucing -> Usia Manusia berdasarkan 2021 AAHA/AAFP Guidelines.
 * Menyimpan hasil perhitungan di onSaveInstanceState() saat rotasi layar (Sesi 3).
 */
public class AgeCalculatorActivity extends AppCompatActivity {

    private static final String TAG = AgeCalculatorActivity.class.getSimpleName();
    private static final String KEY_RESULT_SUMMARY = "saved_age_result";

    private TextInputEditText etCatAge;
    private CardView cardResult;
    private TextView tvHumanAge, tvLifeStage, tvVetAdvice;
    private String lastSummary = "";

    private final CatAgeCalculator calculator = new CatAgeCalculator();
    private final CareLogValidator validator = new CareLogValidator();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate() AgeCalculatorActivity");
        setContentView(R.layout.activity_age_calculator);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etCatAge = findViewById(R.id.et_cat_age);
        cardResult = findViewById(R.id.card_age_result);
        tvHumanAge = findViewById(R.id.tv_human_age_value);
        tvLifeStage = findViewById(R.id.tv_life_stage);
        tvVetAdvice = findViewById(R.id.tv_vet_advice);

        Button btnCalculate = findViewById(R.id.btn_calculate_age);
        btnCalculate.setOnClickListener(v -> calculateAge());

        findViewById(R.id.btn_share_age).setOnClickListener(v -> {
            if (lastSummary.isEmpty()) return;
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            share.putExtra(Intent.EXTRA_TEXT, lastSummary);
            startActivity(Intent.createChooser(share, getString(R.string.share_via)));
        });

        findViewById(R.id.btn_aaha_guide).setOnClickListener(v -> {
            Intent web = new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://catvets.com/resource/aaha-aafp-feline-life-stage-guidelines/"));
            if (web.resolveActivity(getPackageManager()) != null) startActivity(web);
        });

        if (savedInstanceState != null) {
            String saved = savedInstanceState.getString(KEY_RESULT_SUMMARY, "");
            if (!saved.isEmpty()) {
                lastSummary = saved;
            }
        }
    }

    private void calculateAge() {
        String raw = etCatAge.getText() != null ? etCatAge.getText().toString().trim() : "";
        if (!validator.isValidAgeInput(raw)) {
            etCatAge.setError("Masukkan usia antara 0 – 30 tahun (contoh: 2.5)");
            Log.w(TAG, "Input usia tidak valid: " + raw);
            return;
        }

        double catAge = Double.parseDouble(raw);
        double humanYears = calculator.toHumanYears(catAge);
        String stage = calculator.getLifeStage(catAge);
        String advice = calculator.getVetCheckupAdvice(catAge);

        tvHumanAge.setText(String.format(Locale.getDefault(), "≈ %.1f Tahun Manusia", humanYears));
        tvLifeStage.setText("Tahap Hidup: " + stage);
        tvVetAdvice.setText(advice);

        lastSummary = String.format(Locale.getDefault(),
                "Hasil PawMood 🐱: Kucing usia %.1f tahun setara ≈ %.1f tahun manusia (%s). %s",
                catAge, humanYears, stage, advice);

        // Animasi pop lembut pada kartu hasil
        cardResult.setVisibility(View.VISIBLE);
        cardResult.setAlpha(0f);
        cardResult.setScaleX(0.92f);
        cardResult.setScaleY(0.92f);
        cardResult.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(240).start();
        Log.i(TAG, "Konversi usia berhasil: " + catAge + " -> " + humanYears);
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(KEY_RESULT_SUMMARY, lastSummary);
    }
}
