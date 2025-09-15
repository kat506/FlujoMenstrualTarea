package com.example.flujomenstrual;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class FragmentAntojosActivity extends Fragment {

    TextView tvAntojos;
    Button btnCargarAntojos, btnAgregarAntojo;
    EditText etNuevoAntojo;

    // Lista dinámica de antojos
    List<String> listaAntojos = new ArrayList<>(Arrays.asList("Chocolate", "Helado", "Pizza", "Donas"));

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_fragment_antojos, container, false);
        tvAntojos = v.findViewById(R.id.tvAntojos);
        btnCargarAntojos = v.findViewById(R.id.btnCargarAntojos);
        btnAgregarAntojo = v.findViewById(R.id.btnAgregarAntojo);
        etNuevoAntojo = v.findViewById(R.id.etNuevoAntojo);

        // Botón para agregar antojo
        btnAgregarAntojo.setOnClickListener(view -> {
            String nuevo = etNuevoAntojo.getText().toString().trim();
            if (!nuevo.isEmpty()) {
                listaAntojos.add(nuevo);
                etNuevoAntojo.setText("");
            }
        });

        // Botón para mostrar antojos usando Executor + Callable + Future
        btnCargarAntojos.setOnClickListener(view -> {
            ExecutorService executor = Executors.newSingleThreadExecutor();

            Callable<String> tarea = () -> {
                Thread.sleep(1000); // simula carga desde BD o red
                return "Antojos: " + listaAntojos;
            };

            Future<String> futuro = executor.submit(tarea);

            executor.execute(() -> {
                try {
                    String resultado = futuro.get(); // espera a que termine Callable
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> tvAntojos.setText(resultado));
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    executor.shutdown();
                }
            });
        });

        return v;
    }
}
