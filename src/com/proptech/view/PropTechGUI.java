package com.proptech.view;

import com.proptech.model.*;
import com.proptech.enums.*;
import com.proptech.service.SistemaPropTech;
import com.proptech.persistence.PersistenciaCSV;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Collection;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class PropTechGUI extends JFrame {
    private SistemaPropTech sistema;
    private final File carpetaDatos = new File("data");

    private JLabel lblInmuebles;
    private JLabel lblClientes;
    private JLabel lblVisitas;
    private JLabel lblOperaciones;
    private JLabel lblAlertas;

    private JTable tablaInmuebles;
    private JTable tablaClientes;
    private JTable tablaVisitas;
    private JTable tablaOperaciones;
    private JTable tablaAsesores;
    private JTable tablaAlertas;

    private JTextArea areaReportes;
    private JTextArea areaGrafo;
    private GrafoVisualPanel grafoVisualPanel;

    public PropTechGUI() {
        sistema = cargarSistemaInicial();

        setTitle("PropTech - Plataforma Inmobiliaria PropTech");
        setSize(1200, 760);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        aplicarEstiloGlobal();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", crearPanelDashboard());
        tabs.addTab("Inmuebles", crearPanelInmuebles());
        tabs.addTab("Clientes", crearPanelClientes());
        tabs.addTab("Asesores", crearPanelAsesores());
        tabs.addTab("Visitas", crearPanelVisitas());
        tabs.addTab("Operaciones", crearPanelOperaciones());
        tabs.addTab("Reportes", crearPanelReportes());
        tabs.addTab("Grafo", crearPanelGrafo());

        add(tabs);
        refrescarTodo();
    }

    private void aplicarEstiloGlobal() {
        UIManager.put("TabbedPane.font", new Font("Segoe UI", Font.BOLD, 14));
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 13));
        UIManager.put("Label.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Table.font", new Font("Segoe UI", Font.PLAIN, 13));
        UIManager.put("Table.rowHeight", 26);
    }

    
    private JPanel crearPanelDashboard() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 247, 250));

        JLabel titulo = new JLabel("Panel principal - Plataforma PropTech");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(new Color(33, 45, 62));

        JPanel tarjetas = new JPanel(new GridLayout(1, 5, 15, 15));
        tarjetas.setOpaque(false);

        lblInmuebles = crearTarjeta("Inmuebles", "0", new Color(41, 128, 185));
        lblClientes = crearTarjeta("Clientes", "0", new Color(39, 174, 96));
        lblVisitas = crearTarjeta("Visitas", "0", new Color(142, 68, 173));
        lblOperaciones = crearTarjeta("Operaciones", "0", new Color(230, 126, 34));
        lblAlertas = crearTarjeta("Alertas", "0", new Color(192, 57, 43));

        tarjetas.add(lblInmuebles);
        tarjetas.add(lblClientes);
        tarjetas.add(lblVisitas);
        tarjetas.add(lblOperaciones);
        tarjetas.add(lblAlertas);

        JButton btnAnalizar = crearBoton("Detectar comportamientos inusuales");
        btnAnalizar.addActionListener(e -> {
            mostrarMensaje(sistema.detectarComportamientoInusual());
            guardarAutomatico();
            refrescarTodo();
        });

        JButton btnExportar = crearBoton("Exportar resumen TXT");
        btnExportar.addActionListener(e -> exportarResumenTxt());

        JButton btnExportarCSV = crearBoton("Exportar CSV");
        btnExportarCSV.addActionListener(e -> exportarCSV());

        JPanel botonesDashboard = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botonesDashboard.setOpaque(false);
        botonesDashboard.add(btnAnalizar);
        botonesDashboard.add(btnExportar);
        botonesDashboard.add(btnExportarCSV);

        JPanel superior = new JPanel(new BorderLayout());
        superior.setOpaque(false);
        superior.add(titulo, BorderLayout.WEST);
        superior.add(botonesDashboard, BorderLayout.EAST);

        JPanel centro = new JPanel(new BorderLayout(0, 16));
        centro.setOpaque(false);
        centro.add(tarjetas, BorderLayout.NORTH);
        centro.add(new DashboardDecorPanel(), BorderLayout.CENTER);

        panel.add(superior, BorderLayout.NORTH);
        panel.add(centro, BorderLayout.CENTER);

        return panel;
    }

    private JLabel crearTarjeta(String titulo, String valor, Color color) {
        JLabel label = new JLabel("<html><center><span style='font-size:14px'>" + titulo +
                "</span><br><span style='font-size:30px'>" + valor + "</span></center></html>", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(color);
        label.setForeground(Color.WHITE);
        label.setBorder(new EmptyBorder(25, 10, 25, 10));
        return label;
    }

    private JPanel crearPanelInmuebles() {
        JPanel panel = crearPanelBase("Gestión de inmuebles");

        tablaInmuebles = new JTable();
        panel.add(new JScrollPane(tablaInmuebles), BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(crearBotonAccion("Registrar inmueble", e -> registrarInmuebleDialog()));
        acciones.add(crearBotonAccion("Modificar inmueble", e -> modificarInmuebleDialog()));
        acciones.add(crearBotonAccion("Eliminar inmueble", e -> eliminarInmuebleDialog()));
        acciones.add(crearBotonAccion("Cambiar precio", e -> cambiarPrecioDialog()));
        acciones.add(crearBotonAccion("Deshacer precio", e -> {
            mostrarMensaje(sistema.deshacerCambioPrecio());
            guardarAutomatico();
            refrescarTodo();
        }));
        acciones.add(crearBotonAccion("Ordenar por precio", e -> mostrarLista("Inmuebles ordenados por precio", sistema.inmueblesOrdenadosPorPrecio())));
        acciones.add(crearBotonAccion("Ordenar por área", e -> mostrarLista("Inmuebles ordenados por área", sistema.inmueblesOrdenadosPorArea())));
        acciones.add(crearBotonAccion("Ordenar por demanda", e -> mostrarLista("Inmuebles ordenados por demanda", sistema.inmueblesOrdenadosPorDemanda())));
        acciones.add(crearBotonAccion("Rango precio", e -> rangoPrecioDialog()));

        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelClientes() {
        JPanel panel = crearPanelBase("Gestión de clientes");

        tablaClientes = new JTable();
        panel.add(new JScrollPane(tablaClientes), BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(crearBotonAccion("Registrar cliente", e -> registrarClienteDialog()));
        acciones.add(crearBotonAccion("Modificar cliente", e -> modificarClienteDialog()));
        acciones.add(crearBotonAccion("Eliminar cliente", e -> eliminarClienteDialog()));
        acciones.add(crearBotonAccion("Recomendar inmuebles", e -> recomendarClienteDialog()));
        acciones.add(crearBotonAccion("Agregar favorito", e -> agregarFavoritoDialog()));
        acciones.add(crearBotonAccion("Ver historial", e -> historialClienteDialog()));
        acciones.add(crearBotonAccion("Alta probabilidad de cierre", e -> mostrarLista("Clientes con alta probabilidad de cierre", sistema.clientesAltaProbabilidadCierre())));
        acciones.add(crearBotonAccion("Ordenar por presupuesto", e -> mostrarLista("Clientes ordenados por presupuesto", sistema.clientesOrdenadosPorPresupuesto())));

        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }


    private JPanel crearPanelAsesores() {
        JPanel panel = crearPanelBase("Gestión y análisis de asesores");

        tablaAsesores = new JTable();
        panel.add(new JScrollPane(tablaAsesores), BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(crearBotonAccion("Registrar asesor", e -> registrarAsesorDialog()));
        acciones.add(crearBotonAccion("Eliminar asesor", e -> eliminarAsesorDialog()));
        acciones.add(crearBotonAccion("Ranking por efectividad", e -> mostrarLista("Ranking de asesores", sistema.rankingAsesoresPorEfectividad())));
        acciones.add(crearBotonAccion("Árbol por cierres", e -> mostrarLista("Asesores ordenados por cierres", sistema.asesoresOrdenadosPorCierres())));
        acciones.add(crearBotonAccion("Árbol por carga", e -> mostrarLista("Asesores ordenados por carga de trabajo", sistema.asesoresOrdenadosPorCargaTrabajo())));
        acciones.add(crearBotonAccion("Carga de trabajo", e -> mostrarLista("Carga de trabajo de asesores", sistema.cargaTrabajoAsesores())));

        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelVisitas() {
        JPanel panel = crearPanelBase("Programación de visitas");

        tablaVisitas = new JTable();
        panel.add(new JScrollPane(tablaVisitas), BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(crearBotonAccion("Agendar visita", e -> agendarVisitaDialog()));
        acciones.add(crearBotonAccion("Reprogramar visita", e -> reprogramarVisitaDialog()));
        acciones.add(crearBotonAccion("Cancelar visita", e -> cancelarVisitaDialog()));
        acciones.add(crearBotonAccion("Procesar siguiente", e -> {
            mostrarMensaje(sistema.procesarSiguienteVisita());
            guardarAutomatico();
            refrescarTodo();
        }));
        acciones.add(crearBotonAccion("Marcar realizada", e -> marcarVisitaRealizadaDialog()));

        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelOperaciones() {
        JPanel panel = crearPanelBase("Operaciones de negocio");

        tablaOperaciones = new JTable();
        panel.add(new JScrollPane(tablaOperaciones), BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(crearBotonAccion("Registrar operación", e -> registrarOperacionDialog()));
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelReportes() {
        JPanel panel = crearPanelBase("Reportes y análisis");

        areaReportes = new JTextArea();
        areaReportes.setEditable(false);
        areaReportes.setFont(new Font("Consolas", Font.PLAIN, 14));
        panel.add(new JScrollPane(areaReportes), BorderLayout.CENTER);

        tablaAlertas = new JTable();

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(crearBotonAccion("Ranking zonas", e -> mostrarReporte("Ranking de zonas", sistema.rankingZonas())));
        acciones.add(crearBotonAccion("Ranking inmuebles", e -> mostrarReporte("Ranking de inmuebles", sistema.rankingInmueblesDemandados())));
        acciones.add(crearBotonAccion("Ranking asesores", e -> mostrarListaEnReporte("Ranking de asesores", sistema.rankingAsesoresPorEfectividad())));
        acciones.add(crearBotonAccion("Detectar alertas", e -> {
            sistema.detectarComportamientoInusual();
            guardarAutomatico();
            refrescarTodo();
            mostrarReporte("Alertas generadas", sistema.getAlertasOrdenadas());
        }));
        acciones.add(crearBotonAccion("Filtro múltiple", e -> filtroMultipleDialog()));
        acciones.add(crearBotonAccion("Tablero gerencial", e -> mostrarReporte("Tablero gerencial", sistema.tableroGerencial())));
        acciones.add(crearBotonAccion("Inmuebles sin visitas", e -> mostrarReporte("Inmuebles sin visitas", sistema.inmueblesSinVisitas())));
        acciones.add(crearBotonAccion("Árbol clientes presupuesto", e -> mostrarListaEnReporte("Clientes por presupuesto", sistema.clientesOrdenadosPorPresupuesto())));
        acciones.add(crearBotonAccion("Árbol asesores cierres", e -> mostrarListaEnReporte("Asesores por cierres", sistema.asesoresOrdenadosPorCierres())));
        acciones.add(crearBotonAccion("Demanda por sector", e -> mostrarReporte("Demanda por sector", sistema.simularCrecimientoDemandaPorSector())));
        acciones.add(crearBotonAccion("Clientes similares", e -> analisisClientesSimilaresDialog()));

        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }


    private JPanel crearPanelGrafo() {
        JPanel panel = crearPanelBase("Grafo de relaciones cliente-inmueble");

        areaGrafo = new JTextArea();
        areaGrafo.setEditable(false);
        areaGrafo.setFont(new Font("Consolas", Font.PLAIN, 14));

        grafoVisualPanel = new GrafoVisualPanel();

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                new JScrollPane(grafoVisualPanel),
                new JScrollPane(areaGrafo));
        split.setResizeWeight(0.70);
        panel.add(split, BorderLayout.CENTER);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT));
        acciones.add(crearBotonAccion("Actualizar grafo", e -> refrescarTodo()));
        acciones.add(crearBotonAccion("Similares a inmueble", e -> similaresDialog()));
        acciones.add(crearBotonAccion("Clientes similares e inmuebles", e -> analisisClientesSimilaresDialog()));
        panel.add(acciones, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPanelBase(String titulo) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lbl.setForeground(new Color(33, 45, 62));
        panel.add(lbl, BorderLayout.NORTH);
        return panel;
    }

    private JButton crearBoton(String texto) {
        JButton b = new JButton(texto);
        b.setBackground(new Color(52, 152, 219));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(10, 18, 10, 18));
        return b;
    }

    private JButton crearBotonAccion(String texto, java.awt.event.ActionListener listener) {
        JButton b = crearBoton(texto);
        b.addActionListener(listener);
        return b;
    }

    private void registrarInmuebleDialog() {
        JTextField codigo = new JTextField();
        JTextField direccion = new JTextField();
        JTextField ciudad = new JTextField("Cali");
        JTextField zona = new JTextField();
        JComboBox<TipoInmueble> tipo = new JComboBox<>(TipoInmueble.values());
        JComboBox<Finalidad> finalidad = new JComboBox<>(Finalidad.values());
        JTextField precio = new JTextField();
        JTextField area = new JTextField();
        JTextField habitaciones = new JTextField();
        JTextField banios = new JTextField();
        JTextField asesor = new JTextField("A1");

        Object[] campos = {
                "Código:", codigo, "Dirección:", direccion, "Ciudad:", ciudad, "Zona:", zona,
                "Tipo:", tipo, "Finalidad:", finalidad, "Precio:", precio, "Área:", area,
                "Habitaciones:", habitaciones, "Baños:", banios, "Asesor ID:", asesor
        };

        int r = JOptionPane.showConfirmDialog(this, campos, "Registrar inmueble", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            try {
                Inmueble inmueble = new Inmueble(codigo.getText(), direccion.getText(), ciudad.getText(), zona.getText(),
                        (TipoInmueble) tipo.getSelectedItem(), (Finalidad) finalidad.getSelectedItem(),
                        Double.parseDouble(precio.getText()), Double.parseDouble(area.getText()),
                        Integer.parseInt(habitaciones.getText()), Integer.parseInt(banios.getText()),
                        EstadoInmueble.PUBLICADO, true, asesor.getText());
                mostrarMensaje(sistema.registrarInmueble(inmueble) ? "Inmueble registrado." : "Código duplicado.");
                guardarAutomatico();
                refrescarTodo();
            } catch (Exception ex) {
                mostrarMensaje("Datos inválidos.");
            }
        }
    }


private void modificarInmuebleDialog() {
        String codigoSeleccionado = valorSeleccionado(tablaInmuebles, 0, "Selecciona primero el inmueble que quieres modificar.");
        if (codigoSeleccionado == null) return;

        Inmueble actual = sistema.buscarInmueble(codigoSeleccionado);
        if (actual == null) {
            mostrarMensaje("No se encontró el inmueble seleccionado.");
            refrescarTodo();
            return;
        }

        JTextField codigo = new JTextField(actual.getCodigo());
        codigo.setEditable(false);
        JTextField direccion = new JTextField(actual.getDireccion());
        JTextField ciudad = new JTextField(actual.getCiudad());
        JTextField zona = new JTextField(actual.getZona());
        JComboBox<TipoInmueble> tipo = new JComboBox<>(TipoInmueble.values());
        JComboBox<Finalidad> finalidad = new JComboBox<>(Finalidad.values());
        JTextField precio = new JTextField(String.valueOf(actual.getPrecio()));
        JTextField area = new JTextField(String.valueOf(actual.getArea()));
        JTextField habitaciones = new JTextField(String.valueOf(actual.getHabitaciones()));
        JTextField banios = new JTextField(String.valueOf(actual.getBanios()));
        JComboBox<EstadoInmueble> estado = new JComboBox<>(EstadoInmueble.values());
        JComboBox<String> disponible = new JComboBox<>(new String[]{"true", "false"});
        JTextField asesor = new JTextField(actual.getAsesorId());

        seleccionarCombo(tipo, actual.getTipo());
        seleccionarCombo(finalidad, actual.getFinalidad());
        seleccionarCombo(estado, actual.getEstado());
        disponible.setSelectedItem(String.valueOf(actual.isDisponible()));

        Object[] campos = {
                "Código:", codigo, "Dirección:", direccion, "Ciudad:", ciudad, "Zona:", zona,
                "Tipo:", tipo, "Finalidad:", finalidad, "Precio:", precio, "Área:", area,
                "Habitaciones:", habitaciones, "Baños:", banios, "Estado:", estado,
                "Disponible:", disponible, "Asesor ID:", asesor
        };

        int r = JOptionPane.showConfirmDialog(this, campos, "Modificar inmueble seleccionado", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            try {
                Inmueble inmueble = new Inmueble(codigo.getText(), direccion.getText(), ciudad.getText(), zona.getText(),
                        (TipoInmueble) tipo.getSelectedItem(), (Finalidad) finalidad.getSelectedItem(),
                        Double.parseDouble(precio.getText()), Double.parseDouble(area.getText()),
                        Integer.parseInt(habitaciones.getText()), Integer.parseInt(banios.getText()),
                        (EstadoInmueble) estado.getSelectedItem(), Boolean.parseBoolean((String) disponible.getSelectedItem()),
                        asesor.getText());

                mostrarMensaje(sistema.actualizarInmueble(inmueble) ? "Inmueble modificado." : "No existe un inmueble con ese código.");
                guardarAutomatico();
                refrescarTodo();
            } catch (Exception ex) {
                mostrarMensaje("Datos inválidos.");
            }
        }
    }


private void eliminarInmuebleDialog() {
        String codigo = valorSeleccionado(tablaInmuebles, 0, "Selecciona primero el inmueble que quieres eliminar.");
        if (codigo == null) return;

        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el inmueble seleccionado?\nCódigo: " + codigo,
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            mostrarMensaje(sistema.eliminarInmueble(codigo) ? "Inmueble eliminado." : "No existe el inmueble.");
            guardarAutomatico();
            refrescarTodo();
        }
    }


private void cambiarPrecioDialog() {
        String codigo = valorSeleccionado(tablaInmuebles, 0, "Selecciona primero el inmueble al que quieres cambiarle el precio.");
        if (codigo == null) return;

        Inmueble actual = sistema.buscarInmueble(codigo);
        JTextField precio = new JTextField(actual != null ? String.valueOf(actual.getPrecio()) : "");

        Object[] campos = {"Código inmueble:", codigo, "Nuevo precio:", precio};
        int r = JOptionPane.showConfirmDialog(this, campos, "Cambiar precio del inmueble seleccionado", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            try {
                mostrarMensaje(sistema.cambiarPrecio(codigo, Double.parseDouble(precio.getText())));
                guardarAutomatico();
                refrescarTodo();
            } catch (Exception ex) {
                mostrarMensaje("Precio inválido.");
            }
        }
    }


    private void rangoPrecioDialog() {
        JTextField min = new JTextField();
        JTextField max = new JTextField();
        Object[] campos = {"Precio mínimo:", min, "Precio máximo:", max};
        int r = JOptionPane.showConfirmDialog(this, campos, "Consulta por rango", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            try {
                mostrarLista("Rango de precio", sistema.consultarPorRangoPrecio(Double.parseDouble(min.getText()), Double.parseDouble(max.getText())));
            } catch (Exception ex) {
                mostrarMensaje("Valores inválidos.");
            }
        }
    }

    private void registrarClienteDialog() {
        JTextField id = new JTextField();
        JTextField nombre = new JTextField();
        JTextField correo = new JTextField();
        JTextField telefono = new JTextField();
        JComboBox<TipoCliente> tipoCliente = new JComboBox<>(TipoCliente.values());
        JTextField presupuesto = new JTextField();
        JTextField zona = new JTextField();
        JComboBox<TipoInmueble> tipoInmueble = new JComboBox<>(TipoInmueble.values());
        JComboBox<Finalidad> finalidad = new JComboBox<>(Finalidad.values());
        JTextField habitaciones = new JTextField("0");

        Object[] campos = {
                "Identificación:", id, "Nombre:", nombre, "Correo:", correo, "Teléfono:", telefono,
                "Tipo cliente:", tipoCliente, "Presupuesto:", presupuesto, "Zona interés:", zona,
                "Tipo deseado:", tipoInmueble, "Finalidad:", finalidad, "Habitaciones mínimas:", habitaciones
        };

        int r = JOptionPane.showConfirmDialog(this, campos, "Registrar cliente", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            try {
                Cliente c = new Cliente(id.getText(), nombre.getText(), correo.getText(), telefono.getText(),
                        (TipoCliente) tipoCliente.getSelectedItem(), Double.parseDouble(presupuesto.getText()), zona.getText(),
                        (TipoInmueble) tipoInmueble.getSelectedItem(), (Finalidad) finalidad.getSelectedItem(),
                        Integer.parseInt(habitaciones.getText()), EstadoBusqueda.ACTIVA);
                mostrarMensaje(sistema.registrarCliente(c) ? "Cliente registrado." : "Identificación duplicada.");
                guardarAutomatico();
                refrescarTodo();
            } catch (Exception ex) {
                mostrarMensaje("Datos inválidos.");
            }
        }
    }


private void eliminarClienteDialog() {
        String id = valorSeleccionado(tablaClientes, 0, "Selecciona primero el cliente que quieres eliminar.");
        if (id == null) return;

        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el cliente seleccionado?\nID: " + id,
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            mostrarMensaje(sistema.eliminarCliente(id) ? "Cliente eliminado." : "No existe el cliente.");
            guardarAutomatico();
            refrescarTodo();
        }
    }



private void modificarClienteDialog() {
        String idSeleccionado = valorSeleccionado(tablaClientes, 0, "Selecciona primero el cliente que quieres modificar.");
        if (idSeleccionado == null) return;

        Cliente actual = sistema.buscarCliente(idSeleccionado);
        if (actual == null) {
            mostrarMensaje("No se encontró el cliente seleccionado.");
            refrescarTodo();
            return;
        }

        JTextField id = new JTextField(actual.getIdentificacion());
        id.setEditable(false);
        JTextField nombre = new JTextField(actual.getNombre());
        JTextField correo = new JTextField(actual.getCorreo());
        JTextField telefono = new JTextField(actual.getTelefono());
        JComboBox<TipoCliente> tipoCliente = new JComboBox<>(TipoCliente.values());
        JTextField presupuesto = new JTextField(String.valueOf(actual.getPresupuesto()));
        JTextField zona = new JTextField(actual.getZonaInteres());
        JComboBox<TipoInmueble> tipoInmueble = new JComboBox<>(TipoInmueble.values());
        JComboBox<Finalidad> finalidad = new JComboBox<>(Finalidad.values());
        JTextField habitaciones = new JTextField(String.valueOf(actual.getHabitacionesMinimas()));
        JComboBox<EstadoBusqueda> estadoBusqueda = new JComboBox<>(EstadoBusqueda.values());

        seleccionarCombo(tipoCliente, actual.getTipoCliente());
        seleccionarCombo(tipoInmueble, actual.getTipoInmuebleDeseado());
        seleccionarCombo(finalidad, actual.getFinalidadDeseada());
        seleccionarCombo(estadoBusqueda, actual.getEstadoBusqueda());

        Object[] campos = {
                "Identificación:", id, "Nombre:", nombre, "Correo:", correo, "Teléfono:", telefono,
                "Tipo cliente:", tipoCliente, "Presupuesto:", presupuesto, "Zona interés:", zona,
                "Tipo deseado:", tipoInmueble, "Finalidad:", finalidad, "Habitaciones mínimas:", habitaciones,
                "Estado búsqueda:", estadoBusqueda
        };

        int r = JOptionPane.showConfirmDialog(this, campos, "Modificar cliente seleccionado", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            try {
                Cliente c = new Cliente(id.getText(), nombre.getText(), correo.getText(), telefono.getText(),
                        (TipoCliente) tipoCliente.getSelectedItem(), Double.parseDouble(presupuesto.getText()), zona.getText(),
                        (TipoInmueble) tipoInmueble.getSelectedItem(), (Finalidad) finalidad.getSelectedItem(),
                        Integer.parseInt(habitaciones.getText()), (EstadoBusqueda) estadoBusqueda.getSelectedItem());
                mostrarMensaje(sistema.actualizarCliente(c) ? "Cliente modificado." : "No existe un cliente con esa identificación.");
                guardarAutomatico();
                refrescarTodo();
            } catch (Exception ex) {
                mostrarMensaje("Datos inválidos.");
            }
        }
    }


    private void registrarAsesorDialog() {
        JTextField id = new JTextField();
        JTextField nombre = new JTextField();
        JTextField contacto = new JTextField();
        JTextField zona = new JTextField();

        Object[] campos = {"Identificación:", id, "Nombre:", nombre, "Contacto:", contacto, "Zona asignada:", zona};

        int r = JOptionPane.showConfirmDialog(this, campos, "Registrar asesor", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            Asesor asesor = new Asesor(id.getText(), nombre.getText(), contacto.getText(), zona.getText());
            mostrarMensaje(sistema.registrarAsesor(asesor) ? "Asesor registrado." : "Identificación duplicada.");
            guardarAutomatico();
            refrescarTodo();
        }
    }

private void eliminarAsesorDialog() {
        String id = valorSeleccionado(tablaAsesores, 0, "Selecciona primero el asesor que quieres eliminar.");
        if (id == null) return;

        int confirmar = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el asesor seleccionado?\nID: " + id,
                "Confirmar eliminación",
                JOptionPane.YES_NO_OPTION);

        if (confirmar == JOptionPane.YES_OPTION) {
            mostrarMensaje(sistema.eliminarAsesor(id) ? "Asesor eliminado." : "No existe el asesor.");
            guardarAutomatico();
            refrescarTodo();
        }
    }


private void recomendarClienteDialog() {
        String id = valorSeleccionado(tablaClientes, 0, "Selecciona primero el cliente para generar recomendaciones.");
        if (id != null) mostrarLista("Recomendaciones para " + id, sistema.recomendarInmuebles(id));
    }



private void agregarFavoritoDialog() {
        String clienteId = valorSeleccionado(tablaClientes, 0, "Selecciona primero el cliente al que quieres agregarle un favorito.");
        if (clienteId == null) return;

        JTextField inmueble = new JTextField();
        Object[] campos = {"Cliente seleccionado:", clienteId, "Código inmueble favorito:", inmueble};
        int r = JOptionPane.showConfirmDialog(this, campos, "Agregar favorito", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            mostrarMensaje(sistema.registrarFavorito(clienteId, inmueble.getText()));
            guardarAutomatico();
            refrescarTodo();
        }
    }


private void historialClienteDialog() {
        String id = valorSeleccionado(tablaClientes, 0, "Selecciona primero el cliente para ver su historial.");
        if (id != null) {
            JTextArea area = new JTextArea(sistema.historialCliente(id));
            area.setEditable(false);
            area.setFont(new Font("Consolas", Font.PLAIN, 14));
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Historial del cliente", JOptionPane.INFORMATION_MESSAGE);
        }
    }


    private void agendarVisitaDialog() {
        JTextField cliente = new JTextField();
        JTextField inmueble = new JTextField();
        JTextField fecha = new JTextField("2026-05-30");
        JTextField hora = new JTextField("10:00");
        JSpinner prioridad = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));

        Object[] campos = {"Cliente ID:", cliente, "Inmueble código:", inmueble, "Fecha:", fecha, "Hora:", hora, "Prioridad:", prioridad};
        int r = JOptionPane.showConfirmDialog(this, campos, "Agendar visita", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            mostrarMensaje(sistema.agendarVisita(cliente.getText(), inmueble.getText(), fecha.getText(), hora.getText(), (Integer) prioridad.getValue()));
            guardarAutomatico();
            refrescarTodo();
        }
    }


private void reprogramarVisitaDialog() {
        String id = valorSeleccionado(tablaVisitas, 0, "Selecciona primero la visita que quieres reprogramar.");
        if (id == null) return;

        JTextField fecha = new JTextField("2026-06-01");
        JTextField hora = new JTextField("10:00");

        Object[] campos = {"Visita seleccionada:", id, "Nueva fecha:", fecha, "Nueva hora:", hora};
        int r = JOptionPane.showConfirmDialog(this, campos, "Reprogramar visita seleccionada", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            mostrarMensaje(sistema.reprogramarVisita(id, fecha.getText(), hora.getText()));
            guardarAutomatico();
            refrescarTodo();
        }
    }


private void cancelarVisitaDialog() {
        String id = valorSeleccionado(tablaVisitas, 0, "Selecciona primero la visita que quieres cancelar.");
        if (id == null) return;

        JTextField motivo = new JTextField();

        Object[] campos = {"Visita seleccionada:", id, "Motivo:", motivo};
        int r = JOptionPane.showConfirmDialog(this, campos, "Cancelar visita seleccionada", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            mostrarMensaje(sistema.cancelarVisita(id, motivo.getText()));
            guardarAutomatico();
            refrescarTodo();
        }
    }


private void marcarVisitaRealizadaDialog() {
        String id = valorSeleccionado(tablaVisitas, 0, "Selecciona primero la visita que quieres marcar como realizada.");
        if (id == null) return;

        JTextField obs = new JTextField();
        Object[] campos = {"Visita seleccionada:", id, "Observaciones:", obs};
        int r = JOptionPane.showConfirmDialog(this, campos, "Marcar visita seleccionada como realizada", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            mostrarMensaje(sistema.registrarVisitaRealizada(id, obs.getText()));
            guardarAutomatico();
            refrescarTodo();
        }
    }


    private void registrarOperacionDialog() {
        JTextField inmueble = new JTextField();
        JTextField cliente = new JTextField();
        JTextField fecha = new JTextField("2026-05-30");
        JComboBox<TipoOperacion> tipo = new JComboBox<>(TipoOperacion.values());
        JTextField valor = new JTextField();
        JComboBox<EstadoOperacion> estado = new JComboBox<>(EstadoOperacion.values());

        Object[] campos = {"Inmueble:", inmueble, "Cliente:", cliente, "Fecha:", fecha, "Tipo:", tipo, "Valor:", valor, "Estado:", estado};
        int r = JOptionPane.showConfirmDialog(this, campos, "Registrar operación", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            try {
                mostrarMensaje(sistema.registrarOperacion(inmueble.getText(), cliente.getText(), fecha.getText(),
                        (TipoOperacion) tipo.getSelectedItem(), Double.parseDouble(valor.getText()),
                        (EstadoOperacion) estado.getSelectedItem()));
                guardarAutomatico();
                refrescarTodo();
            } catch (Exception ex) {
                mostrarMensaje("Valor inválido.");
            }
        }
    }

    private void filtroMultipleDialog() {
        JTextField zona = new JTextField();
        JComboBox<TipoInmueble> tipo = new JComboBox<>(TipoInmueble.values());
        JComboBox<Finalidad> finalidad = new JComboBox<>(Finalidad.values());
        JTextField precio = new JTextField();
        JTextField habitaciones = new JTextField("0");

        Object[] campos = {"Zona:", zona, "Tipo:", tipo, "Finalidad:", finalidad, "Precio máximo:", precio, "Habitaciones mínimas:", habitaciones};
        int r = JOptionPane.showConfirmDialog(this, campos, "Filtro múltiple", JOptionPane.OK_CANCEL_OPTION);
        if (r == JOptionPane.OK_OPTION) {
            try {
                mostrarLista("Filtro múltiple",
                        sistema.filtrarInmuebles(zona.getText(), (TipoInmueble) tipo.getSelectedItem(),
                                (Finalidad) finalidad.getSelectedItem(), Double.parseDouble(precio.getText()),
                                Integer.parseInt(habitaciones.getText())));
            } catch (Exception ex) {
                mostrarMensaje("Datos inválidos.");
            }
        }
    }

    private void analisisClientesSimilaresDialog() {
        String id = JOptionPane.showInputDialog(this, "ID del cliente base:");
        if (id != null && !id.trim().isEmpty()) {
            mostrarReporte("Relaciones de clientes similares", sistema.analizarRelacionesClientesSimilares(id.trim()));
        }
    }

    private void similaresDialog() {
        String codigo = JOptionPane.showInputDialog(this, "Código de inmueble base:");
        if (codigo != null) mostrarLista("Inmuebles similares a " + codigo, sistema.recomendarSimilaresAInmueble(codigo));
    }




    private SistemaPropTech cargarSistemaInicial() {
        try {
            if (PersistenciaCSV.existePersistencia(carpetaDatos)) {
                return PersistenciaCSV.cargarSistema(carpetaDatos);
            }

            SistemaPropTech sistemaInicial = new SistemaPropTech();
            sistemaInicial.cargarDatosPrueba();
            PersistenciaCSV.guardarSistema(sistemaInicial, carpetaDatos);
            return sistemaInicial;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudieron cargar los datos persistidos. Se cargarán datos de prueba.\\n" + ex.getMessage());

            SistemaPropTech sistemaInicial = new SistemaPropTech();
            sistemaInicial.cargarDatosPrueba();
            return sistemaInicial;
        }
    }

    private void guardarAutomatico() {
        try {
            PersistenciaCSV.guardarSistema(sistema, carpetaDatos);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudieron guardar los cambios automáticamente.\\n" + ex.getMessage());
        }
    }

    private void exportarCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar carpeta para exportar CSV");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        int seleccion = chooser.showSaveDialog(this);
        if (seleccion != JFileChooser.APPROVE_OPTION) return;

        File carpeta = chooser.getSelectedFile();

        try {
            PersistenciaCSV.exportarSistema(sistema, carpeta);
            mostrarMensaje("Datos exportados correctamente en la carpeta:\\n" + carpeta.getAbsolutePath());
        } catch (IOException ex) {
            mostrarMensaje("No se pudo exportar CSV: " + ex.getMessage());
        }
    }

    private void exportarResumenTxt() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Guardar resumen del proyecto");
        chooser.setSelectedFile(new File("resumen_proptech.txt"));

        int seleccion = chooser.showSaveDialog(this);
        if (seleccion != JFileChooser.APPROVE_OPTION) return;

        File archivo = chooser.getSelectedFile();

        try (FileWriter writer = new FileWriter(archivo)) {
            writer.write("RESUMEN DEL SISTEMA PROPTECH\n");
            writer.write("============================\n\n");

            writer.write("Totales:\n");
            writer.write("- Inmuebles: " + sistema.totalInmuebles() + "\n");
            writer.write("- Clientes: " + sistema.totalClientes() + "\n");
            writer.write("- Asesores: " + sistema.totalAsesores() + "\n");
            writer.write("- Visitas: " + sistema.totalVisitas() + "\n");
            writer.write("- Operaciones: " + sistema.totalOperaciones() + "\n");
            writer.write("- Alertas: " + sistema.totalAlertas() + "\n\n");

            writer.write("INMUEBLES\n");
            writer.write("---------\n");
            for (Inmueble i : sistema.getInmuebles()) writer.write(i + "\n");

            writer.write("\nCLIENTES\n");
            writer.write("--------\n");
            for (Cliente c : sistema.getClientes()) writer.write(c + "\n");

            writer.write("\nVISITAS\n");
            writer.write("-------\n");
            for (Visita v : sistema.getHistorialVisitas()) writer.write(v + "\n");

            writer.write("\nOPERACIONES\n");
            writer.write("-----------\n");
            for (Operacion op : sistema.getOperaciones()) writer.write(op + "\n");

            writer.write("\nRANKING DE ZONAS\n");
            writer.write("----------------\n");
            for (String r : sistema.rankingZonas()) writer.write(r + "\n");

            writer.write("\nGRAFO DE RELACIONES\n");
            writer.write("-------------------\n");
            writer.write(sistema.resumenGrafo());

            mostrarMensaje("Resumen exportado correctamente en:\\n" + archivo.getAbsolutePath());
        } catch (IOException ex) {
            mostrarMensaje("No se pudo exportar el archivo: " + ex.getMessage());
        }
    }


    private DefaultTableModel modeloNoEditable(Object[] columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void configurarTabla(JTable tabla) {
        if (tabla == null) return;
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowSelectionAllowed(true);
        tabla.setColumnSelectionAllowed(false);
        tabla.getTableHeader().setReorderingAllowed(false);
    }

    private String valorSeleccionado(JTable tabla, int columna, String mensaje) {
        if (tabla == null || tabla.getSelectedRow() < 0) {
            mostrarMensaje(mensaje);
            return null;
        }

        int filaModelo = tabla.convertRowIndexToModel(tabla.getSelectedRow());
        Object valor = tabla.getModel().getValueAt(filaModelo, columna);
        return valor == null ? null : valor.toString();
    }

    private void seleccionarCombo(JComboBox<?> combo, Object valor) {
        if (valor == null) return;
        combo.setSelectedItem(valor);
    }

    private void refrescarTodo() {
        refrescarDashboard();
        refrescarTablaInmuebles();
        refrescarTablaClientes();
        refrescarTablaAsesores();
        refrescarTablaVisitas();
        refrescarTablaOperaciones();
        refrescarTablaAlertas();
        if (areaGrafo != null) areaGrafo.setText(sistema.resumenGrafo());
        if (grafoVisualPanel != null) grafoVisualPanel.actualizarDesdeTexto(sistema.resumenGrafo());
    }

    private void refrescarDashboard() {
        if (lblInmuebles != null) lblInmuebles.setText(tarjetaHtml("Inmuebles", sistema.totalInmuebles()));
        if (lblClientes != null) lblClientes.setText(tarjetaHtml("Clientes", sistema.totalClientes()));
        if (lblVisitas != null) lblVisitas.setText(tarjetaHtml("Visitas", sistema.totalVisitas()));
        if (lblOperaciones != null) lblOperaciones.setText(tarjetaHtml("Operaciones", sistema.totalOperaciones()));
        if (lblAlertas != null) lblAlertas.setText(tarjetaHtml("Alertas", sistema.totalAlertas()));
    }

    private String tarjetaHtml(String titulo, int valor) {
        return "<html><center><span style='font-size:14px'>" + titulo +
                "</span><br><span style='font-size:30px'>" + valor + "</span></center></html>";
    }

    private void refrescarTablaInmuebles() {
        if (tablaInmuebles == null) return;
        DefaultTableModel m = modeloNoEditable(new Object[]{"Código", "Tipo", "Finalidad", "Zona", "Precio", "Hab.", "Estado", "Disponible", "Visitas"});
        for (Inmueble i : sistema.getInmuebles()) {
            m.addRow(new Object[]{i.getCodigo(), i.getTipo(), i.getFinalidad(), i.getZona(), i.getPrecio(), i.getHabitaciones(), i.getEstado(), i.isDisponible(), i.getVisitas()});
        }
        tablaInmuebles.setModel(m);
        configurarTabla(tablaInmuebles);
    }

    private void refrescarTablaClientes() {
        if (tablaClientes == null) return;
        DefaultTableModel m = modeloNoEditable(new Object[]{"ID", "Nombre", "Tipo", "Presupuesto", "Zona", "Busca", "Finalidad", "Cierre %"});
        for (Cliente c : sistema.getClientes()) {
            m.addRow(new Object[]{c.getIdentificacion(), c.getNombre(), c.getTipoCliente(), c.getPresupuesto(), c.getZonaInteres(), c.getTipoInmuebleDeseado(), c.getFinalidadDeseada(), c.probabilidadCierre()});
        }
        tablaClientes.setModel(m);
        configurarTabla(tablaClientes);
    }


    private void refrescarTablaAsesores() {
        if (tablaAsesores == null) return;
        DefaultTableModel m = modeloNoEditable(new Object[]{"ID", "Nombre", "Contacto", "Zona", "Visitas", "Cierres", "Efectividad %", "Inmuebles"});
        for (Asesor a : sistema.getAsesores()) {
            m.addRow(new Object[]{a.getIdentificacion(), a.getNombre(), a.getContacto(), a.getZonaAsignada(),
                    a.getCargaVisitas(), a.getCierresRealizados(), String.format("%.1f", a.efectividad()),
                    a.getInmueblesAsignados().toString()});
        }
        tablaAsesores.setModel(m);
        configurarTabla(tablaAsesores);
    }

    private void refrescarTablaVisitas() {
        if (tablaVisitas == null) return;
        DefaultTableModel m = modeloNoEditable(new Object[]{"ID", "Cliente", "Inmueble", "Fecha", "Hora", "Asesor", "Estado", "Prioridad"});
        for (Visita v : sistema.getHistorialVisitas()) {
            m.addRow(new Object[]{v.getId(), v.getClienteId(), v.getInmuebleCodigo(), v.getFecha(), v.getHora(), v.getAsesorId(), v.getEstado(), v.getPrioridad()});
        }
        tablaVisitas.setModel(m);
        configurarTabla(tablaVisitas);
    }

    private void refrescarTablaOperaciones() {
        if (tablaOperaciones == null) return;
        DefaultTableModel m = modeloNoEditable(new Object[]{"ID", "Tipo", "Inmueble", "Cliente", "Asesor", "Valor", "Comisión", "Estado"});
        for (Operacion op : sistema.getOperaciones()) {
            m.addRow(new Object[]{op.getId(), op.getTipoOperacion(), op.getInmuebleCodigo(), op.getClienteId(), op.getAsesorId(), op.getValorAcordado(), op.getComision(), op.getEstadoOperacion()});
        }
        tablaOperaciones.setModel(m);
        configurarTabla(tablaOperaciones);
    }

    private void refrescarTablaAlertas() {
        if (tablaAlertas == null) return;
        DefaultTableModel m = modeloNoEditable(new Object[]{"ID", "Nivel", "Módulo", "Descripción"});
        for (Alerta a : sistema.getAlertasOrdenadas()) {
            m.addRow(new Object[]{a.getId(), a.getNivel(), a.getModuloOrigen(), a.getDescripcion()});
        }
        tablaAlertas.setModel(m);
        configurarTabla(tablaAlertas);
    }

    private void mostrarLista(String titulo, Collection<?> datos) {
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setFont(new Font("Consolas", Font.PLAIN, 14));
        if (datos == null || datos.isEmpty()) {
            area.setText("No hay resultados.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (Object o : datos) sb.append(o).append("\n");
            area.setText(sb.toString());
        }
        JOptionPane.showMessageDialog(this, new JScrollPane(area), titulo, JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarReporte(String titulo, Collection<?> datos) {
        if (areaReportes == null) return;
        StringBuilder sb = new StringBuilder(titulo).append("\n").append("=".repeat(titulo.length())).append("\n\n");
        if (datos == null || datos.isEmpty()) sb.append("No hay datos.");
        else for (Object o : datos) sb.append(o).append("\n");
        areaReportes.setText(sb.toString());
    }

    private void mostrarListaEnReporte(String titulo, Collection<?> datos) {
        mostrarReporte(titulo, datos);
    }

    private void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PropTechGUI().setVisible(true));
    }
}
