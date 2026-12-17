package org.example;
import javax.swing.*;
import java.awt.*;

public class MatrixEditorDialog extends JDialog {
    private final int size;
    private final JTextField[][] fieldsA;
    private final JTextField[][] fieldsB;

    private boolean confirmed = false;
    private double[][] resultA;
    private double[][] resultB;

    public MatrixEditorDialog(Frame frame, double[][] currentA, double[][] currentB) {
        super(frame, "Modify value of matrix A and B", true);
        this.size = currentA.length;
        this.fieldsA = new JTextField[size][size];
        this.fieldsB = new JTextField[size][size];

        setLayout(new BorderLayout(10, 10));

        JPanel matricesPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        matricesPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));

        JPanel panelA = new JPanel(new GridLayout(size, size, 5, 5));
        panelA.setBorder(BorderFactory.createTitledBorder("Matrix A (" + size + "x" + size + ")"));

        JPanel panelB = new JPanel(new GridLayout(size, size, 5, 5));
        panelB.setBorder(BorderFactory.createTitledBorder("Matrix B (" + size + "x" + size + ")"));

        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                fieldsA[i][j] = new JTextField(formatNum(currentA[i][j]), 4);
                fieldsB[i][j] = new JTextField(formatNum(currentB[i][j]), 4);
                panelA.add(fieldsA[i][j]);
                panelB.add(fieldsB[i][j]);
            }
        }

        matricesPanel.add(panelA);
        matricesPanel.add(panelB);
        add(matricesPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveBtn = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> save());
        cancelBtn.addActionListener(e -> dispose());

        buttonsPanel.add(saveBtn);
        buttonsPanel.add(cancelBtn);
        add(buttonsPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(frame);
    }

    private void save() {
        double[][] parsedA = new double[size][size];
        double[][] parsedB = new double[size][size];
        try {
            for (int i = 0; i < size; i++) {
                for (int j = 0; j < size; j++) {
                    parsedA[i][j] = Double.parseDouble(fieldsA[i][j].getText().trim());
                    parsedB[i][j] = Double.parseDouble(fieldsB[i][j].getText().trim());
                }
            }
            this.resultA = parsedA;
            this.resultB = parsedB;
            this.confirmed = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter just valid value",
                    "Format Error",
                    JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
    }

    private static String formatNum(double val) {
        if (Math.abs(val - Math.round(val)) < 1e-9) {
            return Long.toString(Math.round(val));
        }
        return Double.toString(val);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public double[][] getResultA() {
        return resultA;
    }

    public double[][] getResultB() {
        return resultB;
    }
}