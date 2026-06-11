package com.alperbilir.ucusuyg;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class LogListActivity extends AppCompatActivity {

    private ListView listViewLogs;
    private ArrayList<UcusVerisi> logList;
    private UcusAdapter adapter;
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_log_list);

        listViewLogs = findViewById(R.id.listViewLogs);
        logList = new ArrayList<>();

        // Yeni özel adaptörümüzü listeye bağlıyoruz
        adapter = new UcusAdapter(this, logList);
        listViewLogs.setAdapter(adapter);

        databaseReference = FirebaseDatabase.getInstance("https://ucusuyg-default-rtdb.europe-west1.firebasedatabase.app/").getReference("UcusRaporlari");

        fetchLogs();
    }

    private void fetchLogs() {
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                logList.clear();

                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    String cihaz = dataSnapshot.child("cihaz_modeli").getValue(String.class);
                    String sure = dataSnapshot.child("ucus_suresi").getValue(String.class);
                    String notlar = dataSnapshot.child("notlar").getValue(String.class);
                    String kullanici = dataSnapshot.child("kullanici").getValue(String.class);

                    String sehir = dataSnapshot.child("sehir").getValue(String.class);
                    String sicaklik = dataSnapshot.child("sicaklik").getValue(String.class);
                    String ruzgar = dataSnapshot.child("ruzgar").getValue(String.class);

                    String header = "📍 " + sehir + " | " + sicaklik + " | Rüzgar: " + ruzgar;

                    // Verileri model sınıfımıza ekliyoruz
                    logList.add(new UcusVerisi(header, "🚁 " + cihaz, "⏱ " + sure, "📝 " + notlar, "👤 Pilot: " + kullanici));
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LogListActivity.this, "Veriler çekilemedi!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- VERİ MODELİ SINIFI ---
    class UcusVerisi {
        String header, cihaz, sure, notlar, pilot;

        UcusVerisi(String h, String c, String s, String n, String p) {
            header = h; cihaz = c; sure = s; notlar = n; pilot = p;
        }
    }

    // --- KART TASARIMINI LİSTEYE BASAN ÖZEL ADAPTÖR ---
    class UcusAdapter extends ArrayAdapter<UcusVerisi> {
        public UcusAdapter(AppCompatActivity context, List<UcusVerisi> list) {
            super(context, 0, list);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_log_card, parent, false);
            }

            UcusVerisi veri = getItem(position);

            TextView tvHeader = convertView.findViewById(R.id.tvCardHeader);
            TextView tvDrone = convertView.findViewById(R.id.tvCardDrone);
            TextView tvSure = convertView.findViewById(R.id.tvCardDuration);
            TextView tvNotlar = convertView.findViewById(R.id.tvCardNotes);
            TextView tvPilot = convertView.findViewById(R.id.tvCardPilot);

            tvHeader.setText(veri.header);
            tvDrone.setText(veri.cihaz);
            tvSure.setText(veri.sure);
            tvNotlar.setText(veri.notlar);
            tvPilot.setText(veri.pilot);

            return convertView;
        }
    }
}