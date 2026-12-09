package com.kuis.indonesia;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private TextToSpeech tts;
    private TextView tvSoal, tvSkor;
    private Button btnOpsiA, btnOpsiB, btnOpsiC, btnUlangSoal, btnMulaiUlang;

    // Bank Soal Kuis Indonesia
    private final String[] daftarSoal = {
        "Apa nama ibu kota provinsi Sulawesi Selatan?",
        "Siapakah proklamator kemerdekaan Indonesia bersama Mohammad Hatta?",
        "Apa nama gunung tertinggi di Pulau Jawa?",
        "Berapa jumlah bulu pada sayap burung Garuda Pancasila yang melambangkan tanggal kemerdekaan?",
        "Danau vulkanik terbesar di Indonesia yang terletak di Sumatera Utara adalah danau apa?"
    };

    private final String[][] pilihanJawaban = {
        {"Makassar", "Manado", "Palu"},
        {"Soekarno", "Soeharto", "B.J. Habibie"},
        {"Gunung Semeru", "Gunung Merapi", "Gunung Bromo"},
        {"17 helai", "8 helai", "45 helai"},
        {"Danau Toba", "Danau Singkarak", "Danau Maninjau"}
    };

    // Indeks jawaban benar (0 = A, 1 = B, 2 = C)
    private final int[] kunciJawaban = {0, 0, 0, 0, 0};

    private int indeksSoalSekarang = 0;
    private int skor = 0;
    private boolean siapBicara = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inisialisasi komponen UI
        tvSoal = findViewById(R.id.tvSoal);
        tvSkor = findViewById(R.id.tvSkor);
        btnOpsiA = findViewById(R.id.btnOpsiA);
        btnOpsiB = findViewById(R.id.btnOpsiB);
        btnOpsiC = findViewById(R.id.btnOpsiC);
        btnUlangSoal = findViewById(R.id.btnUlangSoal);
        btnMulaiUlang = findViewById(R.id.btnMulaiUlang);

        // Inisialisasi mesin Audio Komputasi (Text-to-Speech)
        tts = new TextToSpeech(this, this);

        // Listener tombol jawaban
        btnOpsiA.setOnClickListener(v -> periksaJawaban(0));
        btnOpsiB.setOnClickListener(v -> periksaJawaban(1));
        btnOpsiC.setOnClickListener(v -> periksaJawaban(2));

        // Tombol untuk mengulang pembacaan soal jika pengguna terlewat mendengarnya
        btnUlangSoal.setOnClickListener(v -> bacakanSoalDanOpsi());

        // Tombol reset permainan saat selesai
        btnMulaiUlang.setOnClickListener(v -> mulaiUlangGame());
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            // Mengatur bahasa ke Bahasa Indonesia
            int hasil = tts.setLanguage(new Locale("id", "ID"));
            if (hasil != TextToSpeech.LANG_MISSING_DATA && hasil != TextToSpeech.LANG_NOT_SUPPORTED) {
                siapBicara = true;
                tts.setSpeechRate(1.0f); // Kecepatan bicara normal
                tampilkanSoal(true);
            } else {
                // Fallback jika paket suara Indonesia belum terunduh di perangkat
                tts.setLanguage(Locale.getDefault());
                siapBicara = true;
                tampilkanSoal(true);
            }
        }
    }

    private void ucapkan(String teks, boolean timpaAntrean) {
        if (siapBicara && tts != null) {
            int mode = timpaAntrean ? TextToSpeech.QUEUE_FLUSH : TextToSpeech.QUEUE_ADD;
            tts.speak(teks, mode, null, "ID_UCAPAN");
        }
    }

    private void tampilkanSoal(boolean bacakanSelamatDatang) {
        if (indeksSoalSekarang < daftarSoal.length) {
            btnOpsiA.setVisibility(View.VISIBLE);
            btnOpsiB.setVisibility(View.VISIBLE);
            btnOpsiC.setVisibility(View.VISIBLE);
            btnUlangSoal.setVisibility(View.VISIBLE);
            btnMulaiUlang.setVisibility(View.GONE);

            String teksSoal = "Soal nomor " + (indeksSoalSekarang + 1) + ": " + daftarSoal[indeksSoalSekarang];
            tvSoal.setText(teksSoal);
            tvSkor.setText("Skor Anda: " + skor);

            String teksA = "A. " + pilihanJawaban[indeksSoalSekarang][0];
            String teksB = "B. " + pilihanJawaban[indeksSoalSekarang][1];
            String teksC = "C. " + pilihanJawaban[indeksSoalSekarang][2];

            btnOpsiA.setText(teksA);
            btnOpsiB.setText(teksB);
            btnOpsiC.setText(teksC);

            // Deskripsi aksesibilitas khusus untuk pengguna TalkBack
            btnOpsiA.setContentDescription("Pilihan " + teksA + ". Ketuk dua kali untuk memilih.");
            btnOpsiB.setContentDescription("Pilihan " + teksB + ". Ketuk dua kali untuk memilih.");
            btnOpsiC.setContentDescription("Pilihan " + teksC + ". Ketuk dua kali untuk memilih.");

            // Pindahkan fokus TalkBack ke teks soal secara otomatis
            tvSoal.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_FOCUSED);

            if (bacakanSelamatDatang) {
                ucapkan("Selamat datang di Kuis Indonesia. " + teksSoal + ". " + teksA + ". " + teksB + ". " + teksC, true);
            } else {
                bacakanSoalDanOpsi();
            }
        } else {
            selesaikanGame();
        }
    }

    private void bacakanSoalDanOpsi() {
        if (indeksSoalSekarang < daftarSoal.length) {
            String kalimat = "Soal nomor " + (indeksSoalSekarang + 1) + ". "
                    + daftarSoal[indeksSoalSekarang] + ". "
                    + "Pilihan A: " + pilihanJawaban[indeksSoalSekarang][0] + ". "
                    + "Pilihan B: " + pilihanJawaban[indeksSoalSekarang][1] + ". "
                    + "Pilihan C: " + pilihanJawaban[indeksSoalSekarang][2] + ".";
            ucapkan(kalimat, true);
        }
    }

    private void periksaJawaban(int indeksDipilih) {
        // Nonaktifkan tombol sementara agar tidak tertekan ganda
        setTombolAktif(false);

        int indeksBenar = kunciJawaban[indeksSoalSekarang];
        String umpanBalik;

        if (indeksDipilih == indeksBenar) {
            skor += 20;
            umpanBalik = "Jawaban Anda benar! Skor Anda sekarang " + skor + ".";
        } else {
            String jawabanSeharusnya = pilihanJawaban[indeksSoalSekarang][indeksBenar];
            umpanBalik = "Maaf, jawaban salah. Jawaban yang benar adalah " + jawabanSeharusnya + ".";
        }

        tvSkor.setText("Skor Anda: " + skor);
        ucapkan(umpanBalik, true);

        // Beri jeda 3,5 detik agar umpan balik selesai dibacakan sebelum masuk soal berikutnya
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            indeksSoalSekarang++;
            setTombolAktif(true);
            tampilkanSoal(false);
        }, 3500);
    }

    private void setTombolAktif(boolean aktif) {
        btnOpsiA.setEnabled(aktif);
        btnOpsiB.setEnabled(aktif);
        btnOpsiC.setEnabled(aktif);
        btnUlangSoal.setEnabled(aktif);
    }

    private void selesaikanGame() {
        btnOpsiA.setVisibility(View.GONE);
        btnOpsiB.setVisibility(View.GONE);
        btnOpsiC.setVisibility(View.GONE);
        btnUlangSoal.setVisibility(View.GONE);
        btnMulaiUlang.setVisibility(View.VISIBLE);

        String pesanAkhir = "Permainan selesai! Total skor akhir Anda adalah " + skor + " dari 100 poin.";
        tvSoal.setText(pesanAkhir);
        tvSoal.sendAccessibilityEvent(AccessibilityEvent.TYPE_VIEW_FOCUSED);
        btnMulaiUlang.requestFocus();

        ucapkan(pesanAkhir + " Tekan tombol Mulai Ulang di bagian bawah untuk bermain lagi.", true);
    }

    private void mulaiUlangGame() {
        indeksSoalSekarang = 0;
        skor = 0;
        tampilkanSoal(false);
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
