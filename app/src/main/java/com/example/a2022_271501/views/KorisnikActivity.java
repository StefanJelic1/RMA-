package com.example.a2022_271501.views;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.a2022_271501.R;
import com.example.a2022_271501.utils.model.Korisnik;
import com.squareup.picasso.Picasso;

public class KorisnikActivity extends AppCompatActivity {

    private TextView imeIPrezime, mail, lozinka;
    private ImageView profileImageView;
    private Button buttonIzmeniProfil;
    private Korisnik korisnik;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_korisnik);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            toolbar.getNavigationIcon().setTint(getResources().getColor(android.R.color.black));
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        imeIPrezime = findViewById(R.id.imeIPrezime);
        mail = findViewById(R.id.mail);
        lozinka = findViewById(R.id.lozinka);
        profileImageView = findViewById(R.id.profileImageView);
        buttonIzmeniProfil = findViewById(R.id.buttonIzmeniProfil);

        buttonIzmeniProfil.setOnClickListener(v -> {
            Intent intent = new Intent(KorisnikActivity.this, EditKorisnikActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        ucitajKorisnika();
    }

    private void ucitajKorisnika() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        int userId = prefs.getInt(LoginActivity.KEY_USER_ID, 1); // test id
        String url = "http://10.0.2.2:5000/api/users/" + userId;

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        korisnik = new Korisnik(
                                response.getInt("id"),
                                response.getString("ime"),
                                response.getString("prezime"),
                                response.getString("email"),
                                response.getString("lozinka")
                        );

                        imeIPrezime.setText(korisnik.getIme() + " " + korisnik.getPrezime());
                        mail.setText(korisnik.getEmail());
                        lozinka.setText("********");

                        // --- PRIKAZ LOKALNE SLIKE ILI SERVER ---
                        String localImage = prefs.getString("localProfileImage", null);
                        if (localImage != null) {
                            Picasso.get().load(Uri.parse(localImage))
                                    .error(R.drawable.baseline_account_circle_24)
                                    .into(profileImageView);
                        } else {
                            String serverImage = response.optString("putanja", null);
                            if (serverImage != null && !serverImage.isEmpty()) {
                                String serverUrl = "http://10.0.2.2:5000/static/slike/" + serverImage;
                                Picasso.get().load(serverUrl)
                                        .error(R.drawable.baseline_account_circle_24)
                                        .into(profileImageView);
                            } else {
                                profileImageView.setImageResource(R.drawable.baseline_account_circle_24);
                            }
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(KorisnikActivity.this, "Greška pri učitavanju korisnika", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(KorisnikActivity.this, "Ne mogu da učitam korisnika", Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(this).add(request);
    }
}
