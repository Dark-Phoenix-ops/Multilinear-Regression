import java.util.Locale;

public class LinearRegression {

    // Attributes
    private Matrix W;
    private int features;
    private double learningRate;
    private int epochs;
    private double costFunction;

    // Métricas guardadas como atributos para el reporte
    private double ssTot;
    private double ssRes;
    private double ssReg;
    private double mse;
    private double r2;
    private double adjR2;
    private double rmse;
    private double mae;
    private double fStat;
    private double aic;
    private double bic;
    private double durbinWatson;

    // Constructor
    public LinearRegression(int features, double learningRate, int epochs) {
        this.W = new Matrix(features, 1);
        this.features = features;
        this.learningRate = learningRate;
        this.epochs = epochs;
        this.costFunction = 0.0;
    }

    // Método train
    public void train(Matrix rawX, Matrix Y) {
        Matrix X = new Matrix(rawX);
        Vector mu = new Vector(features - 1);
        Vector sigma = new Vector(features - 1);
        for (int j = 1; j < X.getCols(); j++) {
            Vector column = X.getColumn(j);
            mu.set(j - 1, column.average());
            sigma.set(j - 1, column.standardDeviation());
            X.setColumn(j, column.zScore());
        }

        int m = X.getRows();
        Matrix predictions = new Matrix(m, 1);
        Matrix error = new Matrix(m, 1);
        Matrix XT = X.transpose();
        Matrix gradient = new Matrix(features, 1);

        double scalar = 2.0 * learningRate / (double) m;

        for (int i = 0; i <= this.epochs; i++) {
            X.multiplyInto(W, predictions);

            error.setColumn(0, predictions.getColumn(0));
            error.subtractInPlace(Y);

            this.costFunction = error.getColumn(0).dotProduct(error.getColumn(0));
            this.costFunction = costFunction / m;

            XT.multiplyInto(error, gradient);
            gradient.scaleInPlace(scalar);

            W.subtractInPlace(gradient);

            if (costFunction < 1e-10) {
                break;
            }
        }

        double tmp = 0.0;
        for (int i = 1; i < W.getRows(); i++) {
            W.set(i, 0, W.get(i, 0) / sigma.get(i - 1));
            tmp += W.get(i, 0) * mu.get(i - 1);
        }
        W.set(0, 0, W.get(0, 0) - tmp);

        // Se calculan las métricas al finalizar el entrenamiento
        this.ssTot = getSStot(Y);
        this.ssRes = getSSres(rawX, Y);
        this.ssReg = getSSreg(rawX, Y);
        this.mse = getMSE(rawX, Y);
        this.r2 = getRSquared(rawX, Y);
        this.adjR2 = getAdjustedRSquared(rawX, Y);
        this.rmse = getRMSE(rawX, Y);
        this.mae = getMAE(rawX, Y);
        this.fStat = getFStatistic(rawX, Y);
        this.aic = getAIC(rawX, Y);
        this.bic = getBIC(rawX, Y);
        this.durbinWatson = getDurbinWatson(rawX, Y);
    }

    // Predicción
    public Matrix predict(Matrix newX) {
        Matrix result = new Matrix(newX.getRows(), 1);
        newX.multiplyInto(this.W, result);
        return result;
    }

    // --- 1. MÉTODOS DE SUMA DE CUADRADOS ---

    public double getSStot(Matrix Y) {
        Vector yVec = Y.getColumn(0);
        double mean = yVec.average();
        double ssTot = 0.0;
        for (int i = 0; i < yVec.getDimension(); i++) {
            double diff = yVec.get(i) - mean;
            ssTot += diff * diff;
        }
        return ssTot;
    }

    public double getSSres(Matrix X, Matrix Y) {
        Vector yReal = Y.getColumn(0);
        Vector yPred = predict(X).getColumn(0);
        Vector error = yReal.subtract(yPred);
        return error.dotProduct(error);
    }

    public double getSSreg(Matrix X, Matrix Y) {
        return getSStot(Y) - getSSres(X, Y);
    }

    // --- 2. MÉTODOS DE MÉTRICAS ESTADÍSTICAS ---

    public double getMSE(Matrix X, Matrix Y) {
        double ssRes = getSSres(X, Y);
        int m = X.getRows();
        return ssRes / m;
    }

    public double getRSquared(Matrix X, Matrix Y) {
        double ssRes = getSSres(X, Y);
        double ssTot = getSStot(Y);
        return 1.0 - (ssRes / ssTot);
    }

    public double getAdjustedRSquared(Matrix X, Matrix Y) {
        double r2Value = getRSquared(X, Y);
        int m = X.getRows();
        int p = this.features - 1;
        return 1.0 - (((1.0 - r2Value) * (m - 1)) / (m - p - 1));
    }

    public double getRMSE(Matrix X, Matrix Y) {
        return Math.sqrt(getMSE(X, Y));
    }

    public double getMAE(Matrix X, Matrix Y) {
        Vector yReal = Y.getColumn(0);
        Vector yPred = predict(X).getColumn(0);
        Vector error = yReal.subtract(yPred);

        double sumAbsError = 0.0;
        for (int i = 0; i < error.getDimension(); i++) {
            sumAbsError += Math.abs(error.get(i));
        }
        return sumAbsError / X.getRows();
    }

    // --- 3. MÉTODOS ADICIONALES DEL PDF (SIGNIFICANCIA Y DIAGNÓSTICO) ---

    public double getFStatistic(Matrix X, Matrix Y) {
        int n = X.getRows();
        int p = this.features - 1;
        double ssReg = getSSreg(X, Y);
        double ssRes = getSSres(X, Y);
        double msReg = ssReg / p;
        double msRes = ssRes / (n - p - 1);
        return msReg / msRes;
    }

    public double getAIC(Matrix X, Matrix Y) {
        int n = X.getRows();
        int p = this.features - 1;
        double ssRes = getSSres(X, Y);
        return n * Math.log(ssRes / n) + 2.0 * (p + 1);
    }

    public double getBIC(Matrix X, Matrix Y) {
        int n = X.getRows();
        int p = this.features - 1;
        double ssRes = getSSres(X, Y);
        return n * Math.log(ssRes / n) + (p + 1) * Math.log(n);
    }

    public double getDurbinWatson(Matrix X, Matrix Y) {
        Vector yReal = Y.getColumn(0);
        Vector yPred = predict(X).getColumn(0);
        Vector error = yReal.subtract(yPred);

        double sumDiffSq = 0.0;
        for (int i = 1; i < error.getDimension(); i++) {
            double diff = error.get(i) - error.get(i - 1);
            sumDiffSq += diff * diff;
        }
        double ssRes = getSSres(X, Y);
        return sumDiffSq / ssRes;
    }

    // --- 4. REPORTE EN toString() ---

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        sb.append("=========================================\n");
        sb.append("        Linear Regression Results        \n");
        sb.append("=========================================\n");
        sb.append(String.format(Locale.US, "Hyperparameters:\n"));
        sb.append(String.format(Locale.US, " - Learning Rate : %.6f\n", this.learningRate));
        sb.append(String.format(Locale.US, " - Total Epochs  : %d\n", this.epochs));
        sb.append(String.format(Locale.US, " - Final Cost MSE: %.6f\n\n", this.costFunction));

        sb.append("Model Parameters:\n");
        sb.append(String.format(Locale.US, " - w0 (Bias)     : %+f\n", this.W.get(0, 0)));
        for (int i = 1; i < this.features; i++) {
            sb.append(String.format(Locale.US, " - w%d (Feature %d): %+f\n", i, i, this.W.get(i, 0)));
        }

        sb.append("\nMathematical Equation:\n");
        sb.append(" Y = ");
        sb.append(String.format(Locale.US, "%f", this.W.get(0, 0)));
        for (int i = 1; i < this.features; i++) {
            double weight = this.W.get(i, 0);
            if (weight >= 0) {
                sb.append(String.format(Locale.US, " + %f*X%d", weight, i));
            } else {
                sb.append(String.format(Locale.US, " - %f*X%d", Math.abs(weight), i));
            }
        }

        sb.append("\n\nEvaluation Metrics:\n");
        sb.append(String.format(Locale.US, " - SS Tot       : %.6f\n", this.ssTot));
        sb.append(String.format(Locale.US, " - SS Res       : %.6f\n", this.ssRes));
        sb.append(String.format(Locale.US, " - SS Reg       : %.6f\n", this.ssReg));
        sb.append(String.format(Locale.US, " - MSE          : %.6f\n", this.mse));
        sb.append(String.format(Locale.US, " - RMSE         : %.6f\n", this.rmse));
        sb.append(String.format(Locale.US, " - MAE          : %.6f\n", this.mae));
        sb.append(String.format(Locale.US, " - R2           : %.6f\n", this.r2));
        sb.append(String.format(Locale.US, " - Adjusted R2  : %.6f\n", this.adjR2));
        sb.append(String.format(Locale.US, " - F-Statistic  : %.6f\n", this.fStat));
        sb.append(String.format(Locale.US, " - AIC          : %.6f\n", this.aic));
        sb.append(String.format(Locale.US, " - BIC          : %.6f\n", this.bic));
        sb.append(String.format(Locale.US, " - Durbin-Watson: %.6f\n", this.durbinWatson));
        sb.append("=========================================");

        return sb.toString();
    }
}