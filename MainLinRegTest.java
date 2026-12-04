public class MainLinRegTest {
    public static void main(String[] args) {
        // 1. Load the raw features matrix (including the bias column of 1s)
        double[][] array2D = {
                { 1.0, 70.0, 2.0, 10.0 },
                { 1.0, 85.0, 3.0, 15.0 },
                { 1.0, 110.0, 3.0, 5.0 },
                { 1.0, 95.0, 2.0, 20.0 },
                { 1.0, 130.0, 4.0, 2.0 }
        };

        // 2. Load the target vector Y (Prices in thousands of USD)
        double[][] targetData = {
                { 190.0 },
                { 220.0 },
                { 300.0 },
                { 210.0 },
                { 364.0 }
        };

        // Instantiate custom Matrix classes based on dimensions
        // (Assuming your constructor looks like Matrix(double[][] data))
        Matrix rawX = new Matrix(array2D);
        Matrix Y = new Matrix(targetData);

        // 3. Configure Hyperparameters
        int featuresCount = rawX.getCols(); // Should be 4 (Bias, X1, X2, X3)
        double learningRate = 0.1; // Stable and efficient thanks to your Z-score
        int epochs = 1000; // Enough steps to reach precise convergence

        // 4. Instantiate and Train the Model
        LinearRegression model = new LinearRegression(featuresCount, learningRate, epochs);

        System.out.println("Training the model... Please wait.");
        model.train(rawX, Y);
        System.out.println("Training complete!\n");

        // 5. Display the Results using your new toString() method
        System.out.println(model.toString());
    }
}