package org.example;

import javax.swing.*;
import java.awt.*;

public class SystolicCanvas extends JPanel {
    private final SystolicMatrix matrix;

    public SystolicCanvas(SystolicMatrix matrix) {
        this.matrix = matrix;
        setBackground(Color.LIGHT_GRAY);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int n = matrix.getSize();
        int cellSize = 96;
        int gapX = 68;
        int gapY = 68;
        int startX = 250;
        int startY = 175;

        g2d.setStroke(new BasicStroke(2.0f));
        g2d.setColor(new Color(90, 90, 90));

        // Sagetile orizontale si cozile de intrare A (din stanga)
        for (int i = 0; i < n; i++) {
            int yCenter = startY + i * (cellSize + gapY) + cellSize / 2;
            int leftEdgeX = startX;
            drawArrow(g2d, leftEdgeX - 55, yCenter, leftEdgeX, yCenter);
            drawRowInputQueue(g2d, i, leftEdgeX - 62, yCenter);

            for (int j = 0; j < n; j++) {
                int x = startX + j * (cellSize + gapX);
                int y = startY + i * (cellSize + gapY);

                if (j + 1 < n) {
                    int nextX = startX + (j + 1) * (cellSize + gapX);
                    drawArrow(g2d, x + cellSize, y + cellSize / 2, nextX, y + cellSize / 2);
                } else {
                    drawArrow(g2d, x + cellSize, y + cellSize / 2, x + cellSize + 40, y + cellSize / 2);
                }

                if (i + 1 < n) {
                    int nextY = startY + (i + 1) * (cellSize + gapY);
                    drawArrow(g2d, x + cellSize / 2, y + cellSize, x + cellSize / 2, nextY);
                } else {
                    drawArrow(g2d, x + cellSize / 2, y + cellSize, x + cellSize / 2, y + cellSize + 40);
                }
            }
        }

        for (int j = 0; j < n; j++) {
            int xCenter = startX + j * (cellSize + gapX) + cellSize / 2;
            drawArrow(g2d, xCenter, startY - 55, xCenter, startY);
            drawColInputQueue(g2d, j, xCenter, startY - 62);
        }

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                int x = startX + j * (cellSize + gapX);
                int y = startY + i * (cellSize + gapY);
                drawProcessingElement(g2d, i, j, x, y, cellSize);
            }
        }

        drawRoleBox(g2d, getWidth() - 210, 30);
    }

    private void drawRowInputQueue(Graphics2D g2d, int row, int endX, int yCenter) {
        int n = matrix.getSize();
        int currentCycle = matrix.getCurrentCycle();
        double[][] matrixA = matrix.getMatrixA();
        g2d.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2d.setColor(new Color(150, 35, 35));
        StringBuilder sb = new StringBuilder();
        for (int i = n - 1; i >= 0; i--) {
            int arrivalStep = row + i;
            if (arrivalStep >= currentCycle) {
                sb.append(SystolicMatrix.formatNum(matrixA[row][i])).append(" ");
            }
        }
        String text = sb.toString().trim();
        if (text.isEmpty()) {
            text = "(Empty)";
        }
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString(text, endX - fm.stringWidth(text) - 6, yCenter + 5);
    }

    private void drawColInputQueue(Graphics2D g2d, int col, int xCenter, int endY) {
        int n = matrix.getSize();
        int currentCycle = matrix.getCurrentCycle();
        double[][] matrixB = matrix.getMatrixB();
        g2d.setFont(new Font("SansSerif", Font.BOLD, 13));
        g2d.setColor(new Color(25, 95, 45));
        int offsetY = endY - 8;
        boolean any = false;
        for (int i = 0; i < n; i++) {
            int arrivalStep = col + i;
            if (arrivalStep >= currentCycle) {
                String str = SystolicMatrix.formatNum(matrixB[i][col]);
                FontMetrics fm = g2d.getFontMetrics();
                g2d.drawString(str, xCenter - fm.stringWidth(str) / 2, offsetY);
                offsetY -= 16;
                any = true;
            }
        }
        if (!any) {
            String empty = "(empty)";
            FontMetrics fm = g2d.getFontMetrics();
            g2d.drawString(empty, xCenter - fm.stringWidth(empty) / 2, endY - 8);
        }
    }

    private void drawProcessingElement(Graphics2D g2d, int i, int j, int x, int y, int size) {
        double aValue = matrix.getAIn(i, j);
        double bValue = matrix.getBIn(i, j);
        double cValue = matrix.getAccumulatorC(i, j);
        boolean active = matrix.getCurrentCycle() > 0 && (aValue != 0.0 || bValue != 0.0);

        if (active) {
            g2d.setColor(new Color(225, 240, 255));
            g2d.fillRoundRect(x, y, size, size, 12, 12);
            g2d.setColor(new Color(30, 100, 200));
            g2d.setStroke(new BasicStroke(2.5f));
        } else {
            g2d.setColor(new Color(238, 240, 244));
            g2d.fillRoundRect(x, y, size, size, 12, 12);
            g2d.setColor(new Color(110, 115, 125));
            g2d.setStroke(new BasicStroke(1.8f));
        }
        g2d.drawRoundRect(x, y, size, size, 12, 12);

        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString(String.format("P%d,%d", i + 1, j + 1), x + 8, y + 18);

        g2d.setColor(new Color(15, 25, 45));
        g2d.setFont(new Font("SansSerif", Font.BOLD, 20));
        String cStr = SystolicMatrix.formatNum(cValue);
        FontMetrics fm = g2d.getFontMetrics();
        g2d.drawString("c=" + cStr, x + (size - fm.stringWidth("c=" + cStr)) / 2, y + 52);

        g2d.setFont(new Font("Monospaced", Font.PLAIN, 11));
        g2d.setColor(new Color(160, 40, 40));
        g2d.drawString(String.format("a:%s b:%s",
                SystolicMatrix.formatNum(aValue),
                SystolicMatrix.formatNum(bValue)), x + 10, y + 71);

        g2d.setColor(new Color(80, 80, 90));
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2d.drawString(matrix.getLastOperation(i, j), x + 10, y + 87);
    }

    private void drawRoleBox(Graphics2D g2d, int x, int y) {
        g2d.setColor(new Color(250, 250, 250));
        g2d.fillRoundRect(x, y, 185, 95, 10, 10);
        g2d.setColor(new Color(180, 185, 195));
        g2d.drawRoundRect(x, y, 185, 95, 10, 10);

        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2d.drawString("Rule of cell : ", x + 12, y + 20);
        g2d.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g2d.drawString("a' = a", x + 12, y + 42);
        g2d.drawString("b' = b", x + 12, y + 60);
        g2d.drawString("c' = c + a * b", x + 12, y + 78);
    }

    private void drawArrow(Graphics2D g2d, int x1, int y1, int x2, int y2) {
        g2d.drawLine(x1, y1, x2, y2);
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int arrowLen = 8;
        int ax1 = (int) (x2 - arrowLen * Math.cos(angle - Math.PI / 6));
        int ay1 = (int) (y2 - arrowLen * Math.sin(angle - Math.PI / 6));
        int ax2 = (int) (x2 - arrowLen * Math.cos(angle + Math.PI / 6));
        int ay2 = (int) (y2 - arrowLen * Math.sin(angle + Math.PI / 6));
        g2d.drawLine(x2, y2, ax1, ay1);
        g2d.drawLine(x2, y2, ax2, ay2);
    }
}