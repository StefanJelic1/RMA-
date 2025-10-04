package com.example.a2022_271501.views;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.SearchView;
import android.widget.TextView;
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
import com.example.a2022_271501.utils.adapter.OglasNeregAdapter;
import com.example.a2022_271501.utils.model.Oglas;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private TextView tvUserName;
    private RecyclerView recyclerView;
    private OglasNeregAdapter adapter;
    private List<Oglas> oglasi;
    private SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);


        tvUserName = findViewById(R.id.tvUserName);
        recyclerView = findViewById(R.id.recyclerViewOglasiNereg);
        searchView = findViewById(R.id.searchViewOglasi);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));


        oglasi = new ArrayList<>();
        adapter = new OglasNeregAdapter(this, oglasi);
        recyclerView.setAdapter(adapter);


        ucitajOglase();
        prikaziKorisnika();


        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                adapter.getFilter().filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return false;
            }
        });


        tvUserName.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
            boolean isLoggedIn = prefs.getBoolean(LoginActivity.KEY_USER_LOGGED_IN, false);

            if (isLoggedIn) {
                showUserMenu(v);
            } else {
                startActivity(new Intent(MainActivity.this, LoginActivity.class));
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        prikaziKorisnika();
        ucitajOglase();
    }

    private void prikaziKorisnika() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean(LoginActivity.KEY_USER_LOGGED_IN, false);
        tvUserName.setText(isLoggedIn ? prefs.getString(LoginActivity.KEY_USER_NAME, "") : "Login");
    }

    private void showUserMenu(android.view.View anchor) {
        android.widget.PopupMenu popupMenu = new android.widget.PopupMenu(this, anchor);
        popupMenu.getMenuInflater().inflate(R.menu.korisnik_navigation_menu, popupMenu.getMenu());

        popupMenu.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.menu_profile) {
                startActivity(new Intent(MainActivity.this, KorisnikActivity.class));
                return true;
            } else if (id == R.id.menu_oglasi) {
                startActivity(new Intent(MainActivity.this, OglasiActivity.class));
                return true;
            } else if (id == R.id.menu_logOut) {
                SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
                prefs.edit().clear().apply();
                startActivity(new Intent(MainActivity.this, MainActivity.class)
                        .setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK));
                finish();
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    private void ucitajOglase() {
        String url = "http://10.0.2.2:5000/api/ads";
        RequestQueue queue = Volley.newRequestQueue(this);

        JsonArrayRequest request = new JsonArrayRequest(Request.Method.GET, url, null,
                response -> {
                    oglasi.clear();
                    for (int i = 0; i < response.length(); i++) {
                        try {
                            JSONObject obj = response.getJSONObject(i);
                            boolean aktivan = obj.getBoolean("aktivan");

                            if (aktivan) {
                                SharedPreferences prefs = getSharedPreferences("OglasPrefs", MODE_PRIVATE);
                                String putanjaSlike = obj.has("putanja") ? obj.getString("putanja") : null;
                                String localImageUri = prefs.getString("localOglasImage_" + obj.getInt("id"), null);

                                String fullImageUrl = "";
                                if (localImageUri != null) {
                                    fullImageUrl = localImageUri;
                                } else if (putanjaSlike != null && !putanjaSlike.isEmpty()) {
                                    fullImageUrl = "http://10.0.2.2:5000/static/slike/" + putanjaSlike;
                                }

                                Oglas oglas = new Oglas(
                                        obj.getInt("id"),
                                        obj.getString("naslov"),
                                        obj.getString("opis"),
                                        obj.getDouble("cena"),
                                        obj.getString("lokacija"),
                                        obj.getInt("vlasnikId"),
                                        obj.getString("datumPostavljanja"),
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
                    adapter.updateFullList(oglasi);

                },
                error -> Toast.makeText(MainActivity.this, "Ne mogu da učitam oglase", Toast.LENGTH_SHORT).show()
        );

        queue.add(request);
    }
}
