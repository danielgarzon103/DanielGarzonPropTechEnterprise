package com.proptech.persistence;

import com.proptech.enums.*;
import com.proptech.model.*;
import com.proptech.service.SistemaPropTech;

import java.io.*;
import java.util.*;

public class PersistenciaCSV {
    public static final String ARCHIVO_INMUEBLES = "inmuebles.csv";
    public static final String ARCHIVO_CLIENTES = "clientes.csv";
    public static final String ARCHIVO_ASESORES = "asesores.csv";
    public static final String ARCHIVO_VISITAS = "visitas.csv";
    public static final String ARCHIVO_OPERACIONES = "operaciones.csv";
    public static final String ARCHIVO_ALERTAS = "alertas.csv";
    public static final String ARCHIVO_GRAFO = "grafo.txt";

    public static boolean existePersistencia(File carpeta) {
        return carpeta.exists()
                && new File(carpeta, ARCHIVO_CLIENTES).exists()
                && new File(carpeta, ARCHIVO_INMUEBLES).exists()
                && new File(carpeta, ARCHIVO_ASESORES).exists();
    }

    public static void guardarSistema(SistemaPropTech sistema, File carpeta) throws IOException {
        if (!carpeta.exists()) carpeta.mkdirs();

        exportarInmuebles(sistema.getInmuebles(), new File(carpeta, ARCHIVO_INMUEBLES));
        exportarClientes(sistema.getClientes(), new File(carpeta, ARCHIVO_CLIENTES));
        exportarAsesores(sistema.getAsesores(), new File(carpeta, ARCHIVO_ASESORES));
        exportarVisitas(sistema.getHistorialVisitas(), new File(carpeta, ARCHIVO_VISITAS));
        exportarOperaciones(sistema.getOperaciones(), new File(carpeta, ARCHIVO_OPERACIONES));
        exportarAlertas(sistema.getAlertasOrdenadas(), new File(carpeta, ARCHIVO_ALERTAS));
        exportarGrafo(sistema.resumenGrafo(), new File(carpeta, ARCHIVO_GRAFO));
    }

    public static SistemaPropTech cargarSistema(File carpeta) throws IOException {
        SistemaPropTech sistema = new SistemaPropTech();

        File asesores = new File(carpeta, ARCHIVO_ASESORES);
        File clientes = new File(carpeta, ARCHIVO_CLIENTES);
        File inmuebles = new File(carpeta, ARCHIVO_INMUEBLES);
        File visitas = new File(carpeta, ARCHIVO_VISITAS);
        File operaciones = new File(carpeta, ARCHIVO_OPERACIONES);

        if (asesores.exists()) cargarAsesores(sistema, asesores);
        if (clientes.exists()) cargarClientes(sistema, clientes);
        if (inmuebles.exists()) cargarInmuebles(sistema, inmuebles);
        if (visitas.exists()) cargarVisitas(sistema, visitas);
        if (operaciones.exists()) cargarOperaciones(sistema, operaciones);

        sistema.sincronizarContadores();
        return sistema;
    }

    public static void exportarSistema(SistemaPropTech sistema, File carpeta) throws IOException {
        guardarSistema(sistema, carpeta);
    }

    private static void cargarAsesores(SistemaPropTech sistema, File archivo) throws IOException {
        List<String[]> filas = leerCSV(archivo);
        for (int i = 1; i < filas.size(); i++) {
            String[] f = filas.get(i);
            if (f.length < 4 || f[0].trim().isEmpty()) continue;
            sistema.registrarAsesor(new Asesor(f[0], f[1], f[2], f[3]));
        }
    }

    private static void cargarClientes(SistemaPropTech sistema, File archivo) throws IOException {
        List<String[]> filas = leerCSV(archivo);
        for (int i = 1; i < filas.size(); i++) {
            String[] f = filas.get(i);
            if (f.length < 11 || f[0].trim().isEmpty()) continue;
            Cliente c = new Cliente(
                    f[0],
                    f[1],
                    f[2],
                    f[3],
                    TipoCliente.valueOf(f[4]),
                    Double.parseDouble(f[5]),
                    f[6],
                    TipoInmueble.valueOf(f[7]),
                    Finalidad.valueOf(f[8]),
                    Integer.parseInt(f[9]),
                    EstadoBusqueda.valueOf(f[10])
            );

            if (f.length > 11) for (String s : separarLista(f[11])) c.agregarFavorito(s);
            if (f.length > 12) for (String s : separarLista(f[12])) c.agregarConsulta(s);
            if (f.length > 13) for (String s : separarLista(f[13])) c.agregarVisitado(s);
            if (f.length > 14) for (String s : separarLista(f[14])) c.marcarDescartado(s);

            sistema.registrarCliente(c);
        }
    }

    private static void cargarInmuebles(SistemaPropTech sistema, File archivo) throws IOException {
        List<String[]> filas = leerCSV(archivo);
        for (int i = 1; i < filas.size(); i++) {
            String[] f = filas.get(i);
            if (f.length < 13 || f[0].trim().isEmpty()) continue;
            Inmueble inmueble = new Inmueble(
                    f[0],
                    f[1],
                    f[2],
                    f[3],
                    TipoInmueble.valueOf(f[4]),
                    Finalidad.valueOf(f[5]),
                    Double.parseDouble(f[6]),
                    Double.parseDouble(f[7]),
                    Integer.parseInt(f[8]),
                    Integer.parseInt(f[9]),
                    EstadoInmueble.valueOf(f[10]),
                    Boolean.parseBoolean(f[11]),
                    f[12]
            );

            int visitas = f.length > 13 ? parseIntSeguro(f[13]) : 0;
            int cambios = f.length > 14 ? parseIntSeguro(f[14]) : 0;
            for (int v = 0; v < visitas; v++) inmueble.incrementarVisitas();
            for (int c = 0; c < cambios; c++) inmueble.setPrecio(inmueble.getPrecio());

            sistema.registrarInmueble(inmueble);
        }
    }

    private static void cargarVisitas(SistemaPropTech sistema, File archivo) throws IOException {
        List<String[]> filas = leerCSV(archivo);
        for (int i = 1; i < filas.size(); i++) {
            String[] f = filas.get(i);
            if (f.length < 8 || f[0].trim().isEmpty()) continue;

            Visita visita = new Visita(
                    f[0],
                    f[1],
                    f[2],
                    f[3],
                    f[4],
                    f[5],
                    EstadoVisita.valueOf(f[6]),
                    Integer.parseInt(f[7])
            );
            if (f.length > 8) visita.setObservaciones(f[8]);
            sistema.agregarVisitaPersistida(visita);
        }
    }

    private static void cargarOperaciones(SistemaPropTech sistema, File archivo) throws IOException {
        List<String[]> filas = leerCSV(archivo);
        for (int i = 1; i < filas.size(); i++) {
            String[] f = filas.get(i);
            if (f.length < 9 || f[0].trim().isEmpty()) continue;

            Operacion op = new Operacion(
                    f[0],
                    f[2],
                    f[3],
                    f[4],
                    f[5],
                    TipoOperacion.valueOf(f[1]),
                    Double.parseDouble(f[6]),
                    EstadoOperacion.valueOf(f[8])
            );
            sistema.agregarOperacionPersistida(op);
        }
    }

    private static void exportarInmuebles(Collection<Inmueble> inmuebles, File archivo) throws IOException {
        try (FileWriter writer = new FileWriter(archivo)) {
            writer.write("codigo,direccion,ciudad,zona,tipo,finalidad,precio,area,habitaciones,banios,estado,disponible,asesor,visitas,cambiosPrecio\n");
            for (Inmueble i : inmuebles) {
                writer.write(csv(i.getCodigo()) + "," + csv(i.getDireccion()) + "," + csv(i.getCiudad()) + "," +
                        csv(i.getZona()) + "," + i.getTipo() + "," + i.getFinalidad() + "," + i.getPrecio() + "," +
                        i.getArea() + "," + i.getHabitaciones() + "," + i.getBanios() + "," + i.getEstado() + "," +
                        i.isDisponible() + "," + csv(i.getAsesorId()) + "," + i.getVisitas() + "," + i.getCambiosPrecio() + "\n");
            }
        }
    }

    private static void exportarClientes(Collection<Cliente> clientes, File archivo) throws IOException {
        try (FileWriter writer = new FileWriter(archivo)) {
            writer.write("identificacion,nombre,correo,telefono,tipoCliente,presupuesto,zonaInteres,tipoDeseado,finalidadDeseada,habitacionesMinimas,estadoBusqueda,favoritos,consultas,visitados,descartados,probabilidadCierre\n");
            for (Cliente c : clientes) {
                writer.write(csv(c.getIdentificacion()) + "," + csv(c.getNombre()) + "," + csv(c.getCorreo()) + "," +
                        csv(c.getTelefono()) + "," + c.getTipoCliente() + "," + c.getPresupuesto() + "," +
                        csv(c.getZonaInteres()) + "," + c.getTipoInmuebleDeseado() + "," + c.getFinalidadDeseada() + "," +
                        c.getHabitacionesMinimas() + "," + c.getEstadoBusqueda() + "," +
                        csv(unirLista(c.getFavoritos())) + "," + csv(unirLista(c.getHistorialConsultas())) + "," +
                        csv(unirLista(c.getInmueblesVisitados())) + "," + csv(unirLista(c.getInmueblesDescartados())) + "," +
                        c.probabilidadCierre() + "\n");
            }
        }
    }

    private static void exportarAsesores(Collection<Asesor> asesores, File archivo) throws IOException {
        try (FileWriter writer = new FileWriter(archivo)) {
            writer.write("identificacion,nombre,contacto,zonaAsignada,cargaVisitas,cierres,efectividad,inmueblesAsignados\n");
            for (Asesor a : asesores) {
                writer.write(csv(a.getIdentificacion()) + "," + csv(a.getNombre()) + "," + csv(a.getContacto()) + "," +
                        csv(a.getZonaAsignada()) + "," + a.getCargaVisitas() + "," + a.getCierresRealizados() + "," +
                        String.format(java.util.Locale.US, "%.2f", a.efectividad()) + "," + csv(a.getInmueblesAsignados().toString()) + "\n");
            }
        }
    }

    private static void exportarVisitas(Collection<Visita> visitas, File archivo) throws IOException {
        try (FileWriter writer = new FileWriter(archivo)) {
            writer.write("id,cliente,inmueble,fecha,hora,asesor,estado,prioridad,observaciones\n");
            for (Visita v : visitas) {
                writer.write(csv(v.getId()) + "," + csv(v.getClienteId()) + "," + csv(v.getInmuebleCodigo()) + "," +
                        csv(v.getFecha()) + "," + csv(v.getHora()) + "," + csv(v.getAsesorId()) + "," +
                        v.getEstado() + "," + v.getPrioridad() + "," + csv(v.getObservaciones()) + "\n");
            }
        }
    }

    private static void exportarOperaciones(Collection<Operacion> operaciones, File archivo) throws IOException {
        try (FileWriter writer = new FileWriter(archivo)) {
            writer.write("id,tipo,inmueble,cliente,asesor,fecha,valor,comision,estado\n");
            for (Operacion op : operaciones) {
                writer.write(csv(op.getId()) + "," + op.getTipoOperacion() + "," + csv(op.getInmuebleCodigo()) + "," +
                        csv(op.getClienteId()) + "," + csv(op.getAsesorId()) + "," + csv(op.getFecha()) + "," +
                        op.getValorAcordado() + "," + op.getComision() + "," + op.getEstadoOperacion() + "\n");
            }
        }
    }

    private static void exportarAlertas(Collection<Alerta> alertas, File archivo) throws IOException {
        try (FileWriter writer = new FileWriter(archivo)) {
            writer.write("id,nivel,modulo,descripcion\n");
            for (Alerta a : alertas) {
                writer.write(csv(a.getId()) + "," + a.getNivel() + "," + csv(a.getModuloOrigen()) + "," +
                        csv(a.getDescripcion()) + "\n");
            }
        }
    }

    private static void exportarGrafo(String grafo, File archivo) throws IOException {
        try (FileWriter writer = new FileWriter(archivo)) {
            writer.write(grafo);
        }
    }

    private static List<String[]> leerCSV(File archivo) throws IOException {
        List<String[]> filas = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                filas.add(parsearCSV(linea));
            }
        }
        return filas;
    }

    private static String[] parsearCSV(String linea) {
        ArrayList<String> valores = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean enComillas = false;

        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);

            if (c == '"') {
                if (enComillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    actual.append('"');
                    i++;
                } else {
                    enComillas = !enComillas;
                }
            } else if (c == ',' && !enComillas) {
                valores.add(actual.toString());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }

        valores.add(actual.toString());
        return valores.toArray(new String[0]);
    }

    private static String unirLista(Collection<String> datos) {
        if (datos == null || datos.isEmpty()) return "";
        return String.join("|", datos);
    }

    private static List<String> separarLista(String texto) {
        List<String> resultado = new ArrayList<>();
        if (texto == null || texto.trim().isEmpty()) return resultado;
        for (String s : texto.split("\\|")) {
            if (!s.trim().isEmpty()) resultado.add(s.trim());
        }
        return resultado;
    }

    private static int parseIntSeguro(String valor) {
        try {
            return Integer.parseInt(valor);
        } catch (Exception e) {
            return 0;
        }
    }

    private static String csv(String texto) {
        if (texto == null) return "";
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }
}
