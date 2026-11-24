package com.skrahl.basketstatistics.repository;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.skrahl.basketstatistics.model.Jugador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class JugadorRepositorio {
    private static final String COLLECTION_NAME = "jugadores";
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public interface OperacionCallback {
        void onExito();
        void onError(String mensaje);
    }

    public interface ListaCallback {
        void onExito(List<Jugador> jugadores);
        void onError(String mensaje);
    }

    public void guardar(Jugador jugador, OperacionCallback callback) {
        if (jugador.getId() == null || jugador.getId().isEmpty()) {
            String nuevoId = db.collection(COLLECTION_NAME).document().getId();
            jugador.setId(nuevoId);
        }

        db.collection(COLLECTION_NAME)
                .document(jugador.getId())
                .set(jugador)
                .addOnSuccessListener(unused -> callback.onExito())
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void obtenerPorUsuario(String uid, ListaCallback callback) {
        db.collection(COLLECTION_NAME)
                .whereEqualTo("uid", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Jugador> lista = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Jugador jugador = doc.toObject(Jugador.class);
                        if (jugador.getId() == null || jugador.getId().isEmpty()) {
                            jugador.setId(doc.getId());
                        }
                        lista.add(jugador);
                    }
                    Collections.sort(lista, Comparator.comparingInt(Jugador::getDorsal));
                    callback.onExito(lista);
                })
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public void eliminar(String id, OperacionCallback callback) {
        db.collection(COLLECTION_NAME)
                .document(id)
                .delete()
                .addOnSuccessListener(unused -> callback.onExito())
                .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }
}