package com.example.a2022_271501.views;

import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.a2022_271501.R;
import com.example.a2022_271501.utils.helper.GalleryHandler;
import com.example.a2022_271501.utils.model.Oglas;
import com.squareup.picasso.Picasso;

import org.json.JSONObject;

public class EditOglasActivity extends AppCompatActivity {

    private EditText editNaslov, editOpis, editCena, editLokacija;
    private ImageView ivSlika;
    private Button saveChangesButton, cancelButton;

    private Oglas oglas;
    private Uri izabranaSlikaUri = null;
    private GalleryHandler galleryHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_oglas);

        ivSlika = findViewById(R.id.ivSlika);
        editNaslov = findViewById(R.id.editNaslov);
        editOpis = findViewById(R.id.editOpis);
        editCena = findViewById(R.id.editCena);
        editLokacija = findViewById(R.id.editLokacija);
        saveChangesButton = findViewById(R.id.saveChangesButton);
        cancelButton = findViewById(R.id.cancelButton);

        oglas = (Oglas) getIntent().getSerializableExtra("oglas");

        if (oglas != null) {
            editNaslov.setText(oglas.getNaslov());
            editOpis.setText(oglas.getOpis());
            editCena.setText(String.valueOf(oglas.getCena()));
            editLokacija.setText(oglas.getLokacija());


            SharedPreferences prefs = getSharedPreferences("OglasPrefs", MODE_PRIVATE);
            String localImage = prefs.getString("localOglasImage_" + oglas.getId(), null);

            if (localImage != null) {
                Picasso.get().load(localImage).placeholder(R.drawable.car_placeholder).into(ivSlika);
            } else if (oglas.getPutanjaSlike() != null && !oglas.getPutanjaSlike().isEmpty()) {
                String putanja = oglas.getPutanjaSlike();
                if (putanja.startsWith("http")) {
                    Picasso.get().load(putanja).placeholder(R.drawable.car_placeholder).into(ivSlika);
                } else {
                    Picasso.get().load("http://10.0.2.2:5000/static/slike/" + putanja)
                            .placeholder(R.drawable.car_placeholder).into(ivSlika);
                }
            } else {
                ivSlika.setImageResource(R.drawable.car_placeholder);
            }
        }

        galleryHandler = new GalleryHandler(this) {
            @Override
            protected void onImageSelected(Uri imageUri) {
                izabranaSlikaUri = imageUri;
                Picasso.get().load(izabranaSlikaUri).placeholder(R.drawable.car_placeholder).into(ivSlika);
            }
        };
        galleryHandler.attachGalleryClickListener(ivSlika);

        cancelButton.setOnClickListener(v -> finish());

        saveChangesButton.setOnClickListener(v -> {
            String noviNaslov = editNaslov.getText().toString();
            String noviOpis = editOpis.getText().toString();
            String novaCena = editCena.getText().toString();
            String novaLokacija = editLokacija.getText().toString();

            oglas.setNaslov(noviNaslov);
            oglas.setOpis(noviOpis);
            oglas.setCena(Double.parseDouble(novaCena));
            oglas.setLokacija(novaLokacija);

            String url = "http://10.0.2.2:5000/api/ads/" + oglas.getId();

            try {
                JSONObject body = new JSONObject();
                body.put("naslov", noviNaslov);
                body.put("opis", noviOpis);
                body.put("cena", Double.parseDouble(novaCena));
                body.put("lokacija", novaLokacija);

                if (izabranaSlikaUri != null) {
                    body.put("putanja", izabranaSlikaUri.toString());
                    oglas.setPutanjaSlike(izabranaSlikaUri.toString());


                    getSharedPreferences("OglasPrefs", MODE_PRIVATE)
                            .edit()
                            .putString("localOglasImage_" + oglas.getId(), izabranaSlikaUri.toString())
                            .apply();
                }

                JsonObjectRequest request = new JsonObjectRequest(Request.Method.PUT, url, body,
                        response -> {
                            Toast.makeText(EditOglasActivity.this, "Oglas izmenjen!", Toast.LENGTH_SHORT).show();
                            setResult(RESULT_OK);
                            finish();
                        },
                        error -> Toast.makeText(EditOglasActivity.this, "Greška pri izmeni oglasa", Toast.LENGTH_SHORT).show());

                Volley.newRequestQueue(this).add(request);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}
