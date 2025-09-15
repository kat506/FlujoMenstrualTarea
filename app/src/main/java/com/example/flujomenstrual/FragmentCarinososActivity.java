package com.example.flujomenstrual;

import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

public class FragmentCarinososActivity extends Fragment {

    EditText etCarinoso;
    MaterialButton btnPedir, btnNuevoPedido;
    TextView tvEstado;
    CardView responseCard;
    HandlerThread handlerThread;
    Handler workerHandler;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_fragment_carinosos, container, false);

        etCarinoso = v.findViewById(R.id.etCarinoso);
        btnPedir = v.findViewById(R.id.btnPedir);
        btnNuevoPedido = v.findViewById(R.id.btnNuevoPedido);
        tvEstado = v.findViewById(R.id.tvEstado);
        responseCard = v.findViewById(R.id.response_card);

        responseCard.setVisibility(View.GONE);

        // Creamos un HandlerThread con su propio Looper
        handlerThread = new HandlerThread("PedidosThread");
        handlerThread.start();
        Looper looper = handlerThread.getLooper();
        workerHandler = new Handler(looper);

        btnPedir.setOnClickListener(view -> {
            String pedido = etCarinoso.getText().toString().trim();
            if (pedido.isEmpty()) {
                tvEstado.setText("Por favor escribe tu pedido.");
                responseCard.setVisibility(View.VISIBLE);
                return;
            }

            responseCard.setVisibility(View.VISIBLE);
            tvEstado.setText("Procesando tu pedido...");

            // Mandamos tarea al HandlerThread
            workerHandler.post(() -> {
                try {
                    Thread.sleep(2000); // simulamos tiempo de preparación
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() ->
                            tvEstado.setText("Tu cariñoso '" + pedido + "' llegará pronto 🚴‍♀️")
                    );
                }
            });
        });

        btnNuevoPedido.setOnClickListener(view -> {
            etCarinoso.setText("");
            responseCard.setVisibility(View.GONE);
        });

        return v;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handlerThread.quit();
    }
}
