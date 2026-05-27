package com.proptech.service;

import com.proptech.model.*;
import com.proptech.enums.*;
import com.proptech.exception.*;

// Proyecto PropTech Pro
// Autor: Daniel Andrés Garzón Medina

import java.util.*;

public class SistemaPropTech {
    private HashMap<String, Inmueble> inmuebles = new HashMap<>();
    private HashMap<String, Cliente> clientes = new HashMap<>();
    private HashMap<String, Asesor> asesores = new HashMap<>();

    private LinkedList<Visita> historialVisitas = new LinkedList<>();
    private LinkedList<Operacion> operaciones = new LinkedList<>();

    private Queue<Visita> visitasPendientes = new LinkedList<>();
    private Queue<Alerta> alertasPendientes = new LinkedList<>();
    private PriorityQueue<Visita> visitasPrioritarias = new PriorityQueue<>();
    private PriorityQueue<Alerta> alertasPrioritarias = new PriorityQueue<>();

    private Stack<CambioPrecio> pilaCambiosPrecio = new Stack<>();

    private TreeMap<Double, LinkedList<String>> inmueblesPorPrecio = new TreeMap<>();
    private TreeMap<Integer, LinkedList<String>> clientesPorPresupuesto = new TreeMap<>();

    private HashMap<String, Integer> frecuenciaZonas = new HashMap<>();
    private HashMap<String, Integer> frecuenciaInmuebles = new HashMap<>();

    private GrafoInteracciones grafo = new GrafoInteracciones();

    private int contadorVisitas = 1;
    private int contadorOperaciones = 1;
    private int contadorAlertas = 1;


    public void cargarDatosPrueba() {
        registrarAsesor(new Asesor("A1", "Laura Gómez", "laura.gomez@proptech.com", "Sur"));
        registrarAsesor(new Asesor("A2", "Carlos Ruiz", "carlos.ruiz@proptech.com", "Norte"));
        registrarAsesor(new Asesor("A3", "Paula Torres", "paula.torres@proptech.com", "Centro"));
        registrarAsesor(new Asesor("A4", "Miguel Herrera", "miguel.herrera@proptech.com", "Oeste"));
        registrarAsesor(new Asesor("A5", "Valentina Ríos", "valentina.rios@proptech.com", "Jamundí"));

        registrarInmueble(new Inmueble("I1001", "Calle 10 # 20-30", "Cali", "Sur", TipoInmueble.APARTAMENTO,
                Finalidad.VENTA, 185000000, 72, 3, 2, EstadoInmueble.PUBLICADO, true, "A1"));
        registrarInmueble(new Inmueble("I1002", "Carrera 85 # 14-22", "Cali", "Sur", TipoInmueble.APARTAMENTO,
                Finalidad.ARRIENDO, 1650000, 58, 2, 2, EstadoInmueble.PUBLICADO, true, "A1"));
        registrarInmueble(new Inmueble("I1003", "Av. 6N # 15-40", "Cali", "Norte", TipoInmueble.CASA,
                Finalidad.ARRIENDO, 3200000, 145, 4, 3, EstadoInmueble.PUBLICADO, true, "A2"));
        registrarInmueble(new Inmueble("I1004", "Calle 5 # 12-01", "Cali", "Centro", TipoInmueble.OFICINA,
                Finalidad.ARRIENDO, 2800000, 82, 0, 1, EstadoInmueble.PUBLICADO, true, "A3"));
        registrarInmueble(new Inmueble("I1005", "Km 4 vía Jamundí", "Jamundí", "Jamundí", TipoInmueble.LOTE,
                Finalidad.VENTA, 135000000, 320, 0, 0, EstadoInmueble.PUBLICADO, true, "A5"));
        registrarInmueble(new Inmueble("I1006", "Calle 44N # 3N-65", "Cali", "Norte", TipoInmueble.APARTAMENTO,
                Finalidad.VENTA, 420000000, 96, 3, 3, EstadoInmueble.PUBLICADO, true, "A2"));
        registrarInmueble(new Inmueble("I1007", "Carrera 2 Oeste # 7-18", "Cali", "Oeste", TipoInmueble.CASA,
                Finalidad.VENTA, 680000000, 210, 4, 4, EstadoInmueble.PUBLICADO, true, "A4"));
        registrarInmueble(new Inmueble("I1008", "Av. Roosevelt # 39-20", "Cali", "Sur", TipoInmueble.LOCAL_COMERCIAL,
                Finalidad.ARRIENDO, 4500000, 120, 0, 2, EstadoInmueble.PUBLICADO, true, "A1"));
        registrarInmueble(new Inmueble("I1009", "Zona Industrial Acopi", "Yumbo", "Industrial", TipoInmueble.BODEGA,
                Finalidad.ARRIENDO, 9500000, 620, 0, 3, EstadoInmueble.PUBLICADO, true, "A3"));
        registrarInmueble(new Inmueble("I1010", "Conjunto Reserva del Río", "Jamundí", "Jamundí", TipoInmueble.CASA,
                Finalidad.VENTA, 310000000, 118, 3, 3, EstadoInmueble.PUBLICADO, true, "A5"));
        registrarInmueble(new Inmueble("I1011", "Edificio Santa Mónica", "Cali", "Norte", TipoInmueble.OFICINA,
                Finalidad.VENTA, 390000000, 74, 0, 1, EstadoInmueble.PUBLICADO, true, "A2"));
        registrarInmueble(new Inmueble("I1012", "Ciudad Jardín", "Cali", "Sur", TipoInmueble.CASA,
                Finalidad.VENTA, 920000000, 260, 5, 5, EstadoInmueble.PUBLICADO, true, "A1"));

        registrarCliente(new Cliente("C1001", "Daniel Andrés Garzón Medina", "daniel.garzon@email.com", "3004567890",
                TipoCliente.VIP, 220000000, "Sur", TipoInmueble.APARTAMENTO, Finalidad.VENTA,
                2, EstadoBusqueda.ACTIVA));
        registrarCliente(new Cliente("C1002", "María Fernanda Pérez", "maria.perez@email.com", "3112223344",
                TipoCliente.NORMAL, 3500000, "Norte", TipoInmueble.CASA, Finalidad.ARRIENDO,
                3, EstadoBusqueda.ACTIVA));
        registrarCliente(new Cliente("C1003", "Andrés Felipe López", "andres.lopez@email.com", "3225556677",
                TipoCliente.NORMAL, 3000000, "Centro", TipoInmueble.OFICINA, Finalidad.ARRIENDO,
                0, EstadoBusqueda.EXPLORANDO));
        registrarCliente(new Cliente("C1004", "Constructora Horizonte S.A.S.", "compras@horizonte.com", "6025551010",
                TipoCliente.EMPRESA, 10000000, "Industrial", TipoInmueble.BODEGA, Finalidad.ARRIENDO,
                0, EstadoBusqueda.ACTIVA));
        registrarCliente(new Cliente("C1005", "Juan Sebastián Morales", "juan.morales@email.com", "3158881122",
                TipoCliente.VIP, 700000000, "Oeste", TipoInmueble.CASA, Finalidad.VENTA,
                4, EstadoBusqueda.NEGOCIANDO));
        registrarCliente(new Cliente("C1006", "Camila Rodríguez", "camila.rodriguez@email.com", "3017778899",
                TipoCliente.NORMAL, 1800000, "Sur", TipoInmueble.APARTAMENTO, Finalidad.ARRIENDO,
                2, EstadoBusqueda.ACTIVA));
        registrarCliente(new Cliente("C1007", "Inversiones Pacífico Ltda.", "gerencia@pacifico.com", "6024445566",
                TipoCliente.EMPRESA, 500000000, "Norte", TipoInmueble.OFICINA, Finalidad.VENTA,
                0, EstadoBusqueda.ACTIVA));
        registrarCliente(new Cliente("C1008", "Sofía Martínez", "sofia.martinez@email.com", "3109998877",
                TipoCliente.NORMAL, 330000000, "Jamundí", TipoInmueble.CASA, Finalidad.VENTA,
                3, EstadoBusqueda.ACTIVA));

        agendarVisita("C1001", "I1001", "2026-05-27", "09:00", 5);
        agendarVisita("C1001", "I1002", "2026-05-27", "10:30", 4);
        agendarVisita("C1002", "I1003", "2026-05-28", "11:00", 3);
        agendarVisita("C1003", "I1004", "2026-05-28", "14:00", 2);
        agendarVisita("C1004", "I1009", "2026-05-29", "08:30", 5);
        agendarVisita("C1005", "I1007", "2026-05-29", "16:00", 5);
        agendarVisita("C1006", "I1002", "2026-05-30", "09:30", 3);
        agendarVisita("C1007", "I1011", "2026-05-30", "15:00", 4);
        agendarVisita("C1008", "I1010", "2026-06-01", "10:00", 4);

        registrarFavorito("C1001", "I1001");
        registrarFavorito("C1001", "I1002");
        registrarFavorito("C1005", "I1007");
        registrarFavorito("C1007", "I1011");
        registrarFavorito("C1008", "I1010");

        registrarOperacion("I1003", "C1002", "2026-05-31", TipoOperacion.ARRIENDO, 3100000, EstadoOperacion.CERRADA);
        registrarOperacion("I1004", "C1003", "2026-06-01", TipoOperacion.ARRIENDO, 2700000, EstadoOperacion.EN_PROCESO);
    }

    public boolean registrarInmueble(Inmueble inmueble) {
        if (inmuebles.containsKey(inmueble.getCodigo())) return false;
        inmuebles.put(inmueble.getCodigo(), inmueble);
        agregarIndicePrecio(inmueble.getPrecio(), inmueble.getCodigo());
        Asesor asesor = asesores.get(inmueble.getAsesorId());
        if (asesor != null) asesor.agregarInmueble(inmueble.getCodigo());
        return true;
    }

    public boolean registrarCliente(Cliente cliente) {
        if (clientes.containsKey(cliente.getIdentificacion())) return false;
        clientes.put(cliente.getIdentificacion(), cliente);
        int presupuestoEntero = (int) cliente.getPresupuesto();
        clientesPorPresupuesto.putIfAbsent(presupuestoEntero, new LinkedList<>());
        clientesPorPresupuesto.get(presupuestoEntero).add(cliente.getIdentificacion());
        return true;
    }

    public boolean registrarAsesor(Asesor asesor) {
        if (asesores.containsKey(asesor.getIdentificacion())) return false;
        asesores.put(asesor.getIdentificacion(), asesor);
        return true;
    }

    public boolean eliminarInmueble(String codigo) {
        Inmueble inmueble = inmuebles.remove(codigo);
        if (inmueble == null) return false;
        eliminarIndicePrecio(inmueble.getPrecio(), codigo);
        return true;
    }

    public Inmueble buscarInmueble(String codigo) { return inmuebles.get(codigo); }
    public Cliente buscarCliente(String id) { return clientes.get(id); }

    public String agendarVisita(String clienteId, String inmuebleCodigo, String fecha, String hora, int prioridad) {
        Cliente cliente = clientes.get(clienteId);
        Inmueble inmueble = inmuebles.get(inmuebleCodigo);

        if (cliente == null || inmueble == null) return "No se puede agendar: cliente o inmueble inexistente.";
        if (!inmueble.isDisponible()) return "No se puede agendar: inmueble no disponible.";

        String id = "V" + contadorVisitas++;
        Visita visita = new Visita(id, clienteId, inmuebleCodigo, fecha, hora,
                inmueble.getAsesorId(), EstadoVisita.PENDIENTE, prioridad);

        historialVisitas.add(visita);
        visitasPendientes.add(visita);
        visitasPrioritarias.add(visita);
        cliente.agregarConsulta(inmuebleCodigo);
        inmueble.incrementarVisitas();

        Asesor asesor = asesores.get(inmueble.getAsesorId());
        if (asesor != null) asesor.agregarVisita(visita);

        frecuenciaZonas.put(inmueble.getZona(), frecuenciaZonas.getOrDefault(inmueble.getZona(), 0) + 1);
        frecuenciaInmuebles.put(inmuebleCodigo, frecuenciaInmuebles.getOrDefault(inmuebleCodigo, 0) + 1);
        grafo.agregarRelacionClienteInmueble(clienteId, inmuebleCodigo);

        if (prioridad >= 5) {
            generarAlerta("Visita VIP o urgente registrada para cliente " + clienteId,
                    NivelAlerta.MEDIA, "Visitas");
        }

        return "Visita agendada correctamente: " + visita;
    }

    public String procesarSiguienteVisita() {
        Visita visita = visitasPendientes.poll();
        if (visita == null) return "No hay visitas pendientes.";
        visita.setEstado(EstadoVisita.CONFIRMADA);
        return "Visita confirmada: " + visita;
    }

    public String registrarVisitaRealizada(String visitaId, String observaciones) {
        for (Visita visita : historialVisitas) {
            if (visita.getId().equalsIgnoreCase(visitaId)) {
                visita.setEstado(EstadoVisita.REALIZADA);
                visita.setObservaciones(observaciones);
                Cliente cliente = clientes.get(visita.getClienteId());
                if (cliente != null) cliente.agregarVisitado(visita.getInmuebleCodigo());
                return "Visita marcada como realizada.";
            }
        }
        return "Visita no encontrada.";
    }

    public String cambiarPrecio(String codigo, double nuevoPrecio) {
        Inmueble inmueble = inmuebles.get(codigo);
        if (inmueble == null) return "Inmueble no encontrado.";
        double precioAnterior = inmueble.getPrecio();
        pilaCambiosPrecio.push(new CambioPrecio(codigo, precioAnterior, nuevoPrecio));
        eliminarIndicePrecio(precioAnterior, codigo);
        inmueble.setPrecio(nuevoPrecio);
        agregarIndicePrecio(nuevoPrecio, codigo);
        if (inmueble.getCambiosPrecio() >= 3) {
            generarAlerta("El inmueble " + codigo + " ha cambiado de precio varias veces.",
                    NivelAlerta.ALTA, "Comportamiento inusual");
        }
        return "Precio actualizado. Cambio guardado en pila para poder deshacer.";
    }

    public String deshacerCambioPrecio() {
        if (pilaCambiosPrecio.isEmpty()) return "No hay cambios de precio para deshacer.";
        CambioPrecio cambio = pilaCambiosPrecio.pop();
        Inmueble inmueble = inmuebles.get(cambio.getCodigoInmueble());
        if (inmueble == null) return "El inmueble del cambio ya no existe.";
        eliminarIndicePrecio(inmueble.getPrecio(), inmueble.getCodigo());
        inmueble.restaurarPrecio(cambio.getPrecioAnterior());
        agregarIndicePrecio(cambio.getPrecioAnterior(), inmueble.getCodigo());
        return "Cambio deshecho: " + cambio;
    }

    public String registrarOperacion(String inmuebleCodigo, String clienteId, String fecha,
                                     TipoOperacion tipo, double valor, EstadoOperacion estado) {
        Inmueble inmueble = inmuebles.get(inmuebleCodigo);
        Cliente cliente = clientes.get(clienteId);
        if (inmueble == null || cliente == null) return "No se puede registrar operación: datos inválidos.";

        String id = "OP" + contadorOperaciones++;
        Operacion operacion = new Operacion(id, inmuebleCodigo, clienteId, inmueble.getAsesorId(),
                fecha, tipo, valor, estado);
        operaciones.add(operacion);

        if (estado == EstadoOperacion.CERRADA) {
            inmueble.setDisponible(false);
            inmueble.setEstado(tipo == TipoOperacion.VENTA ? EstadoInmueble.VENDIDO : EstadoInmueble.ARRENDADO);
            Asesor asesor = asesores.get(inmueble.getAsesorId());
            if (asesor != null) asesor.registrarCierre();
        }
        return "Operación registrada: " + operacion;
    }

    public ArrayList<Inmueble> recomendarInmuebles(String clienteId) {
        ArrayList<Inmueble> resultado = new ArrayList<>();
        Cliente cliente = clientes.get(clienteId);
        if (cliente == null) return resultado;
        for (Inmueble inmueble : inmuebles.values()) {
            if (inmueble.coincideCon(cliente.getZonaInteres(), cliente.getTipoInmuebleDeseado(),
                    cliente.getFinalidadDeseada(), cliente.getPresupuesto(), cliente.getHabitacionesMinimas())) {
                resultado.add(inmueble);
            }
        }
        if (resultado.isEmpty()) {
            for (Inmueble inmueble : inmuebles.values()) {
                boolean similar = inmueble.isDisponible()
                        && inmueble.getPrecio() <= cliente.getPresupuesto()
                        && (inmueble.getZona().equalsIgnoreCase(cliente.getZonaInteres())
                        || inmueble.getTipo() == cliente.getTipoInmuebleDeseado());
                if (similar) resultado.add(inmueble);
            }
        }
        return resultado;
    }

    public ArrayList<Inmueble> recomendarSimilaresAInmueble(String codigo) {
        ArrayList<Inmueble> resultado = new ArrayList<>();
        Inmueble base = inmuebles.get(codigo);
        if (base == null) return resultado;
        for (Inmueble inmueble : inmuebles.values()) {
            if (!inmueble.getCodigo().equals(codigo)
                    && inmueble.isDisponible()
                    && inmueble.getTipo() == base.getTipo()
                    && inmueble.getFinalidad() == base.getFinalidad()
                    && Math.abs(inmueble.getPrecio() - base.getPrecio()) <= base.getPrecio() * 0.30) {
                resultado.add(inmueble);
            }
        }
        return resultado;
    }

    public String detectarComportamientoInusual() {
        for (Inmueble inmueble : inmuebles.values()) {
            if (inmueble.getVisitas() >= 3 && inmueble.isDisponible()) {
                generarAlerta("Inmueble " + inmueble.getCodigo() + " tiene muchas visitas sin cierre.",
                        NivelAlerta.ALTA, "Demanda");
            }
            if (inmueble.getCambiosPrecio() >= 3) {
                generarAlerta("Inmueble " + inmueble.getCodigo() + " cambia de precio con frecuencia.",
                        NivelAlerta.ALTA, "Precio");
            }
        }
        for (Cliente cliente : clientes.values()) {
            if (cliente.getHistorialConsultas().size() >= 3 && cliente.getInmueblesVisitados().isEmpty()) {
                generarAlerta("Cliente " + cliente.getIdentificacion() + " consulta mucho sin visita realizada.",
                        NivelAlerta.MEDIA, "Clientes");
            }
        }
        for (Asesor asesor : asesores.values()) {
            if (asesor.getCargaVisitas() >= 3) {
                generarAlerta("Asesor " + asesor.getIdentificacion() + " tiene posible sobrecarga.",
                        NivelAlerta.MEDIA, "Asesores");
            }
        }
        return "Análisis ejecutado. Revisa el panel de alertas.";
    }

    private void generarAlerta(String descripcion, NivelAlerta nivel, String modulo) {
        Alerta alerta = new Alerta("AL" + contadorAlertas++, descripcion, nivel, modulo);
        alertasPendientes.add(alerta);
        alertasPrioritarias.add(alerta);
    }

    public ArrayList<Inmueble> filtrarInmuebles(String zona, TipoInmueble tipo, Finalidad finalidad,
                                                double precioMaximo, int habitacionesMinimas) {
        ArrayList<Inmueble> resultado = new ArrayList<>();
        for (Inmueble inmueble : inmuebles.values()) {
            if (inmueble.coincideCon(zona, tipo, finalidad, precioMaximo, habitacionesMinimas)) {
                resultado.add(inmueble);
            }
        }
        return resultado;
    }

    public ArrayList<Inmueble> consultarPorRangoPrecio(double minimo, double maximo) {
        ArrayList<Inmueble> resultado = new ArrayList<>();
        for (Map.Entry<Double, LinkedList<String>> entry : inmueblesPorPrecio.subMap(minimo, true, maximo, true).entrySet()) {
            for (String codigo : entry.getValue()) resultado.add(inmuebles.get(codigo));
        }
        return resultado;
    }

    public ArrayList<Inmueble> inmueblesOrdenadosPorPrecio() {
        ArrayList<Inmueble> resultado = new ArrayList<>();
        for (Map.Entry<Double, LinkedList<String>> entry : inmueblesPorPrecio.entrySet()) {
            for (String codigo : entry.getValue()) resultado.add(inmuebles.get(codigo));
        }
        return resultado;
    }

    public ArrayList<String> rankingZonas() {
        ArrayList<String> resultado = new ArrayList<>();
        frecuenciaZonas.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .forEach(e -> resultado.add(e.getKey() + " -> " + e.getValue() + " visitas"));
        return resultado;
    }

    public ArrayList<String> rankingInmueblesDemandados() {
        ArrayList<String> resultado = new ArrayList<>();
        frecuenciaInmuebles.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .forEach(e -> resultado.add(e.getKey() + " -> " + e.getValue() + " interacciones"));
        return resultado;
    }

    public ArrayList<Asesor> rankingAsesoresPorEfectividad() {
        ArrayList<Asesor> resultado = new ArrayList<>(asesores.values());
        resultado.sort((a, b) -> Double.compare(b.efectividad(), a.efectividad()));
        return resultado;
    }

    public ArrayList<Cliente> clientesAltaProbabilidadCierre() {
        ArrayList<Cliente> resultado = new ArrayList<>();
        for (Cliente c : clientes.values()) if (c.probabilidadCierre() >= 50) resultado.add(c);
        resultado.sort((a, b) -> Integer.compare(b.probabilidadCierre(), a.probabilidadCierre()));
        return resultado;
    }




    public boolean actualizarInmueble(Inmueble inmuebleActualizado) {
        Inmueble anterior = inmuebles.get(inmuebleActualizado.getCodigo());
        if (anterior == null) return false;

        for (int i = 0; i < anterior.getVisitas(); i++) {
            inmuebleActualizado.incrementarVisitas();
        }

        eliminarIndicePrecio(anterior.getPrecio(), anterior.getCodigo());
        inmuebles.put(inmuebleActualizado.getCodigo(), inmuebleActualizado);
        agregarIndicePrecio(inmuebleActualizado.getPrecio(), inmuebleActualizado.getCodigo());
        return true;
    }

    public String registrarFavorito(String clienteId, String inmuebleCodigo) {
        Cliente cliente = clientes.get(clienteId);
        Inmueble inmueble = inmuebles.get(inmuebleCodigo);

        if (cliente == null) return "Cliente no encontrado.";
        if (inmueble == null) return "Inmueble no encontrado.";

        cliente.agregarFavorito(inmuebleCodigo);
        cliente.agregarConsulta(inmuebleCodigo);
        grafo.agregarRelacionClienteInmueble(clienteId, inmuebleCodigo);

        return "Favorito registrado y relación agregada al grafo.";
    }

    public String historialCliente(String clienteId) {
        Cliente cliente = clientes.get(clienteId);
        if (cliente == null) return "Cliente no encontrado.";

        StringBuilder sb = new StringBuilder();
        sb.append("Historial del cliente ").append(cliente.getNombre()).append("\\n");
        sb.append("----------------------------------------\\n");
        sb.append("Favoritos: ").append(cliente.getFavoritos()).append("\\n");
        sb.append("Consultas: ").append(cliente.getHistorialConsultas()).append("\\n");
        sb.append("Visitados: ").append(cliente.getInmueblesVisitados()).append("\\n");
        sb.append("Probabilidad de cierre: ").append(cliente.probabilidadCierre()).append("%\\n");
        return sb.toString();
    }

    public String reprogramarVisita(String visitaId, String nuevaFecha, String nuevaHora) {
        for (Visita visita : historialVisitas) {
            if (visita.getId().equalsIgnoreCase(visitaId)) {
                visita.setFecha(nuevaFecha);
                visita.setHora(nuevaHora);
                visita.setEstado(EstadoVisita.REPROGRAMADA);
                return "Visita reprogramada correctamente.";
            }
        }
        return "Visita no encontrada.";
    }

    public String cancelarVisita(String visitaId, String motivo) {
        for (Visita visita : historialVisitas) {
            if (visita.getId().equalsIgnoreCase(visitaId)) {
                visita.setEstado(EstadoVisita.CANCELADA);
                visita.setObservaciones(motivo);
                visitasPendientes.remove(visita);
                visitasPrioritarias.remove(visita);
                return "Visita cancelada correctamente.";
            }
        }
        return "Visita no encontrada.";
    }

    public boolean actualizarCliente(Cliente cliente) {
        Cliente anterior = clientes.get(cliente.getIdentificacion());
        if (anterior == null) return false;

        for (String favorito : anterior.getFavoritos()) cliente.agregarFavorito(favorito);
        for (String consulta : anterior.getHistorialConsultas()) cliente.agregarConsulta(consulta);
        for (String visitado : anterior.getInmueblesVisitados()) cliente.agregarVisitado(visitado);

        clientes.put(cliente.getIdentificacion(), cliente);
        return true;
    }

    public boolean actualizarAsesor(Asesor asesor) {
        if (!asesores.containsKey(asesor.getIdentificacion())) return false;
        asesores.put(asesor.getIdentificacion(), asesor);
        return true;
    }

    public boolean eliminarCliente(String identificacion) {
        return clientes.remove(identificacion) != null;
    }

    public boolean eliminarAsesor(String identificacion) {
        return asesores.remove(identificacion) != null;
    }

    public void agregarVisitaPersistida(Visita visita) {
        historialVisitas.add(visita);

        if (visita.getEstado() == EstadoVisita.PENDIENTE) {
            visitasPendientes.add(visita);
        }

        visitasPrioritarias.add(visita);

        Cliente cliente = clientes.get(visita.getClienteId());
        if (cliente != null) {
            cliente.agregarConsulta(visita.getInmuebleCodigo());
            if (visita.getEstado() == EstadoVisita.REALIZADA) {
                cliente.agregarVisitado(visita.getInmuebleCodigo());
            }
        }

        Inmueble inmueble = inmuebles.get(visita.getInmuebleCodigo());
        if (inmueble != null) {
            frecuenciaZonas.put(inmueble.getZona(), frecuenciaZonas.getOrDefault(inmueble.getZona(), 0) + 1);
            frecuenciaInmuebles.put(inmueble.getCodigo(), frecuenciaInmuebles.getOrDefault(inmueble.getCodigo(), 0) + 1);
        }

        Asesor asesor = asesores.get(visita.getAsesorId());
        if (asesor != null) asesor.agregarVisita(visita);

        grafo.agregarRelacionClienteInmueble(visita.getClienteId(), visita.getInmuebleCodigo());
    }

    public void agregarOperacionPersistida(Operacion operacion) {
        operaciones.add(operacion);

        if (operacion.getEstadoOperacion() == EstadoOperacion.CERRADA) {
            Inmueble inmueble = inmuebles.get(operacion.getInmuebleCodigo());
            if (inmueble != null) {
                inmueble.setDisponible(false);
                if (operacion.getTipoOperacion() == TipoOperacion.VENTA) {
                    inmueble.setEstado(EstadoInmueble.VENDIDO);
                } else if (operacion.getTipoOperacion() == TipoOperacion.ARRIENDO) {
                    inmueble.setEstado(EstadoInmueble.ARRENDADO);
                }
            }
            Asesor asesor = asesores.get(operacion.getAsesorId());
            if (asesor != null) asesor.registrarCierre();
        }
    }

    public void sincronizarContadores() {
        int maxVisita = 0;
        for (Visita v : historialVisitas) {
            maxVisita = Math.max(maxVisita, extraerNumero(v.getId()));
        }
        contadorVisitas = maxVisita + 1;

        int maxOperacion = 0;
        for (Operacion op : operaciones) {
            maxOperacion = Math.max(maxOperacion, extraerNumero(op.getId()));
        }
        contadorOperaciones = maxOperacion + 1;

        int maxAlerta = 0;
        for (Alerta alerta : alertasPrioritarias) {
            maxAlerta = Math.max(maxAlerta, extraerNumero(alerta.getId()));
        }
        contadorAlertas = maxAlerta + 1;
    }

    private int extraerNumero(String texto) {
        if (texto == null) return 0;
        String soloNumeros = texto.replaceAll("[^0-9]", "");
        if (soloNumeros.isEmpty()) return 0;
        try {
            return Integer.parseInt(soloNumeros);
        } catch (Exception e) {
            return 0;
        }
    }

    public String resumenGrafo() { return grafo.resumenGrafo(); }

    public Collection<Inmueble> getInmuebles() { return inmuebles.values(); }
    public Collection<Cliente> getClientes() { return clientes.values(); }
    public Collection<Asesor> getAsesores() { return asesores.values(); }
    public LinkedList<Visita> getHistorialVisitas() { return historialVisitas; }
    public LinkedList<Operacion> getOperaciones() { return operaciones; }

    public ArrayList<Alerta> getAlertasOrdenadas() {
        return new ArrayList<>(alertasPrioritarias);
    }

    public int totalInmuebles() { return inmuebles.size(); }
    public int totalClientes() { return clientes.size(); }
    public int totalAsesores() { return asesores.size(); }
    public int totalVisitas() { return historialVisitas.size(); }
    public int totalOperaciones() { return operaciones.size(); }
    public int totalAlertas() { return alertasPrioritarias.size(); }



    public ArrayList<Cliente> clientesOrdenadosPorPresupuesto() {
        TreeMap<Double, ArrayList<Cliente>> arbol = new TreeMap<>();

        for (Cliente cliente : clientes.values()) {
            arbol.putIfAbsent(cliente.getPresupuesto(), new ArrayList<>());
            arbol.get(cliente.getPresupuesto()).add(cliente);
        }

        ArrayList<Cliente> resultado = new ArrayList<>();
        for (ArrayList<Cliente> grupo : arbol.values()) {
            resultado.addAll(grupo);
        }
        return resultado;
    }

    public ArrayList<Asesor> asesoresOrdenadosPorCierres() {
        TreeMap<Integer, ArrayList<Asesor>> arbol = new TreeMap<>();

        for (Asesor asesor : asesores.values()) {
            arbol.putIfAbsent(asesor.getCierresRealizados(), new ArrayList<>());
            arbol.get(asesor.getCierresRealizados()).add(asesor);
        }

        ArrayList<Asesor> resultado = new ArrayList<>();
        for (Integer cierres : arbol.descendingKeySet()) {
            resultado.addAll(arbol.get(cierres));
        }
        return resultado;
    }

    public ArrayList<Asesor> asesoresOrdenadosPorCargaTrabajo() {
        TreeMap<Integer, ArrayList<Asesor>> arbol = new TreeMap<>();

        for (Asesor asesor : asesores.values()) {
            arbol.putIfAbsent(asesor.getCargaVisitas(), new ArrayList<>());
            arbol.get(asesor.getCargaVisitas()).add(asesor);
        }

        ArrayList<Asesor> resultado = new ArrayList<>();
        for (Integer carga : arbol.descendingKeySet()) {
            resultado.addAll(arbol.get(carga));
        }
        return resultado;
    }

    public ArrayList<Inmueble> inmueblesOrdenadosPorArea() {
        TreeMap<Double, ArrayList<Inmueble>> arbol = new TreeMap<>();

        for (Inmueble inmueble : inmuebles.values()) {
            arbol.putIfAbsent(inmueble.getArea(), new ArrayList<>());
            arbol.get(inmueble.getArea()).add(inmueble);
        }

        ArrayList<Inmueble> resultado = new ArrayList<>();
        for (ArrayList<Inmueble> grupo : arbol.values()) {
            resultado.addAll(grupo);
        }
        return resultado;
    }

    public ArrayList<Inmueble> inmueblesOrdenadosPorDemanda() {
        TreeMap<Integer, ArrayList<Inmueble>> arbol = new TreeMap<>();

        for (Inmueble inmueble : inmuebles.values()) {
            arbol.putIfAbsent(inmueble.getVisitas(), new ArrayList<>());
            arbol.get(inmueble.getVisitas()).add(inmueble);
        }

        ArrayList<Inmueble> resultado = new ArrayList<>();
        for (Integer visitas : arbol.descendingKeySet()) {
            resultado.addAll(arbol.get(visitas));
        }
        return resultado;
    }

    public ArrayList<String> inmueblesSinVisitas() {
        ArrayList<String> resultado = new ArrayList<>();
        for (Inmueble i : inmuebles.values()) {
            if (i.getVisitas() == 0 && i.isDisponible()) {
                resultado.add(i.getCodigo() + " | " + i.getTipo() + " | " + i.getZona() + " | $" + i.getPrecio());
            }
        }
        return resultado;
    }

    public ArrayList<String> cargaTrabajoAsesores() {
        ArrayList<String> resultado = new ArrayList<>();
        asesores.values().stream()
                .sorted((a, b) -> Integer.compare(b.getCargaVisitas(), a.getCargaVisitas()))
                .forEach(a -> resultado.add(a.getIdentificacion() + " | " + a.getNombre() +
                        " | Zona: " + a.getZonaAsignada() +
                        " | Visitas: " + a.getCargaVisitas() +
                        " | Cierres: " + a.getCierresRealizados() +
                        " | Efectividad: " + String.format("%.1f", a.efectividad()) + "%"));
        return resultado;
    }


    public ArrayList<String> analizarRelacionesClientesSimilares(String clienteId) {
        ArrayList<String> resultado = new ArrayList<>();
        Cliente base = clientes.get(clienteId);
        if (base == null) {
            resultado.add("Cliente no encontrado.");
            return resultado;
        }

        resultado.add("Análisis de clientes similares para " + base.getNombre());
        resultado.add("----------------------------------------------------");

        for (Cliente otro : clientes.values()) {
            if (otro.getIdentificacion().equals(base.getIdentificacion())) continue;

            boolean similar = otro.getZonaInteres().equalsIgnoreCase(base.getZonaInteres())
                    || otro.getTipoInmuebleDeseado() == base.getTipoInmuebleDeseado()
                    || otro.getFinalidadDeseada() == base.getFinalidadDeseada();

            if (similar) {
                LinkedHashSet<String> relacionados = new LinkedHashSet<>();
                relacionados.addAll(otro.getFavoritos());
                relacionados.addAll(otro.getInmueblesVisitados());
                relacionados.addAll(otro.getHistorialConsultas());

                resultado.add("Cliente similar: " + otro.getIdentificacion() + " - " + otro.getNombre());
                resultado.add("  Coincidencias: zona=" + otro.getZonaInteres() + ", tipo=" + otro.getTipoInmuebleDeseado()
                        + ", finalidad=" + otro.getFinalidadDeseada());
                resultado.add("  Inmuebles relacionados: " + relacionados);
            }
        }

        if (resultado.size() == 2) {
            resultado.add("No se encontraron clientes similares con historial suficiente.");
        }

        return resultado;
    }

    public ArrayList<String> simularCrecimientoDemandaPorSector() {
        ArrayList<String> resultado = new ArrayList<>();
        resultado.add("Simulación de crecimiento de demanda por sector");
        resultado.add("------------------------------------------------");

        HashMap<String, Integer> conteo = new HashMap<>();
        for (Inmueble inmueble : inmuebles.values()) {
            conteo.putIfAbsent(inmueble.getZona(), 0);
        }
        for (Map.Entry<String, Integer> e : frecuenciaZonas.entrySet()) {
            conteo.put(e.getKey(), e.getValue());
        }

        ArrayList<Map.Entry<String, Integer>> lista = new ArrayList<>(conteo.entrySet());
        lista.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        for (Map.Entry<String, Integer> e : lista) {
            int actual = e.getValue();
            int proyeccionMensual = actual + Math.max(1, (int) Math.round(actual * 0.20));
            int proyeccionTrimestral = actual + Math.max(2, (int) Math.round(actual * 0.45));

            String nivel;
            if (actual >= 4) nivel = "ALTA";
            else if (actual >= 2) nivel = "MEDIA";
            else nivel = "BAJA";

            resultado.add(e.getKey() + " | actividad actual: " + actual
                    + " | proyección 1 mes: " + proyeccionMensual
                    + " | proyección 3 meses: " + proyeccionTrimestral
                    + " | tendencia: " + nivel);
        }

        return resultado;
    }

    public ArrayList<String> tableroGerencial() {
        ArrayList<String> resultado = new ArrayList<>();
        resultado.add("TABLERO GERENCIAL PROPTECH");
        resultado.add("--------------------------");
        resultado.add("Total inmuebles: " + totalInmuebles());
        resultado.add("Total clientes: " + totalClientes());
        resultado.add("Total asesores: " + totalAsesores());
        resultado.add("Total visitas: " + totalVisitas());
        resultado.add("Total operaciones: " + totalOperaciones());
        resultado.add("Total alertas: " + totalAlertas());
        resultado.add("");
        resultado.add("Zonas con actividad:");
        resultado.addAll(rankingZonas());
        resultado.add("");
        resultado.add("Inmuebles más demandados:");
        resultado.addAll(rankingInmueblesDemandados());
        resultado.add("");
        resultado.add("Carga de asesores:");
        resultado.addAll(cargaTrabajoAsesores());
        return resultado;
    }

    private void agregarIndicePrecio(double precio, String codigo) {
        inmueblesPorPrecio.putIfAbsent(precio, new LinkedList<>());
        inmueblesPorPrecio.get(precio).add(codigo);
    }

    private void eliminarIndicePrecio(double precio, String codigo) {
        if (!inmueblesPorPrecio.containsKey(precio)) return;
        inmueblesPorPrecio.get(precio).remove(codigo);
        if (inmueblesPorPrecio.get(precio).isEmpty()) inmueblesPorPrecio.remove(precio);
    }
}
