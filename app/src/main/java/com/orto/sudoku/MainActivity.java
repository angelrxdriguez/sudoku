package com.orto.sudoku;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnDificil = findViewById(R.id.btnDificil);
        Button btnFacil   = findViewById(R.id.btnFacil);
        Button btnMedio   = findViewById(R.id.btnMedio);
        TextInputEditText etNombre = findViewById(R.id.etNombre);

        btnDificil.setOnClickListener(v -> {
            String nombre = cogerNombre(etNombre);

            Intent i = new Intent(MainActivity.this, DificilActivity.class);
            i.putExtra("nombreJugador", nombre);
            startActivity(i);
        });

        btnFacil.setOnClickListener(v -> {
            String nombre = cogerNombre(etNombre);

            Intent i = new Intent(MainActivity.this, FacilActivity.class);
            i.putExtra("nombreJugador", nombre);
            startActivity(i);
        });

        btnMedio.setOnClickListener(v -> {
            String nombre = cogerNombre(etNombre);

            Intent i = new Intent(MainActivity.this, MedioActivity.class);
            i.putExtra("nombreJugador", nombre);
            startActivity(i);
        });
    }

    private String cogerNombre(TextInputEditText etNombre) {
        String nombre = "Jugador";
        if (etNombre.getText() != null) {
            String tmp = etNombre.getText().toString().trim();
            if (!tmp.isEmpty()) nombre = tmp;
        }
        return nombre;
    }
}
