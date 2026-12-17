package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SystolicMatrixApp extends JFrame {
    private static final double[][] DEFAULT_A = {
            {1, 2, 3},
            {4, 5, 6},
            {7, 8, 9}
    };

    private static final double[][] DEFAULT_B = {
            {9, 8, 7},
            {6, 5, 4},
            {3, 2, 1}
    };

    private final SystolicMatrix matrix;
    private final SystolicCanvas canvas;
    private final Timer autoTimer;
    private final JLabel cycleLabel = new JLabel();
    private final JLabel infoLabel = new JLabel();
    private final JButton nextBtn = new JButton("Next Step");
    private final JButton playBtn = new JButton("Auto Play");
    private final JButton resetBtn = new JButton("Reset");
    private final JButton editBtn = new JButton("Edit A and B");

    public SystolicMatrixApp() {
        super("Systolic Matrix Multiplication");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        this.matrix = new SystolicMatrix(DEFAULT_A, DEFAULT_B);
        this.canvas = new SystolicCanvas(matrix);
        this.autoTimer = new Timer(900, e -> {
            if (!matrix.isFinished()) {
                advancedStep();
            } else {
                stopAutoPlay();
            }
        });
        initComponents();
        refreshUiState();
        pack();
        setMinimumSize(new Dimension(920, 870));
        setLocationRelativeTo(null);
    }

    private void advancedStep() {
        matrix.stepCycle();
        refreshUiState();
        canvas.repaint();
        if (matrix.isFinished()) {
            stopAutoPlay();
        }
    }

    public void resetSimulation() {
        stopAutoPlay();
        matrix.reset();
        refreshUiState();
        canvas.repaint();
    }

    private void stopAutoPlay() {
        autoTimer.stop();
        playBtn.setText("Auto Play");
    }

    private void openMatrixEditor() {
        stopAutoPlay();
        MatrixEditorDialog dialog = new MatrixEditorDialog(this, matrix.getMatrixA(), matrix.getMatrixB());
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            matrix.setMatrices(dialog.getResultA(), dialog.getResultB());
            refreshUiState();
            canvas.repaint();
        }
    }

    private void refreshUiState() {
        int current = matrix.getCurrentCycle();
        int total = matrix.getCycles();
        cycleLabel.setText(String.format("Step: %d / %d", current, total));
        if (current == 0) {
            infoLabel.setText("Initial state: all accumulators c[i][j] = 0. Press 'Next Step' or 'Auto Play'.");
        } else if (!matrix.isFinished()) {
            infoLabel.setText("The data wave consisting of a and b traverses the network; c' = c + a * b in each cell.");
        } else {
            infoLabel.setText("Complete simulation! The result matrix C = A * B is stored in cells.");
        }

        nextBtn.setEnabled(!matrix.isFinished());
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new BorderLayout(10, 5));
        topPanel.setBorder(new EmptyBorder(10, 14, 4, 14));
        cycleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        infoLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        topPanel.add(cycleLabel, BorderLayout.WEST);
        topPanel.add(infoLabel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);
        add(canvas, BorderLayout.CENTER);
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        controlPanel.setBorder(new EmptyBorder(0, 10, 10, 10));
        nextBtn.addActionListener(e -> advancedStep());
        playBtn.addActionListener(e -> {
            if (autoTimer.isRunning()) {
                stopAutoPlay();
            } else {
                if (matrix.isFinished()) {
                    matrix.reset();
                    refreshUiState();
                    canvas.repaint();
                }
                autoTimer.start();
                playBtn.setText("Pause");
            }
        });
        resetBtn.addActionListener(e -> resetSimulation());
        editBtn.addActionListener(e -> openMatrixEditor());

        controlPanel.add(nextBtn);
        controlPanel.add(playBtn);
        controlPanel.add(resetBtn);
        controlPanel.add(editBtn);
        add(controlPanel, BorderLayout.SOUTH);
    }

    static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SystolicMatrixApp().setVisible(true));
    }
}
