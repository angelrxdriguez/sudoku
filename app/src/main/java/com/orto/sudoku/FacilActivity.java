package com.orto.sudoku;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Locale;

public class FacilActivity extends AppCompatActivity {

    private static final String MODO = "Facil";

    private EditText[][] cells = new EditText[9][9];
    private String nombreJugador = "Jugador";

    private TextView tvInfo;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable runnable;
    private int segundos = 0;
    private boolean contando = false;

    private boolean yaGuardado = false;

    private final int[][] puzzle = {
            {0,0,5,2,6,9,7,8,1},
            {6,8,2,0,7,1,4,0,3},
            {1,0,7,8,3,4,5,6,0},
            {8,2,0,1,9,5,3,0,7},
            {3,7,4,0,8,2,0,1,5},
            {9,5,1,7,0,3,6,2,0},
            {0,1,9,3,2,6,8,7,4},
            {2,4,8,9,5,0,1,3,6},
            {7,6,3,4,1,8,0,0,9}
    };

    private final int[][] solution = {
            {4,3,5,2,6,9,7,8,1},
            {6,8,2,5,7,1,4,9,3},
            {1,9,7,8,3,4,5,6,2},
            {8,2,6,1,9,5,3,4,7},
            {3,7,4,6,8,2,9,1,5},
            {9,5,1,7,4,3,6,2,8},
            {5,1,9,3,2,6,8,7,4},
            {2,4,8,9,5,7,1,3,6},
            {7,6,3,4,1,8,2,5,9}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.facil); 

        String recibido = getIntent().getStringExtra("nombreJugador");
        if (recibido != null && !recibido.trim().isEmpty()) {
            nombreJugador = recibido.trim();
        }

        tvInfo = findViewById(R.id.tvInfo);

        GridLayout grid = findViewById(R.id.gridSudoku);
        Button btnComprobar = findViewById(R.id.btnComprobar);
        Button btnRendirse = findViewById(R.id.btnRendirse);
        Button btnVolver = findViewById(R.id.btnVolver);
        Button btnPista = findViewById(R.id.btnPista);

        crearTablero(grid);
        iniciarContador();

        btnVolver.setOnClickListener(v -> {
            pararContador();
            finish();
        });

        btnComprobar.setOnClickListener(v -> comprobar());
        btnRendirse.setOnClickListener(v -> rendirseYRellenar());
        btnPista.setOnClickListener(v -> darPista());
    }

    private void crearTablero(GridLayout grid) {
        grid.removeAllViews();
        int sizePx = dpToPx(36);

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                EditText et = new EditText(this);

                GridLayout.LayoutParams lp = new GridLayout.LayoutParams(
                        GridLayout.spec(r, 1),
                        GridLayout.spec(c, 1)
                );
                lp.width = sizePx;
                lp.height = sizePx;
                lp.setMargins(dpToPx(1), dpToPx(1), dpToPx(1), dpToPx(1));
                et.setLayoutParams(lp);

                et.setGravity(Gravity.CENTER);
                et.setTextSize(16f);
                et.setInputType(InputType.TYPE_CLASS_NUMBER);
                et.setFilters(new InputFilter[]{
                        new InputFilter.LengthFilter(1),
                        new MinMaxFilter(1, 9)
                });

                int value = puzzle[r][c];
                if (value != 0) {
                    et.setText(String.valueOf(value));
                    et.setEnabled(false);
                    et.setFocusable(false);
                }

                cells[r][c] = et;
                grid.addView(et);
            }
        }
    }

    private void iniciarContador() {
        segundos = 0;
        contando = true;
        actualizarInfo();

        runnable = new Runnable() {
            @Override
            public void run() {
                if (!contando) return;
                segundos++;
                actualizarInfo();
                handler.postDelayed(this, 1000);
            }
        };

        handler.postDelayed(runnable, 1000);
    }

    private void pararContador() {
        contando = false;
        if (runnable != null) handler.removeCallbacks(runnable);
    }

    private void actualizarInfo() {
        int min = segundos / 60;
        int sec = segundos % 60;
        String tiempo = String.format(Locale.getDefault(), "%02d:%02d", min, sec);
        tvInfo.setText("Jugador: " + nombreJugador + " | Tiempo: " + tiempo);
    }
    private void darPista() {
        int[][] actual = leerTableroActual();

        int mejorR = -1;
        int mejorC = -1;
        int mejorOpciones = 10; 

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {

                if (puzzle[r][c] != 0) continue;

                String texto = cells[r][c].getText().toString().trim();
                if (!texto.isEmpty()) continue; 

                boolean[] posibles = calcularPosibles(actual, r, c);
                int count = contarTrue(posibles);

                if (count > 0 && count < mejorOpciones) {
                    int sol = solution[r][c];
                    if (posibles[sol]) {
                        mejorOpciones = count;
                        mejorR = r;
                        mejorC = c;
                    }
                }
            }
        }

        if (mejorR == -1) {
            outer:
            for (int r = 0; r < 9; r++) {
                for (int c = 0; c < 9; c++) {
                    if (puzzle[r][c] == 0) {
                        String texto = cells[r][c].getText().toString().trim();
                        if (texto.isEmpty()) {
                            mejorR = r;
                            mejorC = c;
                            break outer;
                        }
                    }
                }
            }
        }

        if (mejorR == -1) {
            Toast.makeText(this, "No quedan casillas para pista", Toast.LENGTH_SHORT).show();
            return;
        }

        int valor = solution[mejorR][mejorC];
        cells[mejorR][mejorC].setText(String.valueOf(valor));
        cells[mejorR][mejorC].setEnabled(false);
        cells[mejorR][mejorC].setFocusable(false);

        Toast.makeText(this, "Pista usada: 1 casilla resuelta", Toast.LENGTH_SHORT).show();
    }

    private int[][] leerTableroActual() {
        int[][] t = new int[9][9];
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                String s = cells[r][c].getText().toString().trim();
                if (s.isEmpty()) t[r][c] = 0;
                else t[r][c] = Integer.parseInt(s);
            }
        }
        return t;
    }

    private boolean[] calcularPosibles(int[][] tablero, int r, int c) {
        boolean[] posibles = new boolean[10];
        for (int n = 1; n <= 9; n++) posibles[n] = true;

        for (int col = 0; col < 9; col++) {
            int v = tablero[r][col];
            if (v >= 1 && v <= 9) posibles[v] = false;
        }

        for (int fil = 0; fil < 9; fil++) {
            int v = tablero[fil][c];
            if (v >= 1 && v <= 9) posibles[v] = false;
        }

        int startR = (r / 3) * 3;
        int startC = (c / 3) * 3;
        for (int rr = startR; rr < startR + 3; rr++) {
            for (int cc = startC; cc < startC + 3; cc++) {
                int v = tablero[rr][cc];
                if (v >= 1 && v <= 9) posibles[v] = false;
            }
        }

        return posibles;
    }

    private int contarTrue(boolean[] arr) {
        int count = 0;
        for (int i = 1; i <= 9; i++) if (arr[i]) count++;
        return count;
    }

    private void rendirseYRellenar() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                if (puzzle[r][c] == 0) {
                    String s = cells[r][c].getText().toString().trim();
                    if (s.isEmpty()) {
                        cells[r][c].setText(String.valueOf(solution[r][c]));
                    }
                    cells[r][c].setEnabled(false);
                    cells[r][c].setFocusable(false);
                }
            }
        }

        pararContador();
        guardarUnaSolaVez();
        Toast.makeText(this, "Sudoku completado. Te has rendido.", Toast.LENGTH_SHORT).show();
    }

    private void comprobar() {
        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                String s = cells[r][c].getText().toString().trim();
                if (s.isEmpty()) {
                    Toast.makeText(this, "Completa todas las celdas", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        }

        for (int r = 0; r < 9; r++) {
            for (int c = 0; c < 9; c++) {
                int val = Integer.parseInt(cells[r][c].getText().toString());
                if (val != solution[r][c]) {
                    Toast.makeText(this, "Hay errores", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        }

        pararContador();
        guardarUnaSolaVez();

        TextView ganadorText = findViewById(R.id.ganadorText);
        ganadorText.setText("¡ENHORABUENA! Vuelve al menú principal");
        ganadorText.setVisibility(android.view.View.VISIBLE);

    }

    private void guardarUnaSolaVez() {
        if (yaGuardado) return;
        yaGuardado = true;
        guardarPartidaEnServidor(nombreJugador, segundos, MODO);
    }

    private void guardarPartidaEnServidor(String nombre, int tiempoSegundos, String modo) {
        new Thread(() -> {
            try {
                String urlStr = "http://10.0.2.2:3000/api/partidas";

                URL url = new URL(urlStr);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);

                JSONObject obj = new JSONObject();
                obj.put("nombre", nombre);
                obj.put("tiempo", tiempoSegundos);
                obj.put("modo", modo);

                String json = obj.toString();

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(json.getBytes("UTF-8"));
                }

                int code = conn.getResponseCode();
                conn.disconnect();

                runOnUiThread(() -> {
                    if (code == 201) {
                        Toast.makeText(this, "Partida guardada", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "No se pudo guardar (HTTP " + code + ")", Toast.LENGTH_SHORT).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(this, "Error enviando partida", Toast.LENGTH_SHORT).show()
                );
            }
        }).start();
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        pararContador();
    }

    static class MinMaxFilter implements InputFilter {
        private final int min, max;

        MinMaxFilter(int min, int max) {
            this.min = min;
            this.max = max;
        }

        @Override
        public CharSequence filter(CharSequence source, int start, int end,
                                   android.text.Spanned dest, int dstart, int dend) {
            try {
                String newVal = dest.subSequence(0, dstart)
                        + source.toString()
                        + dest.subSequence(dend, dest.length());

                if (newVal.isEmpty()) return null;

                int input = Integer.parseInt(newVal);
                if (input >= min && input <= max) return null;
            } catch (Exception ignored) { }
            return "";
        }
    }
}
