package com.proptech.service;

import com.proptech.model.*;
import com.proptech.enums.*;
import com.proptech.exception.*;

import java.util.*;

public class GrafoInteracciones {
    private HashMap<String, LinkedList<String>> adyacencias = new HashMap<>();

    public void agregarRelacionClienteInmueble(String clienteId, String inmuebleCodigo) {
        String clienteNodo = "C:" + clienteId;
        String inmuebleNodo = "I:" + inmuebleCodigo;

        adyacencias.putIfAbsent(clienteNodo, new LinkedList<>());
        adyacencias.putIfAbsent(inmuebleNodo, new LinkedList<>());

        if (!adyacencias.get(clienteNodo).contains(inmuebleNodo)) {
            adyacencias.get(clienteNodo).add(inmuebleNodo);
        }

        if (!adyacencias.get(inmuebleNodo).contains(clienteNodo)) {
            adyacencias.get(inmuebleNodo).add(clienteNodo);
        }
    }

    public LinkedList<String> obtenerRelacionesDeCliente(String clienteId) {
        return adyacencias.getOrDefault("C:" + clienteId, new LinkedList<>());
    }

    public LinkedList<String> clientesQueVieronInmueble(String inmuebleCodigo) {
        return adyacencias.getOrDefault("I:" + inmuebleCodigo, new LinkedList<>());
    }

    public String resumenGrafo() {
        StringBuilder sb = new StringBuilder();
        for (String nodo : adyacencias.keySet()) {
            sb.append(nodo).append(" -> ").append(adyacencias.get(nodo)).append("\n");
        }
        return sb.toString();
    }
}
