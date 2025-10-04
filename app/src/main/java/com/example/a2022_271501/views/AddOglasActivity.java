package com.example.a2022_271501.views;

import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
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

import org.json.JSONException;
import org.json.JSONObject;

public class AddOglasActivity extends AppCompatActivity {

    private EditText naslovInput, opisInput, lokacijaInput, cenaInput, vlasnikIdInput;
    private Button dodajButton, cancelButton;
    private ImageView slikaPreview;
    private Uri slikaUri;
    private GalleryHandler galleryHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_oglas);

        naslovInput = findViewById(R.id.naslovInput);
        opisInput = findViewById(R.id.opisInput);
        lokacijaInput = findViewById(R.id.lokacijaInput);
        cenaInput = findViewById(R.id.cenaInput);
        vlasnikIdInput = findViewById(R.id.vlasnikIdInput);
        dodajButton = findViewById(R.id.dodajOglasButton);
        cancelButton = findViewById(R.id.cancelButton);
        slikaPreview = findViewById(R.id.slikaPreview);

        galleryHandler = new GalleryHandler(this) {
            @Override
            protected void onImageSelected(Uri imageUri) {
                slikaUri = imageUri;
                slikaPreview.setImageURI(slikaUri);
            }
        };
        galleryHandler.attachGalleryClickListener(slikaPreview);

        dodajButton.setOnClickListener(v -> dodajOglas());
        cancelButton.setOnClickListener(v -> finish());
    }

    private void dodajOglas() {
        String naslov = naslovInput.getText().toString().trim();
        String opis = opisInput.getText().toString().trim();
        String lokacija = lokacijaInput.getText().toString().trim();
        String cenaStr = cenaInput.getText().toString().trim();
        String vlasnikIdStr = vlasnikIdInput.getText().toString().trim();

        if (TextUtils.isEmpty(naslov) || TextUtils.isEmpty(opis) || TextUtils.isEmpty(lokacija)
                || TextUtils.isEmpty(cenaStr) || TextUtils.isEmpty(vlasnikIdStr)) {
            Toast.makeText(this, "Molimo unesite sve podatke", Toast.LENGTH_SHORT).show();
            return;
        }

        double cena = Double.parseDouble(cenaStr);
        int vlasnikId = Integer.parseInt(vlasnikIdStr);

        String url = "http://10.0.2.2:5000/api/add_ad";

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("naslov", naslov);
            jsonBody.put("opis", opis);
            jsonBody.put("lokacija", lokacija);
            jsonBody.put("cena", cena);
            jsonBody.put("vlasnikId", vlasnikId);

            // URI slike čuvamo samo lokalno
            if (slikaUri != null) {
                jsonBody.put("putanja", slikaUri.toString());
            }

            JsonObjectRequest request = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                    response -> {
                        Toast.makeText(this, "Oglas dodat!", Toast.LENGTH_SHORT).show();


                        if (slikaUri != null) {
                            getSharedPreferences("OglasPrefs", MODE_PRIVATE)
                                    .edit()
                                    .putString("localOglasImage_" + response.optInt("id"), slikaUri.toString())
                                    .apply();
                        }

                        setResult(RESULT_OK);
                        finish();
                    },
                    error -> {
                        Toast.makeText(this, "Greška pri dodavanju oglasa!", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    });

            Volley.newRequestQueue(this).add(request);

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Greška pri kreiranju JSON-a!", Toast.LENGTH_SHORT).show();
        }
    }
}
