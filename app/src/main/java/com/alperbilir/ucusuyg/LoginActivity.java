package com.alperbilir.ucusuyg;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    // Arayüz elemanlarının tanımlanması
    private EditText etEmail, etPassword;
    private Button btnLogin, btnRegister;

    // Firebase Authentication yetkilendirme nesnesi
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Firebase Auth nesnesinin başlatılması
        mAuth = FirebaseAuth.getInstance();

        // XML tarafındaki görsel nesnelerin Java koduna bağlanması
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        // Giriş Yap butonuna tıklama olayı
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performLogin();
            }
        });

        // Kayıt Ol butonuna tıklama olayı
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                performRegister();
            }
        });
    }

    // Kullanıcı giriş işlemlerini kontrol eden fonksiyon
    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Alanların boş olup olmadığının kontrolü
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(LoginActivity.this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Firebase ile e-posta ve şifre doğrulaması yapılarak giriş yapılması
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // Giriş başarılı ise ana ekrana (MainActivity) yönlendirme yapılır
                        Toast.makeText(LoginActivity.this, "Giriş Başarılı!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish(); // Giriş ekranını kapatır ki geri tuşuna basınca tekrar açılmasın
                    } else {
                        // Hata durumunda kullanıcıya mesaj gösterilir
                        Toast.makeText(LoginActivity.this, "Giriş Başarısız: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    // Yeni kullanıcı kaydı oluşturan fonksiyon
    private void performRegister() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(LoginActivity.this, "Lütfen tüm alanları doldurun!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(LoginActivity.this, "Şifre en az 6 karakter olmalıdır!", Toast.LENGTH_SHORT).show();
            return;
        }

        // Firebase Authentication üzerinde yeni kullanıcı hesabı oluşturulması
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(LoginActivity.this, "Kayıt Başarılı! Giriş yapabilirsiniz.", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(LoginActivity.this, "Kayıt Başarısız: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}