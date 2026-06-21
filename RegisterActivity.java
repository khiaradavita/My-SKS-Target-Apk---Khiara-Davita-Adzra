package id.khiaradavita.myskstarget;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText etNim, etPassword;
    private Button btnRegister;
    private ImageButton btnBack;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etNim = findViewById(R.id.et_register_nim);
        etPassword = findViewById(R.id.et_register_password);
        btnRegister = findViewById(R.id.btn_do_register);
        btnBack = findViewById(R.id.btn_back_to_login);

        prefs = getSharedPreferences("SksTargetPrefs", Context.MODE_PRIVATE);

        // Aksi Simpan Data Register (Database Ghaib)
        btnRegister.setOnClickListener(v -> {
            String nim = etNim.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (nim.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "NIM dan Password tidak boleh kosong!", Toast.LENGTH_SHORT).show();
            } else {
                // Simpan credential baru ke SharedPreferences
                prefs.edit()
                        .putString("saved_nim", nim)
                        .putString("saved_password", password)
                        .apply();

                Toast.makeText(this, "Akun Berhasil Dibuat!", Toast.LENGTH_SHORT).show();

                // Menutup Halaman Register dan kembali ke Login
                finish();
            }
        });

        // Tombol Kembali
        btnBack.setOnClickListener(v -> finish());
    }
}