package com.example.a2022_271501.views;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.a2022_271501.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class RegistrationActivity extends AppCompatActivity {

    private EditText imeField, prezimeField, emailField, lozinkaField, confirmPasswordField;
    private Button registerButton, cancelButton;
    private CheckBox showPasswordCheckBox, showConfirmPasswordCheckBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);


        imeField = findViewById(R.id.imeInput);
        prezimeField = findViewById(R.id.prezimeInput);
        emailField = findViewById(R.id.emailInput2);
        lozinkaField = findViewById(R.id.lozinkaInput2);
        confirmPasswordField = findViewById(R.id.confirmPasswordEditText);
        registerButton = findViewById(R.id.registerButton);
        cancelButton = findViewById(R.id.cancelButton);
        showPasswordCheckBox = findViewById(R.id.checkBox4);
        showConfirmPasswordCheckBox = findViewById(R.id.checkBox3);


        showPasswordCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                lozinkaField.setTransformationMethod(null);
            } else {
                lozinkaField.setTransformationMethod(new PasswordTransformationMethod());
            }
        });

        showConfirmPasswordCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                confirmPasswordField.setTransformationMethod(null);
            } else {
                confirmPasswordField.setTransformationMethod(new PasswordTransformationMethod());
            }
        });


        registerButton.setOnClickListener(v -> {
            String ime = imeField.getText().toString().trim();
            String prezime = prezimeField.getText().toString().trim();
            String email = emailField.getText().toString().trim();
            String lozinka = lozinkaField.getText().toString().trim();
            String confirmLozinka = confirmPasswordField.getText().toString().trim();

            if (TextUtils.isEmpty(ime) || TextUtils.isEmpty(prezime) || TextUtils.isEmpty(email) || TextUtils.isEmpty(lozinka)) {
                Toast.makeText(this, "Molimo unesite sve podatke", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!lozinka.equals(confirmLozinka)) {
                Toast.makeText(this, "Lozinke se ne poklapaju", Toast.LENGTH_SHORT).show();
                return;
            }


            handleRegistration(ime, prezime,email, lozinka);
        });


        cancelButton.setOnClickListener(v -> finish());
    }

    private void handleRegistration(String ime, String prezime,
                                    String email, String lozinka) {

        String url = "http://10.0.2.2:5000/api/add_user";  // Promeni sa tvojim serverom

        RequestQueue queue = Volley.newRequestQueue(this);

        try {
            JSONObject jsonBody = new JSONObject();
            jsonBody.put("ime", ime);
            jsonBody.put("prezime", prezime);
            jsonBody.put("email", email);
            jsonBody.put("lozinka", lozinka);

            JsonObjectRequest postRequest = new JsonObjectRequest(Request.Method.POST, url, jsonBody,
                    response -> {
                        Toast.makeText(this, "Registracija uspešna!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(this, LoginActivity.class));
                        finish();
                    },
                    error -> {
                        Toast.makeText(this, "Greška pri registraciji!", Toast.LENGTH_SHORT).show();
                        error.printStackTrace();
                    }) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> headers = new HashMap<>();
                    headers.put("Content-Type", "application/json");
                    return headers;
                }
            };

            queue.add(postRequest);

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Greška pri kreiranju JSON-a!", Toast.LENGTH_SHORT).show();
        }
    }
}
