package com.example.flujomenstrual;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FragmentCicloActivity extends Fragment {

    TextView tvResultado;
    Button btnCalcular, btnFecha;
    EditText etCiclo, etSangrado;
    CardView resultCard;
    Calendar fechaUltimoPeriodo = Calendar.getInstance();

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_fragment_ciclo, container, false);

        tvResultado = v.findViewById(R.id.tvResultado);
        btnCalcular = v.findViewById(R.id.btnCalcular);
        btnFecha = v.findViewById(R.id.btnFecha);
        etCiclo = v.findViewById(R.id.etCiclo);
        etSangrado = v.findViewById(R.id.etSangrado);
        resultCard = v.findViewById(R.id.result_card);

        resultCard.setVisibility(View.GONE);

        // Elegir fecha
        btnFecha.setOnClickListener(view -> {
            int year = fechaUltimoPeriodo.get(Calendar.YEAR);
            int month = fechaUltimoPeriodo.get(Calendar.MONTH);
            int day = fechaUltimoPeriodo.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog picker = new DatePickerDialog(getContext(), (datePicker, y, m, d) -> {
                fechaUltimoPeriodo.set(y, m, d);
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
                btnFecha.setText("Fecha: " + sdf.format(fechaUltimoPeriodo.getTime()));
            }, year, month, day);
            picker.show();
        });

        // Calcular próximos días en segundo plano con ExecutorService
        btnCalcular.setOnClickListener(view -> {
            String cicloStr = etCiclo.getText().toString().trim();

            if (cicloStr.isEmpty()) {
                tvResultado.setText("Ingresa la duración de tu ciclo (días entre períodos)");
                resultCard.setVisibility(View.VISIBLE);
                return;
            }

            final int duracionCiclo = Integer.parseInt(cicloStr);
            final int diasSangrado;
            String sangradoStr = etSangrado.getText().toString().trim();
            if (!sangradoStr.isEmpty()) {
                diasSangrado = Integer.parseInt(sangradoStr);
            } else {
                diasSangrado = 0;
            }

            // Copia de la fecha para el hilo
            final Calendar fechaBase = (Calendar) fechaUltimoPeriodo.clone();

            ExecutorService executor = Executors.newSingleThreadExecutor();
            executor.execute(() -> {
                try {
                    Thread.sleep(1000); // simula cálculo pesado
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

                final Calendar proximoPeriodo = (Calendar) fechaBase.clone();
                proximoPeriodo.add(Calendar.DAY_OF_MONTH, duracionCiclo);

                // Construimos resultado con StringBuilder
                final StringBuilder resultado = new StringBuilder();

                Date fechaInicioDate = fechaBase.getTime();
                Date proximoPeriodoDate = proximoPeriodo.getTime();

                if (fechaInicioDate != null && proximoPeriodoDate != null) {
                    resultado.append("Inicio del período: ").append(sdf.format(fechaInicioDate)).append("\n");
                    resultado.append("Duración del sangrado: ").append(diasSangrado).append(" días\n");
                    resultado.append("Próximo período estimado: ").append(sdf.format(proximoPeriodoDate)).append("\n");
                } else {
                    resultado.append("Error al calcular las fechas.");
                }

                if (duracionCiclo < 14) {
                    resultado.append("Ciclo demasiado corto para estimar ovulación y ventana fértil.");
                } else {
                    Calendar ovulacion = (Calendar) fechaBase.clone();
                    ovulacion.add(Calendar.DAY_OF_MONTH, duracionCiclo - 14);

                    Calendar ventanaFertilInicio = (Calendar) ovulacion.clone();
                    ventanaFertilInicio.add(Calendar.DAY_OF_MONTH, -5);
                    Calendar ventanaFertilFin = (Calendar) ovulacion.clone();

                    Date ovulacionDate = ovulacion.getTime();
                    Date ventanaInicioDate = ventanaFertilInicio.getTime();
                    Date ventanaFinDate = ventanaFertilFin.getTime();

                    if (ovulacionDate != null && ventanaInicioDate != null && ventanaFinDate != null) {
                        resultado.append("Ovulación estimada: ").append(sdf.format(ovulacionDate)).append("\n");
                        resultado.append("Ventana fértil: ").append(sdf.format(ventanaInicioDate))
                                .append(" - ").append(sdf.format(ventanaFinDate));
                    }
                }

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        tvResultado.setText(resultado.toString());
                        resultCard.setVisibility(View.VISIBLE);
                    });
                }
            });

            executor.shutdown();
        });

        return v;
    }
}
