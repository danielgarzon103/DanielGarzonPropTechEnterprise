package com.proptech.view;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

public class GrafoVisualPanel extends JPanel {
    private final Map<String, List<String>> adyacencias = new LinkedHashMap<>();

    public GrafoVisualPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(900, 520));
    }

    public void actualizarDesdeTexto(String textoGrafo) {
        adyacencias.clear();

        if (textoGrafo == null || textoGrafo.trim().isEmpty()) {
            repaint();
            return;
        }

        String[] lineas = textoGrafo.split("\\R");
        for (String linea : lineas) {
            if (!linea.contains("->")) continue;

            String[] partes = linea.split("->");
            if (partes.length < 2) continue;

            String nodo = partes[0].trim();
            String lista = partes[1].trim()
                    .replace("[", "")
                    .replace("]", "");

            List<String> vecinos = new ArrayList<>();
            if (!lista.isEmpty()) {
                for (String v : lista.split(",")) {
                    String limpio = v.trim();
                    if (!limpio.isEmpty()) vecinos.add(limpio);
                }
            }

            adyacencias.put(nodo, vecinos);
        }

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (adyacencias.isEmpty()) {
            g2.setColor(new Color(90, 90, 90));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2.drawString("No hay relaciones para graficar todavía.", 40, 60);
            return;
        }

        Set<String> clientes = new TreeSet<>();
        Set<String> inmuebles = new TreeSet<>();

        for (String nodo : adyacencias.keySet()) {
            if (nodo.startsWith("C:")) clientes.add(nodo);
            if (nodo.startsWith("I:")) inmuebles.add(nodo);

            for (String vecino : adyacencias.get(nodo)) {
                if (vecino.startsWith("C:")) clientes.add(vecino);
                if (vecino.startsWith("I:")) inmuebles.add(vecino);
            }
        }

        Map<String, Point> posiciones = new HashMap<>();

        int ancho = getWidth();
        int margenSuperior = 80;
        int espacioClientes = Math.max(70, (getHeight() - 140) / Math.max(1, clientes.size()));
        int espacioInmuebles = Math.max(70, (getHeight() - 140) / Math.max(1, inmuebles.size()));

        int i = 0;
        for (String cliente : clientes) {
            posiciones.put(cliente, new Point(140, margenSuperior + i * espacioClientes));
            i++;
        }

        i = 0;
        for (String inmueble : inmuebles) {
            posiciones.put(inmueble, new Point(ancho - 170, margenSuperior + i * espacioInmuebles));
            i++;
        }

        g2.setStroke(new BasicStroke(2f));
        g2.setColor(new Color(170, 180, 190));

        for (String nodo : adyacencias.keySet()) {
            Point p1 = posiciones.get(nodo);
            if (p1 == null) continue;

            for (String vecino : adyacencias.get(nodo)) {
                Point p2 = posiciones.get(vecino);
                if (p2 == null) continue;

                // Dibujar una sola vez de cliente a inmueble.
                if (nodo.startsWith("C:") && vecino.startsWith("I:")) {
                    g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                }
            }
        }

        dibujarTitulo(g2);
        for (String cliente : clientes) dibujarNodo(g2, posiciones.get(cliente), cliente, new Color(52, 152, 219));
        for (String inmueble : inmuebles) dibujarNodo(g2, posiciones.get(inmueble), inmueble, new Color(46, 204, 113));
    }

    private void dibujarTitulo(Graphics2D g2) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 20));
        g2.setColor(new Color(33, 45, 62));
        g2.drawString("Grafo visual de relaciones cliente-inmueble", 30, 35);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        g2.setColor(new Color(80, 80, 80));
        g2.drawString("Azul = clientes   |   Verde = inmuebles   |   Línea = consulta o visita", 30, 58);
    }

    private void dibujarNodo(Graphics2D g2, Point p, String texto, Color color) {
        if (p == null) return;

        int radio = 54;
        g2.setColor(new Color(0, 0, 0, 25));
        g2.fillOval(p.x - radio / 2 + 3, p.y - radio / 2 + 4, radio, radio);

        g2.setColor(color);
        g2.fillOval(p.x - radio / 2, p.y - radio / 2, radio, radio);

        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2f));
        g2.drawOval(p.x - radio / 2, p.y - radio / 2, radio, radio);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        String corto = texto.length() > 9 ? texto.substring(0, 9) : texto;
        int tx = p.x - fm.stringWidth(corto) / 2;
        int ty = p.y + fm.getAscent() / 2 - 3;
        g2.drawString(corto, tx, ty);
    }
}
