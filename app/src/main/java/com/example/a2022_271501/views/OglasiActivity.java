package com.example.a2022_271501.views;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.Volley;
import com.example.a2022_271501.R;
import com.example.a2022_271501.utils.adapter.OglasAdapter;
import com.example.a2022_271501.utils.model.Oglas;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class OglasiActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private OglasAdapter adapter;
    private List<Oglas> oglasi;
    private Button buttonDodajOglas;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_oglasi);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Moji Oglasi");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        userId = prefs.getInt(LoginActivity.KEY_USER_ID, -1);

        recyclerView = findViewById(R.id.recyclerViewOglasi);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        buttonDodajOglas = findViewById(R.id.buttonDodajOglas);
        buttonDodajOglas.setOnClickListener(v -> {
            Intent intent = new Intent(OglasiActivity.this, AddOglasActivity.class);
            intent.putExtra("userId", userId);
            startActivity(intent);
        });

        oglasi = new ArrayList<>();
        adapter = new OglasAdapter(this, oglasi, new OglasAdapter.ButtonClickedListener() {

            @Override
            public void onIzmeniClicked(Oglas oglas) {
                Intent intent = new Intent(OglasiActivity.this, EditOglasActivity.class);
                intent.putExtra("oglas", oglas);
                startActivity(intent);
            }

            @Override
            public void onObrisiClicked(Oglas oglas) {
                obrisiOglas(oglas);
            }

        });
        recyclerView.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        ucitajOglase();
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }

    private void ucitajOglase() {
        String url = "http://10.0.2.2:5000/api/ads";
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    oglasi.clear();
                    SharedPreferences prefs = getSharedPreferences("OglasPrefs", MODE_PRIVATE);

                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            int vlasnikId = obj.getInt("vlasnikId");
                            boolean aktivan = obj.getBoolean("aktivan");


                            if (vlasnikId == userId && aktivan) {
                                String putanjaSlike = obj.has("putanja") ? obj.getString("putanja") : null;


                                String localImageUri = prefs.getString("localOglasImage_" + obj.getInt("id"), null);

                                String fullImageUrl = "";
                                if (localImageUri != null) {
                                    fullImageUrl = localImageUri; // lokalna slika
                                } else if (putanjaSlike != null && !putanjaSlike.isEmpty()) {
                                    fullImageUrl = "http://10.0.2.2:5000/static/slike/" + putanjaSlike; // server slika
                                }

                                Oglas oglas = new Oglas(
                                        obj.getInt("id"),
                                        obj.getString("naslov"),
                                        obj.getString("opis"),
                                        obj.getDouble("cena"),
                                        obj.getString("lokacija"),
                                        vlasnikId,
                                        obj.has("datumPostavljanja") ? obj.getString("datumPostavljanja") : "",
                                        aktivan,
                                        fullImageUrl
                                );
                                oglasi.add(oglas);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                    adapter.notifyDataSetChanged();
                },
                error -> Toast.makeText(OglasiActivity.this, "Ne mogu da učitam oglase", Toast.LENGTH_SHORT).show()
        );

        queue.add(request);
    }

    private void obrisiOglas(Oglas oglas) {
        String url = "http://10.0.2.2:5000/api/ads/" + oglas.getId();
        RequestQueue queue = Volley.newRequestQueue(this);

        com.android.volley.toolbox.StringRequest deleteRequest = new com.android.volley.toolbox.StringRequest(
                Request.Method.DELETE,
                url,
                response -> {
                    Toast.makeText(OglasiActivity.this, "Oglas obrisan", Toast.LENGTH_SHORT).show();
                    ucitajOglase();
                },
                error -> Toast.makeText(OglasiActivity.this, "Ne mogu da obrišem oglas", Toast.LENGTH_SHORT).show()
        );
        queue.add(deleteRequest);
    }
}
