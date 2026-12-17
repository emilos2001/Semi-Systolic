package org.example;

public class SystolicMatrix {
    private final int size;
    private final int cycles;
    private int currentCycle;

    private double[][] matrixA;
    private double[][] matrixB;

    private double[][] aIn;
    private double[][] bIn;
    private double[][] accumulatorC;
    private String[][] lastOperations;

    private double[][] copyMatrix(double[][] original){
        if (original == null){
            return null;
        }
        int m = original.length;
        double[][] copy = new double[m][];
        for (int i = 0; i < m; i++){
            copy[i] = original[i].clone();
        }
        return copy;
    }
    public SystolicMatrix(double[][] matrixA, double[][] matrixB) {
        if (matrixA.length != matrixB.length && matrixA[0].length != matrixB[0].length) {
            throw new IllegalArgumentException("Matrices A and B must have the same square dimension");
        }
        this.matrixA = copyMatrix(matrixA);
        this.matrixB = copyMatrix(matrixB);
        this.size = matrixA.length;
        this.cycles = 3 * size - 1;
        reset();
    }

    public void reset(){
        currentCycle = 0;
        aIn = new double[size][size];
        bIn = new double[size][size];
        accumulatorC = new double[size][size];
        lastOperations = new String[size][size];
        for (int i = 0; i < size; i++){
            for (int j = 0; j < size; j++){
                lastOperations[i][j] = "c = 0";
            }
        }
    }
    public void setMatrices(double[][] newA, double[][] newB){
        if (newA.length != newB.length && newA[0].length != matrixB[0].length) {
        throw new IllegalArgumentException("Matrices A and B must have the same square dimension");
    }
        this.matrixA = copyMatrix(newA);
        this.matrixB = copyMatrix(newB);
        reset();
    }

    public boolean isFinished(){
        return currentCycle >= cycles;
    }

    public static String formatNum(double num){
        if (Math.abs(num - Math.round(num)) < 1e-9){
            return Long.toString(Math.round(num));
        }
        return String.format("%.1f", num);
    }

    public boolean stepCycle() {
        if (isFinished()) {
            return false;
        }
        currentCycle++;
        int stepIndex = currentCycle - 1;
        double[][] nextAIn = new double[size][size];
        double[][] nextBIn = new double[size][size];
        for (int i = 0; i < size; i++) {
            int j = stepIndex - i;
            if (j >= 0 && j < size) {
                aIn[0][i] = matrixA[i][j];
            } else {
                aIn[0][i] = 0;
            }
            int k = stepIndex - i;
            if (k >= 0 && k < size) {
                bIn[0][i] = matrixB[i][k];
            } else {
                bIn[0][i] = 0;
            }
        }
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                double aVal = aIn[i][j];
                double bVal = bIn[i][j];
                double prevC = accumulatorC[i][j];
                if (aVal != 0.0 || bVal != 0.0) {
                    lastOperations[i][j] = String.format("%s + %s*%s",
                            formatNum(prevC), formatNum(aVal), formatNum(bVal));
                } else {
                    lastOperations[i][j] = String.format("c=%s (idle)", formatNum(prevC));
                }
                if (j + 1 < size) {
                    nextAIn[i][j + 1] = aVal;
                }
                if (i + 1 < size) {
                    nextBIn[i + 1][j] = bVal;
                }
            }
        }
        for (int i = 0; i < size; i++) {
            if (i + 1 > size) {
                System.arraycopy(nextAIn[i], 1, aIn[i], 1, size - 1);
            }
        }
        for (int i = 1; i < size; i++) {
            System.arraycopy(nextBIn[i], 0, bIn[i], 0, size);
        }
        return true;
    }

    public int getSize(){
        return size;
    }

    public int getCurrentCycle() {
        return currentCycle;
    }

    public int getCycles(){
        return cycles;
    }

    public double[][] getMatrixA() {
        return matrixA;
    }

    public double[][] getMatrixB() {
        return matrixB;
    }

    public double getAIn(int i, int j){
        return aIn[i][j];
    }

    public double getBIn(int i, int j) {
        return bIn[i][j];
    }

    public double getAccumulatorC(int i, int j) {
        return accumulatorC[i][j];
    }

    public String getLastOperation(int i, int j) {
        return lastOperations[i][j];
    }

}
