package com.unsia.pawmood.data;

import com.unsia.pawmood.model.CareLog;
import com.unsia.pawmood.model.CatSignal;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Repository lokal (offline-first) untuk panduan bahasa tubuh kucing (International Cat Care)
 * dan catatan perawatan anabul.
 */
public class PawRepository {
    private static PawRepository instance;
    private final List<CatSignal> signals = new ArrayList<>();
    private final List<CareLog> careLogs = new ArrayList<>();

    private PawRepository() {
        seedSignals();
        seedCareLogs();
    }

    public static synchronized PawRepository getInstance() {
        if (instance == null) {
            instance = new PawRepository();
        }
        return instance;
    }

    private void seedSignals() {
        signals.clear();
        String iccUrl = "https://icatcare.org/articles/cat-communication";
        String ccsUrl = "https://www.catcaresociety.org/decoding-cat-body-language/";

        // Tab 0: Ekor
        signals.add(new CatSignal("t1", "Ekor", "Ekor Tegak Lurus (Tanda Tanya)", "🐾",
                "Senang", "Sapaan ramah & sangat percaya diri",
                "Ekor yang berdiri tegak lurus dengan ujung sedikit melengkung menandakan kucing senang menyambut Anda dan merasa aman di lingkungannya.",
                "Balas sapaan dengan suara lembut atau biarkan kucing mengendus tangan Anda sebelum mengelus pipi/dagunya.",
                iccUrl, true));
        signals.add(new CatSignal("t2", "Ekor", "Ekor Mengembang Seperti Sikat Botol", "⚡",
                "Waspada", "Terkejut, takut, atau posisi defensif",
                "Bulu ekor dan punggung berdiri (piloerection) adalah refleks alami agar tubuh terlihat lebih besar di hadapan ancaman.",
                "Jangan langsung memegang atau menggendongnya. Beri ruang tenang dan jauhkan pemicu kaget sampai bulunya kembali rata.",
                iccUrl, false));
        signals.add(new CatSignal("t3", "Ekor", "Ekor Mengibas Cepat Kiri-Kanan", "🌀",
                "Waspada", "Mulai kesal, terganggu, atau terlalu terstimulasi",
                "Berbeda dengan anjing, kibasan ekor cepat pada kucing berarti batas toleransinya hampir habis, misalnya saat dielus terlalu lama.",
                "Hentikan elusan sejenak dan biarkan kucing pergi atau menenangkan diri agar tidak berakhir dengan gigitan ringan.",
                ccsUrl, false));
        signals.add(new CatSignal("t4", "Ekor", "Ekor Menyelip di Antara Kaki", "🥺",
                "Penasaran", "Cemas, takut, atau tidak nyaman",
                "Ekor yang melingkar rapat atau menyelip di bawah tubuh menandakan kucing sedang merasa terancam atau berada di tempat asing.",
                "Sediakan tempat bersembunyi aman (kardus/pet cargo) dan hindari suara keras.",
                iccUrl, false));

        // Tab 1: Telinga & Mata
        signals.add(new CatSignal("e1", "Telinga & Mata", "Kedipan Pelan (Slow Blink)", "💛",
                "Senang", "Tanda kasih sayang & rasa percaya penuh",
                "Dalam bahasa kucing, menutup mata perlahan sambil menatap Anda dikenal sebagai 'cat kiss' karena kucing merasa sangat aman.",
                "Balas dengan kedipan pelan yang sama! Penelitian perilaku menunjukkan kucing sering membalasnya dan mendekat.",
                ccsUrl, true));
        signals.add(new CatSignal("e2", "Telinga & Mata", "Telinga Tegak Menghadap Depan", "✨",
                "Penasaran", "Fokus, ramah, dan siap diajak main",
                "Posisi telinga mengarah ke depan dengan kumis rileks menandakan kucing tertarik pada mainan, suara, atau kehadiran Anda.",
                "Waktu paling tepat untuk bermain interaktif dengan pancingan kucing atau memberikan camilan.",
                ccsUrl, false));
        signals.add(new CatSignal("e3", "Telinga & Mata", "Telinga Rata ke Belakang (Airplane Ears)", "⚠️",
                "Waspada", "Sangat takut atau siap membela diri",
                "Telinga yang menempel rata ke kepala adalah postur defensif untuk melindungi telinga dari cakaran saat merasa terpojok.",
                "Mundur perlahan, hindari kontak mata tajam yang lama, dan beri jalan keluar agar kucing merasa aman.",
                ccsUrl, false));

        // Tab 2: Suara & Sikap
        signals.add(new CatSignal("s1", "Suara & Sikap", "Mendengkur (Purring)", "🎵",
                "Senang", "Umumnya rileks & nyaman (cek konteks)",
                "Kucing biasanya mendengkur saat bahagia dan nyaman, namun sesekali juga mendengkur untuk menenangkan diri saat stres atau kurang sehat.",
                "Jika disertai tubuh rileks dan makan lahap, anabul sedang bahagia. Jika disertai lesu/bersembunyi, pertimbangkan cek ke dokter hewan.",
                ccsUrl, true));
        signals.add(new CatSignal("s2", "Suara & Sikap", "Memijat (Kneading / Making Biscuits)", "🧁",
                "Senang", "Merasa sangat nyaman seperti saat masih kitten",
                "Gerakan memijat ritmis dengan cakar depan berasal dari naluri saat menyusu induknya dan menandakan rasa aman tingkat tinggi.",
                "Letakkan selimut lembut di pangkuan Anda dan biarkan ia memijat dengan tenang.",
                ccsUrl, false));
        signals.add(new CatSignal("s3", "Suara & Sikap", "Mendesis (Hissing)", "🔥",
                "Waspada", "Peringatan tegas agar menjaga jarak",
                "Desisan bukan berarti kucing 'jahat', melainkan sinyal peringatan agar ancaman menjauh tanpa harus berkelahi.",
                "Hormati batasnya, jangan memarahi atau memaksa menyentuh, dan periksa apakah ada bagian tubuh yang terasa sakit.",
                iccUrl, false));
    }

    public void seedCareLogs() {
        careLogs.clear();
        careLogs.add(new CareLog(
                UUID.randomUUID().toString(),
                "Mochi",
                "Vaksin Tahunan (Tricat)",
                "Senang",
                "15/12/2026",
                "10:00",
                "Ekor Tegak, Slow Blink",
                "Bawa buku vaksin & siapkan pet cargo yang nyaman.",
                "02178880001",
                true
        ));
        careLogs.add(new CareLog(
                UUID.randomUUID().toString(),
                "Oyen",
                "Grooming Jamur & Potong Kuku",
                "Penasaran",
                "20/12/2026",
                "14:30",
                "Mendengkur",
                "Grooming rutin bulanan dan cek kebersihan telinga.",
                "02178880002",
                false
        ));
    }

    public List<CatSignal> getSignalsByCategory(String category) {
        List<CatSignal> result = new ArrayList<>();
        for (CatSignal s : signals) {
            if (s.getCategory().equalsIgnoreCase(category)) {
                result.add(s);
            }
        }
        return result;
    }

    public CatSignal findSignalById(String id) {
        for (CatSignal s : signals) {
            if (s.getId().equals(id)) return s;
        }
        return null;
    }

    public boolean toggleFavorite(String id) {
        CatSignal s = findSignalById(id);
        if (s != null) {
            s.setFavorite(!s.isFavorite());
            return true;
        }
        return false;
    }

    public int countFavorites() {
        int count = 0;
        for (CatSignal s : signals) {
            if (s.isFavorite()) count++;
        }
        return count;
    }

    public List<CareLog> getCareLogs() {
        return new ArrayList<>(careLogs);
    }

    public void addCareLog(CareLog log) {
        careLogs.add(0, log);
    }

    public void deleteCareLog(String id) {
        for (int i = 0; i < careLogs.size(); i++) {
            if (careLogs.get(i).getId().equals(id)) {
                careLogs.remove(i);
                return;
            }
        }
    }
}
