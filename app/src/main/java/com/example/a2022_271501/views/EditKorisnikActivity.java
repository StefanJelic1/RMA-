package com.example.a2022_271501.views;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.a2022_271501.R;
import com.example.a2022_271501.utils.model.Korisnik;
import com.google.android.material.textfield.TextInputEditText;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

public class EditKorisnikActivity extends AppCompatActivity {

    private TextInputEditText editIme, editPrezime, editEmail, editLozinka;
    private Button buttonSacuvajIzmene, cancelButton;
    private ImageView slika;

    private Korisnik korisnik;
    private String selectedImagePath = null;

    private static final int PICK_IMAGE_REQUEST = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_korisnik);

        slika = findViewById(R.id.profileImageView);
        editIme = findViewById(R.id.editIme);
        editPrezime = findViewById(R.id.editPrezime);
        editEmail = findViewById(R.id.editEmail);
        editLozinka = findViewById(R.id.editLozinka);
        buttonSacuvajIzmene = findViewById(R.id.buttonSacuvajIzmene);
        cancelButton = findViewById(R.id.cancelButton);


        slika.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            startActivityForResult(intent, PICK_IMAGE_REQUEST);
        });

        ucitajKorisnika();

        buttonSacuvajIzmene.setOnClickListener(v -> {
            String novoIme = editIme.getText().toString().trim();
            String novoPrezime = editPrezime.getText().toString().trim();
            String noviEmail = editEmail.getText().toString().trim();
            String novaLozinka = editLozinka.getText().toString().trim();

            if (novoIme.isEmpty() || novoPrezime.isEmpty() || noviEmail.isEmpty() || novaLozinka.isEmpty()) {
                Toast.makeText(this, "Sva polja su obavezna!", Toast.LENGTH_SHORT).show();
                return;
            }

            korisnik.setIme(novoIme);
            korisnik.setPrezime(novoPrezime);
            korisnik.setEmail(noviEmail);
            korisnik.setLozinka(novaLozinka);

            sacuvajIzmeneKorisnika();
        });

        cancelButton.setOnClickListener(v -> finish());
    }

    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            selectedImagePath = imageUri.toString();


            Picasso.get()
                    .load(imageUri)
                    .error(R.drawable.baseline_account_circle_24)
                    .into(slika);


            SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("localProfileImage", selectedImagePath);
            editor.apply();


            setResult(RESULT_OK);
        }
    }

    private void ucitajKorisnika() {
        int userId = 1; // test id
        String url = "http://10.0.2.2:5000/api/users/" + userId;
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);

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

                        editIme.setText(korisnik.getIme());
                        editPrezime.setText(korisnik.getPrezime());
                        editEmail.setText(korisnik.getEmail());
                        editLozinka.setText(korisnik.getLozinka());



                        String localImage = prefs.getString("localProfileImage", null);
                        if (localImage != null) {
                            Picasso.get().load(Uri.parse(localImage))
                                    .error(R.drawable.baseline_account_circle_24)
                                    .into(slika);
                        } else {
                            slika.setImageResource(R.drawable.baseline_account_circle_24);
                        }

                        String serverImage = response.optString("putanja", null);
                        if (serverImage != null && !serverImage.isEmpty()) {

                            String serverUrl = "http://10.0.2.2:5000/static/slike/" + serverImage;
                            Picasso.get().load(serverUrl)
                                    .error(R.drawable.baseline_account_circle_24)
                                    .into(slika);
                        } else {


                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        Toast.makeText(EditKorisnikActivity.this, "Greška pri učitavanju korisnika", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(EditKorisnikActivity.this, "Ne mogu da učitam korisnika", Toast.LENGTH_SHORT).show()
        );

        Volley.newRequestQueue(this).add(request);
    }

    private void sacuvajIzmeneKorisnika() {
        String url = "http://10.0.2.2:5000/api/users/" + korisnik.getId();

        try {
            JSONObject body = new JSONObject();
            body.put("ime", korisnik.getIme());
            body.put("prezime", korisnik.getPrezime());
            body.put("email", korisnik.getEmail());
            body.put("lozinka", korisnik.getLozinka());

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, body,
                    response -> {
                        Toast.makeText(EditKorisnikActivity.this, "Podaci uspešno izmenjeni!", Toast.LENGTH_SHORT).show();
                        setResult(RESULT_OK);
                        finish();
                    },
                    error -> Toast.makeText(EditKorisnikActivity.this, "Greška pri čuvanju izmena", Toast.LENGTH_SHORT).show()
            );

            Volley.newRequestQueue(this).add(request);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
