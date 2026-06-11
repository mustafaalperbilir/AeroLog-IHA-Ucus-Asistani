package com.alperbilir.ucusuyg;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

public class MainActivity extends AppCompatActivity {

    private EditText etCityName;
    private TextView tvTemp, tvWind, tvStatus;
    private Button btnCheckWeather, btnGoToLogbook;

    private final String API_KEY = "dbc869514a3d2ecdbf0243180d8247a3";

    // Diğer ekrana taşınacak veriler
    private String secilenSehir = "Belirtilmedi";
    private String anlikSicaklik = "Belirtilmedi";
    private String anlikRuzgar = "Belirtilmedi";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etCityName = findViewById(R.id.etCityName);
        tvTemp = findViewById(R.id.tvTemp);
        tvWind = findViewById(R.id.tvWind);
        tvStatus = findViewById(R.id.tvStatus);
        btnCheckWeather = findViewById(R.id.btnCheckWeather);
        btnGoToLogbook = findViewById(R.id.btnGoToLogbook);

        btnCheckWeather.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String city = etCityName.getText().toString().trim();
                if (!city.isEmpty()) {
                    secilenSehir = city; // Şehri değişkene atıyoruz
                    getWeatherData(city);
                } else {
                    Toast.makeText(MainActivity.this, "Lütfen bir şehir girin!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Verileri Intent ile 3. ekrana yolluyoruz
        btnGoToLogbook.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, LogbookActivity.class);
                intent.putExtra("sehir", secilenSehir);
                intent.putExtra("sicaklik", anlikSicaklik);
                intent.putExtra("ruzgar", anlikRuzgar);
                startActivity(intent);
            }
        });
    }

    private void getWeatherData(String city) {
        String url = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + API_KEY + "&units=metric&lang=tr";
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonObjectRequest jsonObjectRequest = new JsonObjectRequest(Request.Method.GET, url, null, new Response.Listener<JSONObject>() {
            @Override
            public void onResponse(JSONObject response) {
                try {
                    JSONObject mainObj = response.getJSONObject("main");
                    double temp = mainObj.getDouble("temp");
                    JSONObject windObj = response.getJSONObject("wind");
                    double windSpeed = windObj.getDouble("speed");

                    // Verileri diğer ekrana taşımak için değişkenlere atıyoruz
                    anlikSicaklik = String.valueOf(temp);
                    anlikRuzgar = String.valueOf(windSpeed);

                    tvTemp.setText("Sıcaklık: " + temp + " °C");
                    tvWind.setText("Rüzgar Hızı: " + windSpeed + " m/s");

                    if (windSpeed > 8.0) {
                        tvStatus.setText("DURUM: RİSKLİ (Rüzgar Şiddetli)");
                        tvStatus.setTextColor(Color.RED);
                    } else {
                        tvStatus.setText("DURUM: UÇUŞA UYGUN");
                        tvStatus.setTextColor(Color.parseColor("#4CAF50"));
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                Toast.makeText(MainActivity.this, "API henüz aktifleşmemiş veya şehir hatalı!", Toast.LENGTH_SHORT).show();
            }
        });
        queue.add(jsonObjectRequest);
    }
}