package com.proptech.view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class DashboardDecorPanel extends JPanel {
    public DashboardDecorPanel() {
        setPreferredSize(new Dimension(900, 260));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        GradientPaint gp = new GradientPaint(0, 0, new Color(236, 244, 252), 0, h, new Color(249, 251, 253));
        g2.setPaint(gp);
        g2.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 28, 28));

        g2.setColor(new Color(33, 45, 62));
        g2.setFont(new Font("Segoe UI", Font.BOLD, 26));
        g2.drawString("PropTech Enterprise", 28, 42);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        g2.setColor(new Color(95, 105, 115));
        g2.drawString("Gestión inmobiliaria inteligente con análisis, persistencia y visualización estructural.", 28, 68);

        // Skyline / city
        int baseY = h - 48;
        drawBuilding(g2, 60, baseY - 70, 70, 70, new Color(52, 152, 219));
        drawBuilding(g2, 145, baseY - 110, 85, 110, new Color(46, 204, 113));
        drawBuilding(g2, 245, baseY - 85, 72, 85, new Color(155, 89, 182));
        drawBuilding(g2, 333, baseY - 140, 96, 140, new Color(230, 126, 34));
        drawBuilding(g2, 445, baseY - 95, 80, 95, new Color(52, 73, 94));

        // Decorative graph nodes
        drawNode(g2, w - 255, 88, "C1", new Color(52, 152, 219));
        drawNode(g2, w - 155, 56, "I1", new Color(46, 204, 113));
        drawNode(g2, w - 78, 110, "I2", new Color(46, 204, 113));
        drawNode(g2, w - 205, 155, "C2", new Color(52, 152, 219));
        drawNode(g2, w - 95, 175, "I3", new Color(46, 204, 113));
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(new Color(170, 180, 190));
        g2.drawLine(w - 255, 88, w - 155, 56);
        g2.drawLine(w - 255, 88, w - 78, 110);
        g2.drawLine(w - 205, 155, w - 95, 175);
        g2.drawLine(w - 205, 155, w - 155, 56);

        drawBadge(g2, 28, h - 88, "Persistencia automática CSV");
        drawBadge(g2, 250, h - 88, "Reportes y ranking");
        drawBadge(g2, 432, h - 88, "Grafo visual");
        drawBadge(g2, 580, h - 88, "Árboles, colas, pilas y hash");

        g2.setColor(new Color(125, 135, 145));
        g2.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        g2.drawString("Panel decorativo del sistema · edición final", 28, h - 20);
    }

    private void drawBuilding(Graphics2D g2, int x, int y, int w, int h, Color color) {
        g2.setColor(new Color(0, 0, 0, 18));
        g2.fillRoundRect(x + 5, y + 6, w, h, 16, 16);

        g2.setColor(color);
        g2.fillRoundRect(x, y, w, h, 16, 16);

        g2.setColor(new Color(255, 255, 255, 90));
        for (int row = y + 12; row < y + h - 12; row += 18) {
            for (int col = x + 10; col < x + w - 10; col += 16) {
                g2.fillRoundRect(col, row, 8, 10, 4, 4);
            }
        }
    }

    private void drawNode(Graphics2D g2, int x, int y, String txt, Color color) {
        int r = 38;
        g2.setColor(new Color(0, 0, 0, 24));
        g2.fillOval(x - r / 2 + 3, y - r / 2 + 3, r, r);

        g2.setColor(color);
        g2.fillOval(x - r / 2, y - r / 2, r, r);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(txt, x - fm.stringWidth(txt) / 2, y + 4);
    }

    private void drawBadge(Graphics2D g2, int x, int y, String text) {
        Font font = new Font("Segoe UI", Font.BOLD, 12);
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics(font);
        int bw = fm.stringWidth(text) + 18;
        int bh = 28;

        g2.setColor(new Color(255, 255, 255, 220));
        g2.fillRoundRect(x, y, bw, bh, 14, 14);

        g2.setColor(new Color(208, 218, 230));
        g2.drawRoundRect(x, y, bw, bh, 14, 14);

        g2.setColor(new Color(63, 73, 83));
        g2.drawString(text, x + 9, y + 18);
    }
}
