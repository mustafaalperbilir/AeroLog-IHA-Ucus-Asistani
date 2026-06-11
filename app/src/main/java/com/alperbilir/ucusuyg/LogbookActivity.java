package com.alperbilir.ucusuyg;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class LogbookActivity extends AppCompatActivity {

    private EditText etDeviceName, etDuration, etNotes;
    private Button btnSaveLog, btnViewLogs;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logbook);

        etDeviceName = findViewById(R.id.etDeviceName);
        etDuration = findViewById(R.id.etDuration);
        etNotes = findViewById(R.id.etNotes);
        btnSaveLog = findViewById(R.id.btnSaveLog);
        btnViewLogs = findViewById(R.id.btnViewLogs);

        databaseReference = FirebaseDatabase.getInstance("https://ucusuyg-default-rtdb.europe-west1.firebasedatabase.app/").getReference("UcusRaporlari");

        btnSaveLog.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveFlightLog();
            }
        });

        btnViewLogs.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LogbookActivity.this, LogListActivity.class));
            }
        });
    }

    private void saveFlightLog() {
        String device = etDeviceName.getText().toString().trim();
        String duration = etDuration.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        // Önceki ekrandan (MainActivity) gelen verileri yakalıyoruz
        String sehir = getIntent().getStringExtra("sehir");
        String sicaklik = getIntent().getStringExtra("sicaklik");
        String ruzgar = getIntent().getStringExtra("ruzgar");

        if (device.isEmpty() || duration.isEmpty()) {
            Toast.makeText(this, "Lütfen cihaz modeli ve uçuş süresini girin!", Toast.LENGTH_SHORT).show();
            return;
        }

        HashMap<String, String> flightLog = new HashMap<>();
        flightLog.put("cihaz_modeli", device);
        flightLog.put("ucus_suresi", duration + " dk");
        flightLog.put("notlar", notes);

        // Hava durumu verilerini de veritabanına ekliyoruz
        flightLog.put("sehir", sehir != null ? sehir : "Belirtilmedi");
        flightLog.put("sicaklik", sicaklik != null ? sicaklik + " °C" : "Belirtilmedi");
        flightLog.put("ruzgar", ruzgar != null ? ruzgar + " m/s" : "Belirtilmedi");

        if (FirebaseAuth.getInstance().getCurrentUser() != null) {
            flightLog.put("kullanici", FirebaseAuth.getInstance().getCurrentUser().getEmail());
        }

        databaseReference.push().setValue(flightLog)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(LogbookActivity.this, "Kayıt Başarıyla Buluta Eklendi!", Toast.LENGTH_LONG).show();
                        etDeviceName.setText("");
                        etDuration.setText("");
                        etNotes.setText("");
                    } else {
                        Toast.makeText(LogbookActivity.this, "Hata oluştu!", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}