package id.khiaradavita.myskstarget;

import id.khiaradavita.myskstarget.R;

import com.google.android.material.textfield.TextInputEditText;
import androidx.appcompat.app.AlertDialog;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.ProgressBar;
import android.widget.Toast;
import android.widget.ViewFlipper;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.ValueFormatter;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // --- KONTROL NAVIGASI GLOBAL ---
    private ViewFlipper viewFlipper;
    private BottomNavigationView bottomNav;
    private SharedPreferences prefs;

    // --- VARIABEL 1: DASHBOARD ---
    private TextView tvWelcome, tvCurrentIpk, tvTargetIpkSummary, tvTotalSksSummary;
    private ImageButton btnLogout;
    private CardView menuHitungTarget, menuSimulasi, menuProgress, menuArsip;
    private Button btnActionSimulasi;
    private LineChart dashboardLineChart;
    private FloatingActionButton fabDashboardAdd;

    // VARIABEL ESTIMASI LOGIKA KALKULATOR TARGET DINAMIS (DASHBOARD)
    private double ipkSaatIni = 3.45;
    private double targetIpk = 3.60;
    private int semesterSaatIni = 4;
    private int totalSksLulus = 144;
    private int sksSudahDitempuh = 80;
    private int sksSemesterDepan = 20;

    // --- VARIABEL 2: HITUNG TARGET IPK ---
    private EditText etCurrentIpk, etCurrentSks, etSemesterSks, etTargetIpk;
    private Button btnPresetBeasiswa, btnPresetMagang, btnPresetCumlaude, btnCalculate;
    private LinearLayout cardResult;
    private TextView tvRequiredIps, tvResultStatus;

    // --- VARIABEL 3: SIMULASI SEMESTER ---
    private EditText etSubjectName, etSubjectSks;
    private Spinner spSubjectGrade;
    private Button btnAddSubject;
    private TextView tvSimulatedSks, tvSimulatedIps;
    private RecyclerView rvSubjects;
    private List<MatkulSimulasi> listSimulasi;
    private SimulasiAdapter simulasiAdapter;

    // --- VARIABEL 4: PROGRESS AKADEMIK ---
    private LineChart lineChart;
    private TextView tvHighestIps, tvLowestIps, tvTotalSubjects, tvTargetStatus;
    private TextView tvTopSubjectName, tvTopSubjectScore, tvTopSubjectLetter;

    // --- VARIABEL 5: ARSIP NILAI ---
    private EditText etSearch;
    private RecyclerView rvGrades;
    private TextView tvArchiveEmptyState;
    private FloatingActionButton fabAddGrade;
    private List<ArsipNilai> listArsip;
    private ArsipAdapter arsipAdapter;

    // --- VARIABEL INTEGRASI PHOTO PICKER GALERI ---
    private ActivityResultLauncher<androidx.activity.result.PickVisualMediaRequest> pickMediaContract;
    private String temporaryBase64Image = null; // Disimpan dalam bentuk string Base64 yang aman dari permission lifecycle
    private ImageView ivProfileAvatarInDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inisialisasi Kontroler Navigasi
        viewFlipper = findViewById(R.id.view_flipper);
        bottomNav = findViewById(R.id.bottom_navigation);
        prefs = getSharedPreferences("SksTargetPrefs", Context.MODE_PRIVATE);

        // KONTRAK PHOTO PICKER JALUR RESMI GOOGLE
        pickMediaContract = registerForActivityResult(new ActivityResultContracts.PickVisualMedia(), uri -> {
            if (uri != null) {
                // Langsung ubah URI sementara dari galeri menjadi Base64 String agar aman di memori lokal
                String base64Converted = encodeUriToBase64(uri);
                if (base64Converted != null) {
                    temporaryBase64Image = base64Converted;
                    if (ivProfileAvatarInDialog != null) {
                        Bitmap bitmap = decodeBase64ToBitmap(temporaryBase64Image);
                        if (bitmap != null) {
                            ivProfileAvatarInDialog.setImageBitmap(bitmap);
                            ivProfileAvatarInDialog.setPadding(0, 0, 0, 0);
                            ivProfileAvatarInDialog.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        }
                    }
                } else {
                    Toast.makeText(this, "Gagal memproses file gambar", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Tidak ada foto yang dipilih", Toast.LENGTH_SHORT).show();
            }
        });

        // Inisialisasi listArsip
        listArsip = new ArrayList<>();
        loadMockupDataArsip();

        // Jalankan Inisialisasi Seluruh Fitur
        initLogikaDashboard();
        initLogikaHitungTarget();
        initLogikaSimulasiSemester();
        initLogikaProgressAkademik();
        initLogikaArsipNilai();

        // Mengatur Aksi Pindah Halaman Bottom Navigation Bar
        setupBottomNavListener();

        // Setup Tombol Back Global di Setiap Halaman Kembali ke Dashboard
        setupTombolBackGlobal();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Otomatis refresh data dashboard setiap kali user membuka/kembali ke halaman utama
        initLogikaDashboard();
    }

    private void loadMockupDataArsip() {
        // 1. Bersihkan list
        listArsip.clear();

        // =========================================================================
        // 🌟 SEMESTER 1 (Total: 8 Matkul, 20 SKS) -> IPS: 3.65
        // =========================================================================
        // 4 Mata Kuliah berbobot 2 SKS
        listArsip.add(new ArsipNilai("Pengantar Teknologi Informasi", 2, "A",  1, 92));
        listArsip.add(new ArsipNilai("Dasar Pemrograman",              2, "A",  1, 90));
        listArsip.add(new ArsipNilai("Pancasila dan Kewarganegaraan",   2, "A-", 1, 84));
        listArsip.add(new ArsipNilai("Bahasa Inggris Teknik",          2, "B+", 1, 81));

        // 4 Mata Kuliah berbobot 3 SKS
        listArsip.add(new ArsipNilai("Kalkulus Dasar",                 3, "A",  1, 95));
        listArsip.add(new ArsipNilai("Matematika Diskrit",             3, "A-", 1, 86));
        listArsip.add(new ArsipNilai("Sistem Operasi",                 3, "B+", 1, 82));
        listArsip.add(new ArsipNilai("Arsitektur Komputer",            3, "B",  1, 76));

        // =========================================================================
        // 🌟 SEMESTER 2 (Total: 8 Matkul, 20 SKS) -> IPS: 3.82
        // =========================================================================
        // 4 Mata Kuliah berbobot 2 SKS
        listArsip.add(new ArsipNilai("Struktur Data & Algoritma",      2, "A",  2, 96));
        listArsip.add(new ArsipNilai("Basis Data",                     2, "A",  2, 91));
        listArsip.add(new ArsipNilai("Aljabar Linier",                 2, "A",  2, 90));
        listArsip.add(new ArsipNilai("Bahasa Indonesia Akademik",       2, "B+", 2, 80));

        // 4 Mata Kuliah berbobot 3 SKS
        listArsip.add(new ArsipNilai("Pemrograman Berorientasi Objek", 3, "A",  2, 94));
        listArsip.add(new ArsipNilai("Jaringan Komputer",              3, "A-", 2, 87));
        listArsip.add(new ArsipNilai("Rekayasa Perangkat Lunak",       3, "A-", 2, 85));
        listArsip.add(new ArsipNilai("Statistika & Probabilitas",      3, "B+", 2, 83));

        if (arsipAdapter != null) {
            arsipAdapter.updateData(listArsip);
        }

        // Sinkronisasikan ulang ke halaman dashboard dan progress biar grafiknya langsung update naik
        updateProgressDinamisDariArsip();
        hitungOtomatisKebutuhanIps();
    }

    private void setupBottomNavListener() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            int size = bottomNav.getMenu().size();
            for (int i = 0; i < size; i++) {
                bottomNav.getMenu().getItem(i).setCheckable(true);
            }

            if (id == R.id.nav_home) {
                viewFlipper.setDisplayedChild(0);
                initLogikaDashboard();
                updateDashboardGrapikDinamis();
                return true;
            } else if (id == R.id.nav_target) {
                viewFlipper.setDisplayedChild(1);
                return true;
            } else if (id == R.id.nav_simulation) {
                viewFlipper.setDisplayedChild(2);
                return true;
            } else if (id == R.id.nav_progress) {
                updateProgressDinamisDariArsip();
                viewFlipper.setDisplayedChild(3);
                return true;
            } else if (id == R.id.nav_archive) {
                viewFlipper.setDisplayedChild(4);
                return true;
            }
            return false;
        });
    }

    private void setupTombolBackGlobal() {
        View viewTarget = viewFlipper.getChildAt(1);
        View viewSimulasi = viewFlipper.getChildAt(2);
        View viewProgress = viewFlipper.getChildAt(3);
        View viewArchive = viewFlipper.getChildAt(4);

        if (viewTarget != null) {
            View btnBack = viewTarget.findViewById(R.id.btn_back);
            if (btnBack != null) btnBack.setOnClickListener(v -> kembaliKeDashboard());
        }
        if (viewSimulasi != null) {
            View btnBack = viewSimulasi.findViewById(R.id.btn_back);
            if (btnBack != null) btnBack.setOnClickListener(v -> kembaliKeDashboard());
        }
        if (viewProgress != null) {
            View btnBack = viewProgress.findViewById(R.id.btn_back);
            if (btnBack != null) btnBack.setOnClickListener(v -> kembaliKeDashboard());
        }
        if (viewArchive != null) {
            View btnBack = viewArchive.findViewById(R.id.btn_back);
            if (btnBack != null) btnBack.setOnClickListener(v -> kembaliKeDashboard());
        }
    }

    private void kembaliKeDashboard() {
        viewFlipper.setDisplayedChild(0);
        initLogikaDashboard();
        updateDashboardGrapikDinamis();
        bottomNav.setSelectedItemId(R.id.nav_home);
    }

    // ==========================================
    //  LOGIKA 1: DASHBOARD UTAMA
    // ==========================================
    private void initLogikaDashboard() {
        View v = viewFlipper.getChildAt(0);
        if (v == null) return;

        tvWelcome = v.findViewById(R.id.tv_welcome);
        tvCurrentIpk = v.findViewById(R.id.tv_current_ipk);
        tvTargetIpkSummary = v.findViewById(R.id.tv_target_ipk);
        tvTotalSksSummary = v.findViewById(R.id.tv_kebutuhan_ips);
        btnLogout = v.findViewById(R.id.btn_logout);

        androidx.cardview.widget.CardView cardAvatarDashboard = v.findViewById(R.id.card_avatar);
        ImageView ivAvatarDashboard = v.findViewById(R.id.iv_avatar_dashboard);

        menuHitungTarget = v.findViewById(R.id.menu_hitung_target);
        menuSimulasi = v.findViewById(R.id.menu_simulasi);
        menuProgress = v.findViewById(R.id.menu_progress);
        menuArsip = v.findViewById(R.id.menu_arsip);
        btnActionSimulasi = v.findViewById(R.id.btn_action_simulasi);

        dashboardLineChart = v.findViewById(R.id.line_chart);
        fabDashboardAdd = v.findViewById(R.id.fab_add);

        String namaMhs = prefs.getString("user_nama", "Khiara Davita Adzra");
        if (tvWelcome != null) {
            tvWelcome.setText("Selamat Datang, " + namaMhs + "! 👋🏻");
        }
        // 🌟 AMBIH DATA SIMPANAN FITUR HITUNG TARGET
        ipkSaatIni = prefs.getFloat("key_ipk_saat_ini", 3.45f); // 3.45f jadi nilai awal kalau belum pernah hitung
        targetIpk = prefs.getFloat("key_target_ipk", 3.60f);   // 3.60f jadi nilai awal kalau belum pernah hitung
        sksSudahDitempuh = prefs.getInt("key_sks_sudah_ditempuh", 80);
        sksSemesterDepan = prefs.getInt("key_sks_semester_depan", 20);

        if (tvCurrentIpk != null) tvCurrentIpk.setText(String.format("%.2f", ipkSaatIni));
        if (tvTargetIpkSummary != null) tvTargetIpkSummary.setText(String.format("%.2f", targetIpk));
        hitungOtomatisKebutuhanIps();

        String savedPhotoBase64 = prefs.getString("user_foto_base64", "");
        if (!savedPhotoBase64.isEmpty() && ivAvatarDashboard != null) {
            Bitmap bitmap = decodeBase64ToBitmap(savedPhotoBase64);
            if (bitmap != null) {
                ivAvatarDashboard.setImageBitmap(bitmap);
                ivAvatarDashboard.setPadding(0, 0, 0, 0);
                ivAvatarDashboard.setScaleType(ImageView.ScaleType.CENTER_CROP);
            }
        }

        if (cardAvatarDashboard != null) {
            cardAvatarDashboard.setOnClickListener(view -> showProfileDialog());
        }

        CardView cardIpkNow = v.findViewById(R.id.card_ipk_sekarang);
        CardView cardIpkTarget = v.findViewById(R.id.card_target_ipk);

        if (cardIpkNow != null) cardIpkNow.setOnClickListener(view -> showEditAkademikDialog());
        if (cardIpkTarget != null) cardIpkTarget.setOnClickListener(view -> showEditAkademikDialog());

        if (menuHitungTarget != null) menuHitungTarget.setOnClickListener(view -> { viewFlipper.setDisplayedChild(1); bottomNav.setSelectedItemId(R.id.nav_target); });

        if (menuSimulasi != null) menuSimulasi.setOnClickListener(view -> {
            viewFlipper.setDisplayedChild(2);
            removeBottomNavSelection();
        });

        if (btnActionSimulasi != null) btnActionSimulasi.setOnClickListener(view -> {
            viewFlipper.setDisplayedChild(2);
            removeBottomNavSelection();
        });

        if (menuProgress != null) menuProgress.setOnClickListener(view -> { updateProgressDinamisDariArsip(); viewFlipper.setDisplayedChild(3); bottomNav.setSelectedItemId(R.id.nav_progress); });
        if (menuArsip != null) menuArsip.setOnClickListener(view -> { viewFlipper.setDisplayedChild(4); bottomNav.setSelectedItemId(R.id.nav_archive); });

        if (fabDashboardAdd != null) {
            fabDashboardAdd.setOnClickListener(view -> {
                viewFlipper.setDisplayedChild(4);
                bottomNav.setSelectedItemId(R.id.nav_archive);
            });
        }

        updateDashboardGrapikDinamis();

        if (btnLogout != null) {
            btnLogout.setOnClickListener(view -> {
                prefs.edit().putBoolean("is_logged", false).apply();
                Toast.makeText(MainActivity.this, "Berhasil Keluar Akun", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
                finish();
            });
        }
    }

    private void updateDashboardGrapikDinamis() {
        if (dashboardLineChart == null) return;

        ArrayList<Entry> dashboardEntries = new ArrayList<>();
        if (listArsip != null && !listArsip.isEmpty()) {
            int maxSemester = 1;
            for (ArsipNilai arsip : listArsip) {
                if (arsip.getSemester() > maxSemester) maxSemester = arsip.getSemester();
            }

            double[] totalMutuPerSem = new double[maxSemester + 1];
            int[] totalSksPerSem = new int[maxSemester + 1];
            for (ArsipNilai arsip : listArsip) {
                int sem = arsip.getSemester();
                totalMutuPerSem[sem] += (arsip.getSks() * konversiGradeKePoin(arsip.getGrade()));
                totalSksPerSem[sem] += arsip.getSks();
            }
            for (int i = 1; i <= maxSemester; i++) {
                if (totalSksPerSem[i] > 0) {
                    dashboardEntries.add(new Entry(i, (float) (totalMutuPerSem[i] / totalSksPerSem[i])));
                }
            }
        }

        if (dashboardEntries.isEmpty()) {
            dashboardEntries.add(new Entry(1f, 3.20f));
            dashboardEntries.add(new Entry(2f, 3.45f));
            dashboardEntries.add(new Entry(3f, 3.10f));
        }

        LineDataSet dashSet = new LineDataSet(dashboardEntries, "IPS Perkembangan");
        dashSet.setColor(Color.parseColor("#D8B4F8"));
        dashSet.setCircleColor(Color.parseColor("#D8B4F8"));
        dashSet.setLineWidth(3f);
        dashSet.setCircleRadius(4f);
        dashSet.setDrawCircleHole(true);
        dashSet.setCircleHoleColor(Color.WHITE);
        dashSet.setValueTextSize(9f);
        dashSet.setValueTextColor(Color.parseColor("#767F9E"));
        dashSet.setDrawFilled(true);
        dashSet.setFillColor(Color.parseColor("#F3E8FF"));
        dashSet.setFillAlpha(80);

        dashboardLineChart.setData(new LineData(dashSet));
        XAxis xAxisDash = dashboardLineChart.getXAxis();
        xAxisDash.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxisDash.setGranularity(1f);
        xAxisDash.setDrawGridLines(false);
        xAxisDash.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) { return "Smt " + (int) value; }
        });

        dashboardLineChart.getAxisRight().setEnabled(false);
        dashboardLineChart.getAxisLeft().setDrawGridLines(false);
        dashboardLineChart.getDescription().setEnabled(false);
        dashboardLineChart.getLegend().setEnabled(false);
        dashboardLineChart.invalidate();
    }

    private void removeBottomNavSelection() {
        int size = bottomNav.getMenu().size();
        for (int i = 0; i < size; i++) {
            bottomNav.getMenu().getItem(i).setCheckable(false);
        }
    }

    private void hitungOtomatisKebutuhanIps() {
        // 🌟 RUMUS MATEMATIKA
        // Mencari total bobot mutu yang sudah dikumpulkan sekarang
        double mutuSaatIni = ipkSaatIni * sksSudahDitempuh;

        // Total SKS setelah ditambah beban semester depan
        int totalSksMendatang = sksSudahDitempuh + sksSemesterDepan;

        // Berapa IPS minimal yang dibutuhkan di semester depan agar IPK akumulatif naik jadi targetIpk
        double kebutuhanIpsNext = ((targetIpk * totalSksMendatang) - mutuSaatIni) / sksSemesterDepan;

        // Batasan logika sistem agar angka tetap masuk akal di rentang skala 4.00
        if (kebutuhanIpsNext > 4.00) {
            kebutuhanIpsNext = 4.00;
        } else if (kebutuhanIpsNext < 0) {
            kebutuhanIpsNext = 0.00;
        }

        int semesterDepan = semesterSaatIni + 1;
        if (tvTotalSksSummary != null) {
            tvTotalSksSummary.setText(String.format("Butuh IPS %.2f Di Semester Berikutnya", kebutuhanIpsNext));
        }
    }

    private void showEditAkademikDialog() {
        // Inflate layout XML dialog_edit_akademik
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_edit_akademik, null);

        com.google.android.material.textfield.TextInputEditText etIpk = dialogView.findViewById(R.id.et_edit_ipk);
        com.google.android.material.textfield.TextInputEditText etTarget = dialogView.findViewById(R.id.et_edit_target);
        com.google.android.material.textfield.TextInputEditText etSem = dialogView.findViewById(R.id.et_edit_semester);

        etIpk.setText(String.valueOf(ipkSaatIni));
        etTarget.setText(String.valueOf(targetIpk));
        etSem.setText(String.valueOf(semesterSaatIni));

        // Buat Dialog
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle("Update Kondisi Akademik")
                .setView(dialogView)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    try {
                        // Ambil data baru dan update
                        ipkSaatIni = Double.parseDouble(etIpk.getText().toString());
                        targetIpk = Double.parseDouble(etTarget.getText().toString());
                        semesterSaatIni = Integer.parseInt(etSem.getText().toString());

                        // Refresh tampilan dashboard
                        if (tvCurrentIpk != null) tvCurrentIpk.setText(String.format("%.2f", ipkSaatIni));
                        if (tvTargetIpkSummary != null) tvTargetIpkSummary.setText(String.format("%.2f", targetIpk));

                        // Jalankan ulang logika perhitungan
                        hitungOtomatisKebutuhanIps();
                        Toast.makeText(this, "Data akademik diperbarui!", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        Toast.makeText(this, "Gagal memproses input!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void showEditGradeDialog(ArsipNilai item, int positionInAsli) {
        // 1. Inflate layout XML dialog
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_edit_grade, null);

        TextView tvTitle = dialogView.findViewById(R.id.tv_dialog_title);
        EditText etName = dialogView.findViewById(R.id.et_dialog_subject_name);
        EditText etSks = dialogView.findViewById(R.id.et_dialog_sks);
        EditText etSem = dialogView.findViewById(R.id.et_dialog_semester);
        EditText etNilaiAngka = dialogView.findViewById(R.id.et_dialog_nilai_angka);
        Spinner spGrade = dialogView.findViewById(R.id.sp_dialog_grade);
        Button btnBatal = dialogView.findViewById(R.id.btn_dialog_cancel);
        Button btnSimpan = dialogView.findViewById(R.id.btn_dialog_save);

        // 3. Ubah teks judul
        tvTitle.setText("Edit Nilai Mata Kuliah");

        // 4. Isi data lama ke input
        etName.setText(item.getNamaMatkul());
        etSks.setText(String.valueOf(item.getSks()));
        etSem.setText(String.valueOf(item.getSemester()));
        etNilaiAngka.setText(String.valueOf(item.getNilaiAngka()));

        // 5. Setup Spinner
        String[] gradeOptions = {"A", "A-", "B+", "B", "B-", "C+", "C", "D", "E"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, gradeOptions);
        spGrade.setAdapter(adapter);

        // Set posisi spinner ke nilai lama
        for (int i = 0; i < gradeOptions.length; i++) {
            if (gradeOptions[i].equals(item.getNilaiHuruf())) {
                spGrade.setSelection(i);
                break;
            }
        }

        // 6. Tampilkan Dialog
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .create();

        dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);

        // Aksi Tombol
        btnBatal.setOnClickListener(v -> dialog.dismiss());

        btnSimpan.setOnClickListener(v -> {
            try {
                // Ambil data baru
                String namaBaru = etName.getText().toString();
                int sksBaru = Integer.parseInt(etSks.getText().toString());
                int semBaru = Integer.parseInt(etSem.getText().toString());
                double nilaiAngkaBaru = Double.parseDouble(etNilaiAngka.getText().toString()); // Ambil data baru
                String gradeBaru = spGrade.getSelectedItem().toString();

                // Update item
                item.setNamaMatkul(namaBaru);
                item.setSks(sksBaru);
                item.setSemester(semBaru);
                item.setNilaiAngka(nilaiAngkaBaru); // Simpan nilai angka baru
                item.setGrade(gradeBaru);

                // Update list dan refresh adapter
                listArsip.set(positionInAsli, item);
                arsipAdapter.updateData(listArsip);
                hitungTotalIpsOtomatis();

                Toast.makeText(MainActivity.this, "Berhasil edit mata kuliah", Toast.LENGTH_SHORT).show();
                dialog.dismiss();

            } catch (NumberFormatException e) {
                Toast.makeText(MainActivity.this, "Pastikan input angka benar!", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }
    private void showAddGradeDialogModern() {
        // Inflate layout XML
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_add_grade, null);

        // Hubungkan ke ID
        TextInputEditText etName = dialogView.findViewById(R.id.et_subject_name);
        TextInputEditText etSks = dialogView.findViewById(R.id.et_subject_sks);
        TextInputEditText etSem = dialogView.findViewById(R.id.et_subject_sem);
        TextInputEditText etNilaiAngka = dialogView.findViewById(R.id.et_subject_nilai_angka); // ID baru
        Spinner spGrade = dialogView.findViewById(R.id.sp_subject_grade);
        Button btnSimpan = dialogView.findViewById(R.id.btn_simpan);

        // Setup Spinner
        String[] gradeOptions = {"A", "A-", "B+", "B", "B-", "C+", "C", "D", "E"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, gradeOptions);
        spGrade.setAdapter(adapter);

        // Tampilkan Dialog
        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(dialogView)
                .create();

        btnSimpan.setOnClickListener(v -> {
            // 1. Ambil semua data dari input
            String nama = etName.getText().toString();
            String sksStr = etSks.getText().toString();
            String semStr = etSem.getText().toString();
            String nilaiAngkaStr = etNilaiAngka.getText().toString(); // Ambil input baru
            String grade = spGrade.getSelectedItem().toString();

            // 2. Validasi supaya aplikasi tidak force close
            if (!nama.isEmpty() && !sksStr.isEmpty() && !semStr.isEmpty() && !nilaiAngkaStr.isEmpty()) {
                try {
                    int sks = Integer.parseInt(sksStr);
                    int sem = Integer.parseInt(semStr);
                    double nilaiAngka = Double.parseDouble(nilaiAngkaStr); // Konversi ke double

                    // 3. TAMBAHKAN KE LIST
                    ArsipNilai dataBaru = new ArsipNilai(nama, sks, grade, sem, (int)nilaiAngka);
                    listArsip.add(dataBaru);

                    // 4. REFRESH ADAPTER
                    if (arsipAdapter != null) {
                        arsipAdapter.updateData(listArsip);
                        hitungTotalIpsOtomatis();
                    }

                    dialog.dismiss();
                    Toast.makeText(this, "Berhasil menambah mata kuliah!", Toast.LENGTH_SHORT).show();

                } catch (NumberFormatException e) {
                    Toast.makeText(this, "Input SKS, Semester, atau Nilai Angka harus berupa angka yang benar!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Mohon lengkapi semua data!", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    // ==========================================
// LOGIKA 2: HITUNG TARGET IPK (INDEX 1)
// ==========================================
    private void initLogikaHitungTarget() {
        View v = viewFlipper.getChildAt(1);
        if (v == null) return;

        etCurrentIpk = v.findViewById(R.id.et_current_ipk);
        etCurrentSks = v.findViewById(R.id.et_current_sks);
        etSemesterSks = v.findViewById(R.id.et_semester_sks);
        etTargetIpk = v.findViewById(R.id.et_target_ipk);
        btnPresetBeasiswa = v.findViewById(R.id.btn_preset_beasiswa);
        btnPresetMagang = v.findViewById(R.id.btn_preset_magang);
        btnPresetCumlaude = v.findViewById(R.id.btn_preset_cumlaude);
        btnCalculate = v.findViewById(R.id.btn_calculate);
        cardResult = v.findViewById(R.id.card_result);
        tvRequiredIps = v.findViewById(R.id.tv_required_ips);
        tvResultStatus = v.findViewById(R.id.tv_result_status);

        ImageView ivAvatarTargetHeader = v.findViewById(R.id.iv_avatar_header);
        String savedPhotoBase64 = prefs.getString("user_foto_base64", "");
        if (!savedPhotoBase64.isEmpty() && ivAvatarTargetHeader != null) {
            Bitmap bitmap = decodeBase64ToBitmap(savedPhotoBase64);
            if (bitmap != null) {
                ivAvatarTargetHeader.setImageBitmap(bitmap);
                ivAvatarTargetHeader.setPadding(0, 0, 0, 0);
                ivAvatarTargetHeader.setScaleType(ImageView.ScaleType.CENTER_CROP);
            }
        }

        if (btnPresetBeasiswa != null) btnPresetBeasiswa.setOnClickListener(view -> etTargetIpk.setText("3.00"));
        if (btnPresetMagang != null) btnPresetMagang.setOnClickListener(view -> etTargetIpk.setText("3.25"));
        if (btnPresetCumlaude != null) btnPresetCumlaude.setOnClickListener(view -> etTargetIpk.setText("3.51"));

        if (btnCalculate != null) {
            btnCalculate.setOnClickListener(view -> {
                // Validasi
                String ipkStr = etCurrentIpk.getText().toString().trim();
                String sksStr = etCurrentSks.getText().toString().trim();
                String semSksStr = etSemesterSks.getText().toString().trim();
                String targetStr = etTargetIpk.getText().toString().trim();

                if (ipkStr.isEmpty() || sksStr.isEmpty() || semSksStr.isEmpty() || targetStr.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Semua kolom input wajib diisi terlebih dahulu!", Toast.LENGTH_SHORT).show();
                    if (cardResult != null) cardResult.setVisibility(View.GONE);
                    return;
                }

                // Jalankan hitungan jika data sudah lengkap
                jalankanHitungTargetOtomatis();
            });
        }
    }

    private void jalankanHitungTargetOtomatis() {
        try {
            String ipkStr = etCurrentIpk.getText().toString().trim();
            String sksStr = etCurrentSks.getText().toString().trim();
            String semSksStr = etSemesterSks.getText().toString().trim();
            String targetStr = etTargetIpk.getText().toString().trim();

            if (ipkStr.isEmpty() || sksStr.isEmpty() || semSksStr.isEmpty() || targetStr.isEmpty()) {
                if (cardResult != null) cardResult.setVisibility(View.GONE);
                return;
            }

            double ipkNow = Double.parseDouble(ipkStr);
            int sksDone = Integer.parseInt(sksStr);
            int sksCurrent = Integer.parseInt(semSksStr);
            double target = Double.parseDouble(targetStr);

            if (ipkNow > 4.0 || target > 4.0 || sksCurrent <= 0) {
                Toast.makeText(this, "Input tidak valid (Maksimal IPK 4.0 & SKS > 0)", Toast.LENGTH_SHORT).show();
                if (cardResult != null) cardResult.setVisibility(View.GONE);
                return;
            }

            double mutuNow = ipkNow * sksDone;
            int totalSksMendatang = sksDone + sksCurrent;
            double minimalIps = ((target * totalSksMendatang) - mutuNow) / sksCurrent;

            // SIMPAN KE SHAREDPREFERENCES
            SharedPreferences.Editor editor = prefs.edit();
            editor.putFloat("key_ipk_saat_ini", (float) ipkNow);
            editor.putFloat("key_target_ipk", (float) target);
            editor.putInt("key_semester_saat_ini", (sksDone / 20) + 1);
            editor.putInt("key_sks_sudah_ditempuh", sksDone);
            editor.putInt("key_sks_semester_depan", sksCurrent);
            editor.apply();

            // Update variabel global runtime
            ipkSaatIni = ipkNow;
            targetIpk = target;
            sksSudahDitempuh = sksDone;
            sksSemesterDepan = sksCurrent;

            if (cardResult != null) {
                cardResult.setVisibility(View.VISIBLE);
                tvRequiredIps.setVisibility(View.VISIBLE);
                tvResultStatus.setVisibility(View.VISIBLE);
            }

            if (minimalIps > 4.0) {
                tvRequiredIps.setText(String.format("%.2f", minimalIps));
                tvResultStatus.setText("Butuh IPS di luar nalar (> 4.00). Target Mustahil Terpenuhi!");
            } else if (minimalIps <= 0) {
                tvRequiredIps.setText("0.00");
                tvResultStatus.setText("Target Aman Terpenuhi! Pertahankan saja nilaimu.");
            } else {
                tvRequiredIps.setText(String.format("%.2f", minimalIps));
                tvResultStatus.setText(String.format("Kamu butuh IPS minimal %.2f di semester depan demi target IPK %.2f!", minimalIps, target));
            }
        } catch (Exception e) {
            if (cardResult != null) cardResult.setVisibility(View.GONE);
        }
    }

    // ==========================================
    // LOGIKA 3: SIMULASI SEMESTER
    // ==========================================
    private void initLogikaSimulasiSemester() {

        View v = viewFlipper.getChildAt(2);
        if (v == null) return;

        // 🌟 FOTO PROFIL: Muncul rapi di header halaman simulasi
        ImageView ivAvatarSimulasiHeader = v.findViewById(R.id.iv_avatar_header);
        String savedPhotoBase64 = prefs.getString("user_foto_base64", "");
        if (!savedPhotoBase64.isEmpty() && ivAvatarSimulasiHeader != null) {
            Bitmap bitmap = decodeBase64ToBitmap(savedPhotoBase64);
            if (bitmap != null) {
                ivAvatarSimulasiHeader.setImageBitmap(bitmap);
                ivAvatarSimulasiHeader.setPadding(0, 0, 0, 0);
                ivAvatarSimulasiHeader.setScaleType(ImageView.ScaleType.CENTER_CROP);
            }
        }

        // Komponen input & list simulasi
        etSubjectName = v.findViewById(R.id.et_subject_name);
        etSubjectSks = v.findViewById(R.id.et_subject_sks);
        spSubjectGrade = v.findViewById(R.id.sp_subject_grade);
        btnAddSubject = v.findViewById(R.id.btn_add_subject);
        tvSimulatedSks = v.findViewById(R.id.tv_simulated_sks);
        tvSimulatedIps = v.findViewById(R.id.tv_simulated_ips);
        rvSubjects = v.findViewById(R.id.rv_subjects);

        String[] grades = {"A", "A-", "B+", "B", "B-", "C+", "C", "D", "E"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, grades);
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        if (spSubjectGrade != null) spSubjectGrade.setAdapter(spinnerAdapter);

        listSimulasi = new ArrayList<>();
        simulasiAdapter = new SimulasiAdapter(listSimulasi, position -> {
            listSimulasi.remove(position);
            simulasiAdapter.notifyItemRemoved(position);
            simulasiAdapter.notifyItemRangeChanged(position, listSimulasi.size());
            hitungIpsSimulasi();
        });

        if (rvSubjects != null) {
            rvSubjects.setLayoutManager(new LinearLayoutManager(this));
            rvSubjects.setAdapter(simulasiAdapter);
        }

        if (btnAddSubject != null) {
            btnAddSubject.setOnClickListener(view -> {
                String namaMatkul = etSubjectName.getText().toString().trim();
                String sksStr = etSubjectSks.getText().toString().trim();
                String nilaiHuruf = spSubjectGrade.getSelectedItem().toString();

                if (namaMatkul.isEmpty() || sksStr.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Nama MK dan SKS wajib diisi!", Toast.LENGTH_SHORT).show();
                    return;
                }

                int bobotSks = Integer.parseInt(sksStr);
                listSimulasi.add(new MatkulSimulasi(namaMatkul, bobotSks, nilaiHuruf));
                simulasiAdapter.notifyDataSetChanged();
                hitungIpsSimulasi();

                etSubjectName.setText("");
                etSubjectSks.setText("");
                etSubjectName.requestFocus();
            });
        }

        // 🌟
        View.OnFocusChangeListener softInputFixer = (view, hasFocus) -> {
            if (hasFocus) {
                // Ketika EditText diklik/fokus, ubah mode ke SOFT_INPUT_ADJUST_PAN biar nav bawah ngumpet di balik keyboard
                getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
            } else {
                // Ketika selesai input, balikin mode resize normal bawaan aplikasi
                getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }
        };

        if (etSubjectName != null) etSubjectName.setOnFocusChangeListener(softInputFixer);
        if (etSubjectSks != null) etSubjectSks.setOnFocusChangeListener(softInputFixer);
    }
    private void hitungIpsSimulasi() {
        int totalSks = 0;
        double totalBobotMutu = 0.0;

        for (MatkulSimulasi mk : listSimulasi) {
            int sks = mk.getSks();
            totalSks += sks;
            totalBobotMutu += (sks * konversiGradeKePoin(mk.getGrade()));
        }

        if (tvSimulatedSks != null) tvSimulatedSks.setText("Total SKS: " + totalSks);
        if (tvSimulatedIps != null) {
            tvSimulatedIps.setText(totalSks > 0 ? String.format("%.2f", totalBobotMutu / totalSks) : "0.00");
        }
    }

    // ==========================================
    // LOGIKA 4: PROGRESS AKADEMIK
    // ==========================================
    private void initLogikaProgressAkademik() {
        View v = viewFlipper.getChildAt(3);
        if (v == null) return;

        lineChart = v.findViewById(R.id.line_chart);
        tvHighestIps = v.findViewById(R.id.tv_highest_ips);
        tvLowestIps = v.findViewById(R.id.tv_lowest_ips);
        tvTotalSubjects = v.findViewById(R.id.tv_total_subjects);
        tvTargetStatus = v.findViewById(R.id.tv_target_status);

        // 🌟 LOGIKA TOMBOL TARGET CAPAIAN DENGAN INDEKS 1 🌟
        android.widget.Button btnTargetCapaian = v.findViewById(R.id.btn_target_capaian);
        if (btnTargetCapaian != null) {
            btnTargetCapaian.setOnClickListener(new android.view.View.OnClickListener() {
                @Override
                public void onClick(android.view.View androidView) {

                    viewFlipper.setDisplayedChild(1);
                }
            });
        }

        updateProgressDinamisDariArsip();
    }

    private void updateProgressDinamisDariArsip() {

        View v = viewFlipper.getChildAt(3);
        if (v == null || listArsip == null) return;

        tvHighestIps = v.findViewById(R.id.tv_highest_ips);
        tvLowestIps = v.findViewById(R.id.tv_lowest_ips);
        tvTotalSubjects = v.findViewById(R.id.tv_total_subjects);
        tvTargetStatus = v.findViewById(R.id.tv_target_status);
        lineChart = v.findViewById(R.id.line_chart);

        // 🌟
        ImageView ivAvatarProgressHeader = v.findViewById(R.id.iv_avatar_header);
        String savedPhotoBase64 = prefs.getString("user_foto_base64", "");
        if (!savedPhotoBase64.isEmpty() && ivAvatarProgressHeader != null) {
            Bitmap bitmap = decodeBase64ToBitmap(savedPhotoBase64);
            if (bitmap != null) {
                ivAvatarProgressHeader.setImageBitmap(bitmap);
                ivAvatarProgressHeader.setPadding(0, 0, 0, 0);
                ivAvatarProgressHeader.setScaleType(ImageView.ScaleType.CENTER_CROP);
            }
        }

        // 🌟 BAGIAN BARU
        LinearLayout containerMatkulTop = v.findViewById(R.id.container_matkul_teratas);
        if (containerMatkulTop != null) {
            containerMatkulTop.removeAllViews(); // Bersihkan sisa data lama
        }

        // Loop dinamis
        if (!listArsip.isEmpty() && containerMatkulTop != null) {
            boolean adaMatkulA = false;
            android.view.LayoutInflater inflater = android.view.LayoutInflater.from(v.getContext());

            for (ArsipNilai arsip : listArsip) {
                if (arsip.getGrade() != null && arsip.getGrade().equalsIgnoreCase("A")) {
                    adaMatkulA = true;

                    View itemView = inflater.inflate(R.layout.item_matkul_top, containerMatkulTop, false);

                    TextView tvName = itemView.findViewById(R.id.tv_item_name);
                    TextView tvLetter = itemView.findViewById(R.id.tv_item_letter);
                    TextView tvScore = itemView.findViewById(R.id.tv_item_score);
                    TextView tvTag = itemView.findViewById(R.id.tv_item_tag);
                    ProgressBar progressBar = itemView.findViewById(R.id.pb_item_progress);

                    // Set data dinamis dari objek arsip nilai
                    if (tvName != null) tvName.setText(arsip.getNamaMatkul());
                    if (tvLetter != null) tvLetter.setText(arsip.getGrade());
                    if (tvScore != null) tvScore.setText("Skor: " + (int)arsip.getSkorNumerik() + "/100");
                    if (progressBar != null) progressBar.setProgress((int) arsip.getSkorNumerik());

                    // Set Tag Otomatis (Math jika mengandung nama kalkulus/matematika, sisanya IT/Comp)
                    if (tvTag != null) {
                        String namaLower = arsip.getNamaMatkul().toLowerCase();
                        if (namaLower.contains("kalkulus") || namaLower.contains("matematika") || namaLower.contains("math")) {
                            tvTag.setText("Math");
                        } else {
                            tvTag.setText("Comp");
                        }
                    }

                    containerMatkulTop.addView(itemView);
                }
            }

            // Jika setelah di-looping ternyata tidak ada mata kuliah bernilai A sama sekali
            if (!adaMatkulA) {
                TextView tvEmpty = new TextView(v.getContext());
                tvEmpty.setText("Belum ada mata kuliah dengan nilai A.");
                tvEmpty.setTextColor(Color.GRAY);
                tvEmpty.setTextSize(14);
                tvEmpty.setGravity(android.view.Gravity.CENTER);
                tvEmpty.setPadding(0, 30, 0, 30);
                containerMatkulTop.addView(tvEmpty);
            }
        }

        int maxSemester = 1;
        for (ArsipNilai arsip : listArsip) {
            if (arsip.getSemester() > maxSemester) {
                maxSemester = arsip.getSemester();
            }
        }

        double[] totalMutuPerSem = new double[maxSemester + 1];
        int[] totalSksPerSem = new int[maxSemester + 1];

        for (ArsipNilai arsip : listArsip) {
            int sem = arsip.getSemester();
            totalMutuPerSem[sem] += (arsip.getSks() * konversiGradeKePoin(arsip.getGrade()));
            totalSksPerSem[sem] += arsip.getSks();
        }

        ArrayList<Entry> entries = new ArrayList<>();
        List<Double> listIpsValid = new ArrayList<>(); // Menyimpan IPS yang valid berurutan
        double highestIps = 0.0;
        int semesterTerbaik = 1;

        for (int i = 1; i <= maxSemester; i++) {
            if (totalSksPerSem[i] > 0) {
                double ips = totalMutuPerSem[i] / totalSksPerSem[i];
                entries.add(new Entry(i, (float) ips));
                listIpsValid.add(ips); // Masukkan ke list untuk hitung rata-rata nanti

                if (ips > highestIps) {
                    highestIps = ips;
                    semesterTerbaik = i;
                }
            }
        }

        // Dummy data
        if (entries.isEmpty()) {
            entries.add(new Entry(1f, 4.00f));
            entries.add(new Entry(2f, 3.75f));
            entries.add(new Entry(3f, 3.50f));
            listIpsValid.add(4.00);
            listIpsValid.add(3.75);
            listIpsValid.add(3.50);
            highestIps = 4.00;
            semesterTerbaik = 1;
        }

        // 1. Set data Semester Terbaik (Card Tengah)
        if (tvHighestIps != null) tvHighestIps.setText(String.format("%.2f", highestIps));
        if (tvTargetStatus != null) tvTargetStatus.setText("Semester " + semesterTerbaik + " - Teknik Informatika");

        // 2. HITUNG RATA-RATA PENINGKATAN KONSISTEN (Card Bawah)
        double totalSelisih = 0.0;
        int jumlahTransisi = 0;

        // Iterasi untuk menghitung semua lompatan tren antar semester
        for (int k = 0; k < listIpsValid.size() - 1; k++) {
            double ipsAwal = listIpsValid.get(k);
            double ipsAkhir = listIpsValid.get(k + 1);
            totalSelisih += (ipsAkhir - ipsAwal);
            jumlahTransisi++;
        }

        double rataRataPeningkatan = 0.0;
        if (jumlahTransisi > 0) {
            rataRataPeningkatan = totalSelisih / jumlahTransisi;
        }

        // 🌟 Langsung panggil ID TextView judul
        TextView tvTitleRataRata = v.findViewById(R.id.tv_title_rata_rata);

        // Set data ke Card Peningkatan/Penurunan Rata-rata (tvLowestIps) beserta judulnya
        if (tvLowestIps != null) {
            if (rataRataPeningkatan >= 0) {
                tvLowestIps.setText(String.format("+%.2f", rataRataPeningkatan));
                if (tvTitleRataRata != null) {
                    tvTitleRataRata.setText("Peningkatan Rata-rata");
                }
            } else {

                tvLowestIps.setText(String.format("%.2f", rataRataPeningkatan));
                if (tvTitleRataRata != null) {
                    tvTitleRataRata.setText("Penurunan Rata-rata");
                }
            }
        }
        if (tvTotalSubjects != null) tvTotalSubjects.setText("Per semester secara konsisten");

        // 3. Gambar Grafik LineChart
        if (lineChart != null) {
            LineDataSet set = new LineDataSet(entries, "IPS Aktual");
            set.setColor(Color.parseColor("#D8B4F8"));
            set.setCircleColor(Color.parseColor("#D8B4F8"));
            set.setLineWidth(3.5f);
            set.setCircleRadius(5f);
            set.setDrawCircleHole(true);
            set.setCircleHoleColor(Color.WHITE);
            set.setValueTextSize(10f);
            set.setValueTextColor(Color.parseColor("#767F9E"));
            set.setDrawFilled(true);
            set.setFillColor(Color.parseColor("#F3E8FF"));
            set.setFillAlpha(85);

            lineChart.setData(new LineData(set));
            XAxis xAxis = lineChart.getXAxis();
            xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
            xAxis.setGranularity(1f);
            xAxis.setDrawGridLines(false);
            xAxis.setValueFormatter(new ValueFormatter() {
                @Override
                public String getFormattedValue(float value) { return "SEM " + (int) value; }
            });

            lineChart.getAxisRight().setEnabled(false);
            lineChart.getAxisLeft().setDrawGridLines(false);
            lineChart.getDescription().setEnabled(false);
            lineChart.getLegend().setEnabled(false);
            lineChart.invalidate();
        }
    }
    // ==========================================
    // LOGIKA 5: ARSIP NILAI (INDEKS 4)
    // ==========================================
    private void initLogikaArsipNilai() {
        // Menggunakan index 4 sesuai struktur asli layout ViewFlipper saya
        View v = viewFlipper.getChildAt(4);
        if (v == null) return;

        // 🌟
        ImageView ivAvatarArsipHeader = v.findViewById(R.id.iv_avatar_header);
        String savedPhotoBase64 = prefs.getString("user_foto_base64", "");
        if (!savedPhotoBase64.isEmpty() && ivAvatarArsipHeader != null) {
            Bitmap bitmap = decodeBase64ToBitmap(savedPhotoBase64);
            if (bitmap != null) {
                ivAvatarArsipHeader.setImageBitmap(bitmap);
                ivAvatarArsipHeader.setPadding(0, 0, 0, 0);
                ivAvatarArsipHeader.setScaleType(ImageView.ScaleType.CENTER_CROP);
            }
        }

        etSearch = v.findViewById(R.id.et_search);
        rvGrades = v.findViewById(R.id.rv_grades);
        fabAddGrade = v.findViewById(R.id.fab_add_grade);
        tvArchiveEmptyState = v.findViewById(R.id.tv_archive_empty_state);

        arsipAdapter = new ArsipAdapter(listArsip, new ArsipAdapter.OnActionClickListener() {
            @Override
            public void onEditClick(ArsipNilai item, int positionInAsli) {

                showEditGradeDialog(item, positionInAsli);
            }

            @Override
            public void onDeleteClick(ArsipNilai item, int positionInAsli) {
                // 1. Hapus dari list utama (listArsip)
                listArsip.remove(positionInAsli);

                // 2. Beritahu adapter agar layar direfresh
                arsipAdapter.updateData(listArsip);
                hitungTotalIpsOtomatis();

                // 3. Opsional: Berikan feedback ke user
                Toast.makeText(MainActivity.this, "Mata kuliah dihapus!", Toast.LENGTH_SHORT).show();
            }
        });

        if (rvGrades != null) {
            rvGrades.setLayoutManager(new LinearLayoutManager(this));
            rvGrades.setHasFixedSize(false);
            rvGrades.setAdapter(arsipAdapter);
        }

        if (fabAddGrade != null) {
            fabAddGrade.setOnClickListener(view -> {
                // Ganti 'showFormNilaiDialog(null, -1)'
                showAddGradeDialogModern();
            });
        }

        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    arsipAdapter.filter(s.toString());
                }
                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        checkArchiveEmptyState();
    }

    private void checkArchiveEmptyState() {
        if (tvArchiveEmptyState == null) return;
        if (listArsip == null || listArsip.isEmpty()) {
            tvArchiveEmptyState.setVisibility(View.VISIBLE);
        } else {
            tvArchiveEmptyState.setVisibility(View.GONE);
        }
    }

    private void showFormNilaiDialog(ArsipNilai existingItem, int position) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        boolean isEditMode = (existingItem != null);
        builder.setTitle(isEditMode ? "Edit Nilai Matkul" : "Tambah Nilai Matkul");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 40);

        final EditText inputNama = new EditText(this);
        inputNama.setHint("Nama Mata Kuliah");
        if (isEditMode) inputNama.setText(existingItem.getNamaMatkul());
        layout.addView(inputNama);

        final EditText inputSks = new EditText(this);
        inputSks.setHint("Jumlah SKS");
        inputSks.setInputType(InputType.TYPE_CLASS_NUMBER);
        if (isEditMode) inputSks.setText(String.valueOf(existingItem.getSks()));
        layout.addView(inputSks);

        final EditText inputSemester = new EditText(this);
        inputSemester.setHint("Semester (1-8)");
        inputSemester.setInputType(InputType.TYPE_CLASS_NUMBER);
        if (isEditMode) inputSemester.setText(String.valueOf(existingItem.getSemester()));
        layout.addView(inputSemester);

        final EditText inputSkor = new EditText(this);
        inputSkor.setHint("Skor Numerik (0-100)");
        inputSkor.setInputType(InputType.TYPE_CLASS_NUMBER);
        if (isEditMode) inputSkor.setText(String.valueOf(existingItem.getSkorNumerik()));
        layout.addView(inputSkor);

        final Spinner spinnerGrade = new Spinner(this);
        String[] grades = {"A", "A-", "B+", "B", "B-", "C+", "C", "D", "E"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, grades);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGrade.setAdapter(adapter);
        if (isEditMode) {
            int spinnerPos = adapter.getPosition(existingItem.getGrade());
            spinnerGrade.setSelection(spinnerPos);
        }
        layout.addView(spinnerGrade);

        builder.setView(layout);

        builder.setPositiveButton("Simpan", (dialog, which) -> {
            try {
                String nama = inputNama.getText().toString().trim();
                int sks = Integer.parseInt(inputSks.getText().toString().trim());
                int sem = Integer.parseInt(inputSemester.getText().toString().trim());
                int skor = Integer.parseInt(inputSkor.getText().toString().trim());
                String grade = spinnerGrade.getSelectedItem().toString();

                if (nama.isEmpty() || sem < 1 || sem > 8 || skor < 0 || skor > 100) {
                    Toast.makeText(this, "Data tidak valid atau melampaui batas!", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (isEditMode) {
                    existingItem.setNamaMatkul(nama);
                    existingItem.setSks(sks);
                    existingItem.setSemester(sem);
                    existingItem.setSkorNumerik(skor);
                    existingItem.setGrade(grade);
                } else {
                    listArsip.add(new ArsipNilai(nama, sks, grade, sem, skor));
                }

                arsipAdapter.updateData(new ArrayList<>(listArsip));
                checkArchiveEmptyState();
                updateProgressDinamisDariArsip();
                Toast.makeText(this, "Arsip Berhasil Diperbarui!", Toast.LENGTH_SHORT).show();

            } catch (Exception e) {
                Toast.makeText(this, "Gagal menyimpan data!", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Batal", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void showProfileDialog() {
        final Dialog dialog = new Dialog(MainActivity.this, android.R.style.Theme_Material_Light_NoActionBar_Fullscreen);
        dialog.setContentView(R.layout.activity_profile);

        TextView tvChangeAvatar = dialog.findViewById(R.id.tv_change_avatar);
        ivProfileAvatarInDialog = dialog.findViewById(R.id.iv_profile_avatar);
        ImageView btnCloseDialog = dialog.findViewById(R.id.btn_close_profile);

        EditText etNama = dialog.findViewById(R.id.et_profile_nama);
        EditText etNim = dialog.findViewById(R.id.et_profile_nim);
        EditText etJurusan = dialog.findViewById(R.id.et_profile_jurusan);
        EditText etKampus = dialog.findViewById(R.id.et_profile_kampus);
        EditText etTargetLulus = dialog.findViewById(R.id.et_profile_target);
        Button btnSimpanProfile = dialog.findViewById(R.id.btn_simpan_profile);

        if (etNama != null) etNama.setText(prefs.getString("user_nama", "Khiara Davita Adzra"));
        if (etNim != null) etNim.setText(prefs.getString("user_nim", "231011403069"));
        if (etJurusan != null) etJurusan.setText(prefs.getString("user_jurusan", "Teknik Informatika"));
        if (etKampus != null) etKampus.setText(prefs.getString("user_kampus", "Universitas Pamulang"));
        if (etTargetLulus != null) etTargetLulus.setText(prefs.getString("user_target_lulus", "3.5 Tahun"));

        // Reset state gambar penampung sementara setiap kali dialog dibuka kembali
        temporaryBase64Image = null;

        String savedPhotoBase64 = prefs.getString("user_foto_base64", "");
        if (!savedPhotoBase64.isEmpty() && ivProfileAvatarInDialog != null) {
            Bitmap bitmap = decodeBase64ToBitmap(savedPhotoBase64);
            if (bitmap != null) {
                ivProfileAvatarInDialog.setImageBitmap(bitmap);
                ivProfileAvatarInDialog.setPadding(0, 0, 0, 0);
                ivProfileAvatarInDialog.setScaleType(ImageView.ScaleType.CENTER_CROP);
            }
        }

        if (btnCloseDialog != null) btnCloseDialog.setOnClickListener(v -> dialog.dismiss());

        if (tvChangeAvatar != null) {
            tvChangeAvatar.setOnClickListener(v -> pickMediaContract.launch(
                    new androidx.activity.result.PickVisualMediaRequest.Builder()
                            .setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                            .build()));
        }

        if (btnSimpanProfile != null) {
            btnSimpanProfile.setOnClickListener(v -> {
                SharedPreferences.Editor editor = prefs.edit();
                String namaBaru = etNama.getText().toString().trim();
                String nimBaru = etNim.getText().toString().trim();
                String jurusanBaru = etJurusan.getText().toString().trim();
                String kampusBaru = etKampus.getText().toString().trim();
                String targetBaru = etTargetLulus.getText().toString().trim();

                if (namaBaru.isEmpty() || nimBaru.isEmpty()) {
                    Toast.makeText(this, "Nama dan NIM tidak boleh kosong!", Toast.LENGTH_SHORT).show();
                    return;
                }

                editor.putString("user_nama", namaBaru);
                editor.putString("user_nim", nimBaru);
                editor.putString("user_jurusan", jurusanBaru);
                editor.putString("user_kampus", kampusBaru);
                editor.putString("user_target_lulus", targetBaru);

                // Jika user memilih gambar baru, ambil dari string Base64 sementara yang sudah diverifikasi aman
                if (temporaryBase64Image != null) {
                    editor.putString("user_foto_base64", temporaryBase64Image);

                    // 1. Update foto di dashboard secara real-time (Index 0)
                    View dashboardView = viewFlipper.getChildAt(0);
                    if (dashboardView != null) {
                        ImageView ivAvatarDashboard = dashboardView.findViewById(R.id.iv_avatar_dashboard);
                        if (ivAvatarDashboard != null) {
                            Bitmap bitmap = decodeBase64ToBitmap(temporaryBase64Image);
                            ivAvatarDashboard.setImageBitmap(bitmap);
                            ivAvatarDashboard.setPadding(0, 0, 0, 0);
                            ivAvatarDashboard.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        }
                    }

                    // 2. Update foto di halaman Target IPK secara real-time (Index 1)
                    View targetView = viewFlipper.getChildAt(1);
                    if (targetView != null) {
                        ImageView ivAvatarTargetHeader = targetView.findViewById(R.id.iv_avatar_header);
                        if (ivAvatarTargetHeader != null) {
                            Bitmap bitmap = decodeBase64ToBitmap(temporaryBase64Image);
                            ivAvatarTargetHeader.setImageBitmap(bitmap);
                            ivAvatarTargetHeader.setPadding(0, 0, 0, 0);
                            ivAvatarTargetHeader.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        }
                    }

                    // 3. Update foto di halaman Progress secara real-time (Index 2)
                    View progressView = viewFlipper.getChildAt(2);
                    if (progressView != null) {
                        ImageView ivAvatarProgressHeader = progressView.findViewById(R.id.iv_avatar_header);
                        if (ivAvatarProgressHeader != null) {
                            Bitmap bitmap = decodeBase64ToBitmap(temporaryBase64Image);
                            ivAvatarProgressHeader.setImageBitmap(bitmap);
                            ivAvatarProgressHeader.setPadding(0, 0, 0, 0);
                            ivAvatarProgressHeader.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        }
                    }

                    // 4. Update foto di halaman Arsip Nilai secara real-time (Index 4)
                    View arsipView = viewFlipper.getChildAt(4);
                    if (arsipView != null) {
                        ImageView ivAvatarArsipHeader = arsipView.findViewById(R.id.iv_avatar_header);
                        if (ivAvatarArsipHeader != null) {
                            Bitmap bitmap = decodeBase64ToBitmap(temporaryBase64Image);
                            ivAvatarArsipHeader.setImageBitmap(bitmap);
                            ivAvatarArsipHeader.setPadding(0, 0, 0, 0);
                            ivAvatarArsipHeader.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        }
                    }

                    // 🌟
                    View simulasiView = viewFlipper.getChildAt(5);
                    if (simulasiView != null) {
                        ImageView ivAvatarSimulasiHeader = simulasiView.findViewById(R.id.iv_avatar_header);
                        if (ivAvatarSimulasiHeader != null) {
                            Bitmap bitmap = decodeBase64ToBitmap(temporaryBase64Image);
                            ivAvatarSimulasiHeader.setImageBitmap(bitmap);
                            ivAvatarSimulasiHeader.setPadding(0, 0, 0, 0);
                            ivAvatarSimulasiHeader.setScaleType(ImageView.ScaleType.CENTER_CROP);
                        }
                    }
                }
                editor.apply();

                if (tvWelcome != null) {
                    tvWelcome.setText("Selamat Datang, " + namaBaru + "! 👋🏻");
                }

                Toast.makeText(MainActivity.this, "Profil berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                temporaryBase64Image = null;
                dialog.dismiss();
            });
        }
        dialog.show();
    }

    private void hitungTotalIpsOtomatis() {
        double totalBobot = 0;
        int totalSks = 0;

        for (ArsipNilai item : listArsip) {
            // Panggil fungsi
            double poin = konversiGradeKePoin(item.getNilaiHuruf());

            totalBobot += (poin * item.getSks());
            totalSks += item.getSks();
        }

        double ipkSementara = (totalSks == 0) ? 0 : (totalBobot / totalSks);

        // Update TextView di layar
        TextView tvIpk = findViewById(R.id.tv_ipk_sementara);
        tvIpk.setText(String.format("%.2f", ipkSementara));

        TextView tvSks = findViewById(R.id.tv_total_sks);
        tvSks.setText("Total " + totalSks + " SKS");
    }

    private double konversiGradeKePoin(String grade) {
        if (grade == null) return 0.0;
        switch (grade.toUpperCase().trim()) {
            case "A":  return 4.00;
            case "A-": return 3.75;
            case "B+": return 3.50;
            case "B":  return 3.00;
            case "B-": return 2.75;
            case "C+": return 2.50;
            case "C":  return 2.00;
            case "D":  return 1.00;
            case "E":  return 0.00;
            default:   return 0.00;
        }
    }

    private String encodeUriToBase64(Uri imageUri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 50, baos);
            return Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private Bitmap decodeBase64ToBitmap(String base64Str) {
        try {
            byte[] decodedBytes = Base64.decode(base64Str, Base64.DEFAULT);
            return BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}