package com.unsia.pawmood.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.unsia.pawmood.R;
import com.unsia.pawmood.data.PawRepository;
import com.unsia.pawmood.model.CareLog;
import com.unsia.pawmood.model.CatSignal;

/**
 * Fragment fleksibel untuk 4 Tab PawMood:
 * 0 = Ekor, 1 = Telinga & Mata, 2 = Suara & Sikap, 3 = Log Perawatan Anabul.
 */
public class SignalListFragment extends Fragment
        implements SignalAdapter.OnSignalListener, CareLogAdapter.OnCareLogListener {

    private static final String ARG_TAB_POS = "tab_pos";
    private int tabPos = 0;

    private RecyclerView recyclerView;
    private TextView tvEmpty;
    private SignalAdapter signalAdapter;
    private CareLogAdapter careLogAdapter;

    public static SignalListFragment newInstance(int tabPos) {
        SignalListFragment f = new SignalListFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_TAB_POS, tabPos);
        f.setArguments(args);
        return f;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            tabPos = getArguments().getInt(ARG_TAB_POS, 0);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_signal_list, container, false);
        recyclerView = view.findViewById(R.id.recycler_view_paw);
        tvEmpty = view.findViewById(R.id.tv_paw_empty);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        if (tabPos == 3) {
            careLogAdapter = new CareLogAdapter(requireContext(), PawRepository.getInstance().getCareLogs(), this);
            recyclerView.setAdapter(careLogAdapter);
        } else {
            signalAdapter = new SignalAdapter(requireContext(),
                    PawRepository.getInstance().getSignalsByCategory(getCategoryName()), this);
            recyclerView.setAdapter(signalAdapter);
        }
        updateEmpty();
        return view;
    }

    private String getCategoryName() {
        if (tabPos == 0) return "Ekor";
        if (tabPos == 1) return "Telinga & Mata";
        return "Suara & Sikap";
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    public void refreshData() {
        if (tabPos == 3 && careLogAdapter != null) {
            careLogAdapter.updateData(PawRepository.getInstance().getCareLogs());
        } else if (signalAdapter != null) {
            signalAdapter.updateData(PawRepository.getInstance().getSignalsByCategory(getCategoryName()));
        }
        updateEmpty();
    }

    private void updateEmpty() {
        if (tvEmpty == null || recyclerView.getAdapter() == null) return;
        boolean empty = recyclerView.getAdapter().getItemCount() == 0;
        tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onSignalClick(CatSignal signal) {
        Intent intent = new Intent(requireContext(), SignalDetailActivity.class);
        intent.putExtra(SignalDetailActivity.EXTRA_SIGNAL_ID, signal.getId());
        startActivity(intent);
    }

    @Override
    public void onToggleFavorite(CatSignal signal) {
        PawRepository.getInstance().toggleFavorite(signal.getId());
        refreshData();
        Toast.makeText(requireContext(),
                signal.isFavorite() ? "Disimpan ke Favorit 💛" : "Dihapus dari Favorit",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onShareSignal(CatSignal signal) {
        String text = "PawMood — Bahasa Kucing 🐱\n"
                + signal.getTitle() + " (" + signal.getMoodLevel() + ")\n"
                + "Arti: " + signal.getShortMeaning() + "\n"
                + "Tips: " + signal.getOwnerTips();
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(share, getString(R.string.share_via)));
    }

    @Override
    public void onShareLog(CareLog log) {
        String text = "Jadwal Anabul (" + log.getCatName() + ") 🐾\n"
                + "Perawatan: " + log.getCareType() + "\n"
                + "Jadwal: " + log.getFormattedSchedule() + "\n"
                + "Catatan: " + log.getNotes();
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(share, getString(R.string.share_via)));
    }

    @Override
    public void onDialVet(CareLog log) {
        Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + log.getVetPhone()));
        if (dial.resolveActivity(requireContext().getPackageManager()) != null) {
            startActivity(dial);
        } else {
            Toast.makeText(requireContext(), "Aplikasi telepon tidak tersedia", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDeleteLog(CareLog log) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Hapus Catatan Anabul")
                .setMessage("Yakin ingin menghapus jadwal " + log.getCatName() + " (" + log.getCareType() + ")?")
                .setPositiveButton("Hapus", (d, w) -> {
                    PawRepository.getInstance().deleteCareLog(log.getId());
                    refreshData();
                    Toast.makeText(requireContext(), "Catatan dihapus", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
