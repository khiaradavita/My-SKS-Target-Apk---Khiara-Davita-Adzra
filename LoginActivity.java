package id.khiaradavita.myskstarget;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText etNim, etPassword;
    private CheckBox cbRememberMe;
    private Button btnLogin;
    private TextView tvRegisterLink; // 🌟 TAMBAHKAN INI
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. Inisialisasi SharedPreferences untuk mengecek sesi login (Remember Me)
        prefs = getSharedPreferences("SksTargetPrefs", Context.MODE_PRIVATE);
        if (prefs.getBoolean("is_logged", false)) {
            startActivity(new Intent(LoginActivity.this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        // 2. Menghubungkan komponen XML Layout dengan objek Java
        etNim = findViewById(R.id.et_nim);
        etPassword = findViewById(R.id.et_password);
        cbRememberMe = findViewById(R.id.cb_remember_me);
        btnLogin = findViewById(R.id.btn_login);

        // 🌟 PASTIKAN ID tv_register_link ini sesuai dengan yang ada di activity_login.xml
        tvRegisterLink = findViewById(R.id.tv_contact_biro);

        // 🌟 AKSI KLIK: Pindah ke halaman pendaftaran
        if (tvRegisterLink != null) {
            tvRegisterLink.setOnClickListener(v -> {
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            });
        }

        // 3. Logika Interaksi ketika tombol login ditekan
        btnLogin.setOnClickListener(v -> {
            String nimInput = etNim.getText().toString().trim();
            String passwordInput = etPassword.getText().toString().trim();

            // Validasi field input kosong
            if (nimInput.isEmpty()) {
                etNim.setError("NIM tidak boleh kosong!");
                etNim.requestFocus();
                return;
            }

            if (passwordInput.isEmpty()) {
                etPassword.setError("Password tidak boleh kosong!");
                etPassword.requestFocus();
                return;
            }

            // 🌟 4. AMBIL DATA DARI SHAREDPREFERENCES (Akun hasil register)
            String savedNim = prefs.getString("saved_nim", "");
            String savedPw = prefs.getString("saved_password", "");

            // 🌟 5. VERIFIKASI KREDENSIAL YANG SUDAH DIPERBAIKI (PISAH JALUR) 🌟
            boolean loginSukses = false;

            if (nimInput.equals("231011403069") && passwordInput.equals("123")) {
                loginSukses = true;
            }

            else if (nimInput.equals(savedNim) && passwordInput.equals(savedPw) && !savedNim.isEmpty()) {
                loginSukses = true;
            }

            if (loginSukses) {

                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("user_nim", nimInput);

                // Set nama secara dinamis agar sesuai dengan akun yang masuk
                if (nimInput.equals("231011403069")) {
                    editor.putString("user_nama", "Khiara Davita Adzra"); //
                } else {
                    editor.putString("user_nama", "User Baru Target SKS");
                }

                // Menyimpan status centang 'Remember Me'
                if (cbRememberMe.isChecked()) {
                    editor.putBoolean("is_logged", true);
                } else {
                    editor.putBoolean("is_logged", false);
                }
                editor.apply();

                // Notifikasi sukses dan perpindahan intent halaman
                Toast.makeText(LoginActivity.this, "Login Berhasil! Selamat Datang", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                startActivity(intent);
                finish();

            } else {
                // Notifikasi jika kredensial salah, password tidak match, atau belum buat akun
                Toast.makeText(LoginActivity.this, "NIM atau Password salah / belum terdaftar!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}