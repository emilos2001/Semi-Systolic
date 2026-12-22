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
        validateMatrix(matrixA, matrixB, 0);
        if (matrixA.length != matrixB.length && matrixA[0].length != matrixB[0].length) {
            throw new IllegalArgumentException("Matrices A and B must have the same square dimension");
        }
        this.matrixA = copyMatrix(matrixA);
        this.matrixB = copyMatrix(matrixB);
        this.size = matrixA.length;
        this.cycles = 3 * size - 2;
        reset();
    }

    private static void validateMatrix(double[][] matrixA, double[][] matrixB, int expected) {
        int a = matrixA.length;
        int b = matrixB.length;
        if (a == 0 || a != b || (expected > 0 && expected != a)) {
            throw new IllegalArgumentException("Matrices must be square and of equal size.");
        }
        for (int i = 0; i < a; i++) {
            if (matrixA[i].length != a || matrixB[i].length != a) {
                throw new IllegalArgumentException("Matrices must be square and of equal size.");
            }
        }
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
        validateMatrix(newA, newB, 0);
        if (newA.length != newB.length && newA[0].length != matrixB[0].length) {
            throw new IllegalArgumentException("Matrices A and B must have the same square dimension");
        }
        for (int i = 0; i < size; i++) {
            if (newA[i].length != size || newB[i].length != size) {
                throw new IllegalArgumentException("The size of matrices must be " + size + "x" + size + ".");
            }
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

    public void stepCycle() {
        if (isFinished()) {
            return;
        }
        int stepIndex = currentCycle;
        currentCycle++;
        double[][] nextAIn = new double[size][size];
        double[][] nextBIn = new double[size][size];
        for(int i = 0; i < size; i++){
            for(int j = 0; j < size; j++){
                if (j == 0){
                    int kA = stepIndex - i;
                    if(kA >= 0 && kA < size){
                        nextAIn[i][0] = matrixA[i][kA];
                    } else {
                        nextAIn[i][0] = 0.0;
                    }
                } else {
                    nextAIn[i][j] = aIn[i][j - 1];
                }
                if (i == 0){
                    int kA = stepIndex - j;
                    if (kA >= 0 && kA < size){
                        nextBIn[0][j] = matrixB[kA][j];
                    } else {
                        nextBIn[0][j] = 0.0;
                    }
                } else {
                    nextBIn[i][j] = bIn[i - 1][j];
                }
            }
        }
        aIn = nextAIn;
        bIn = nextBIn;
        for(int i = 0; i < size; i++){
            for(int j = 0; j < size; j++){
                double aVal = aIn[i][j];
                double bVal = bIn[i][j];
                double prevC = accumulatorC[i][j];
                accumulatorC[i][j] = prevC + aVal * bVal;
                lastOperations[i][j] = String.format("%s + %s*%s",
                        formatNum(prevC), formatNum(aVal), formatNum(bVal));
            }
        }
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
