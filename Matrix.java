
public class Matrix {

    // The core attributes: Encapsulated and secure
    private int rows;
    private int cols;
    private double[] data; // The Flat Array!

    // -------------------------------------------------------------
    // 1. Zero-filled Constructor
    // Task: Initialize rows, cols, and the 1D data array.
    // Note: Java automatically fills double[] with 0.0, so no loop needed!
    public Matrix(int rows, int cols) {
        // Your code here...
        this.rows = rows;
        this.cols = cols;
        this.data = new double[rows * cols];
    }

    // -------------------------------------------------------------
    // 2. Constant Value Constructor
    // Task: Initialize the matrix and fill ALL elements with 'value'.
    public Matrix(int rows, int cols, double value) {
        // Your code here...
        this.rows = rows;
        this.cols = cols;
        this.data = new double[rows * cols];
        for (int i = 0; i < data.length; i++) {
            this.data[i] = value;
        }
    }

    // -------------------------------------------------------------
    // 3. The 2D Array Converter Constructor
    // Task: Accept a standard Java 2D array and flatten it into our 1D array.
    // Tip: Use nested loops (i for rows, j for cols) and our mapping formula.
    public Matrix(double[][] input2D) {
        // 1. Get rows = input2D.length
        // 2. Get cols = input2D[0].length
        // 3. Initialize this.data
        // 4. Nested loops to copy values safely
        this.rows = input2D.length;
        this.cols = input2D[0].length;
        this.data = new double[rows * cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                data[i * this.cols + j] = input2D[i][j];
            }
        }

    }

    // -------------------------------------------------------------
    // Copy constructor
    public Matrix(Matrix other) {
        this.rows = other.rows;
        this.cols = other.cols;
        this.data = other.data.clone();
    }

    // -------------------------------------------------------------
    // 4. Core Accessors (Getters & Setters)

    public int getRows() {
        return this.rows;
    }

    public int getCols() {
        return this.cols;
    }

    // Task: Return the value at (i, j).
    // Tip: Add an if-statement to throw IndexOutOfBoundsException if i or j are
    // invalid!
    public double get(int i, int j) {
        // Your code here...
        if ((i < 0 || j < 0) || (i >= this.rows || j >= this.cols)) {
            throw new IndexOutOfBoundsException(
                    "Error: indexes out of range. Curren dimensions (rows, cols) = (" + this.rows + "," + this.cols + ")");
        }
        return this.data[i * this.cols + j];
    }

    // Task: Set 'value' at (i, j).
    // Tip: Add index validation here too!
    public void set(int i, int j, double value) {
        // Your code here...
        if ((i < 0 || j < 0) || (i >= this.rows || j >= this.cols)) {
            throw new IndexOutOfBoundsException(
                    "Error: indexes out of range. Curren dimensions (rows, cols) = (" + this.rows + "," + this.cols + ")");
        }
        this.data[i * this.cols + j] = value;
    }

    // Task: Return the full i-th row of the matrix.
    public Vector getRow(int i) {
        if (i < 0 || i >= this.rows) {
            throw new IndexOutOfBoundsException("Error: index out of range, cannot return ith row");
        }
        Vector result = new Vector(this.cols);
        for (int j = 0; j < this.cols; j++) {
            result.set(j, this.get(i, j));
        }
        return result;
    }

    // Task: Return the full j-th column of the matix
    public Vector getColumn(int j) {
        if (j < 0 || j >= this.cols) {
            throw new IndexOutOfBoundsException("Error: index out of range, cannot return jth column");
        }
        Vector result = new Vector(this.rows);
        for (int i = 0; i < this.rows; i++) {
            result.set(i, this.get(i, j));
        }
        return result;
    }

    // Task: Replace the entire jth column with the new input Vector
    public void setColumn(int j, Vector colVec) {
        if (colVec.getDimension() != this.rows) {
            throw new IllegalArgumentException("Error: rows in vector are incorrect");
        }
        for (int i = 0; i < this.rows; i++) {
            this.data[i * cols + j] = colVec.get(i);
        }
    }

    // -------------------------------------------------------------
    // Methods for operations with matrices
    //
    public Matrix scale(double scalar) {
        Matrix result = new Matrix(this.rows, this.cols);
        int dim = this.rows * this.cols;
        for (int i = 0; i < dim; i++) {
            result.data[i] = this.data[i] * scalar;
        }
        return result;
    }

    public Matrix add(Matrix other) {
        if (this.rows != other.getRows() || this.cols != other.getCols()) {
            throw new IllegalArgumentException(
                    "Error: Dimensions of the input matrix should be (rows, cols) = (" + rows + "," + cols + ")");
        }
        Matrix result = new Matrix(this.rows, this.cols);
        for (int i = 0; i < this.data.length; i++) {
            result.data[i] = other.data[i] + this.data[i];
        }
        return result;
    }

    public Matrix subtract(Matrix other) {
        if (this.rows != other.getRows() || this.cols != other.getCols()) {
            throw new IllegalArgumentException(
                    "Error: Dimensions of the input matrix should be (rows, cols) = (" + rows + "," + cols + ")");
        }
        Matrix result = new Matrix(this.rows, this.cols);
        for (int i = 0; i < this.data.length; i++) {
            result.data[i] = this.data[i] - other.data[i];
        }
        return result;
    }

    // -------------------------------------------------------------
    // Matrix Multiplication (A * B)
    // Task: Multiply this matrix (A) by another matrix (B).
    // Math Rule: A(m x n) * B(n x p) = C(m x p)
    public Matrix multiply(Matrix other) {

        // 1. Validation: The inner dimensions must match!
        // if this.cols is NOT EQUAL to other.getRows(), throw IllegalArgumentException
        // Your code here...
        if (this.cols != other.getRows()) {
            throw new IllegalArgumentException("Error:number of columns in A must match with numbers of rows in B");
        }

        // 2. Create the result matrix C
        // The dimensions of the result will be (this.rows, other.getCols())
        // Matrix result = new Matrix(...);
        Matrix result = new Matrix(this.rows, other.getCols());

        // 3. The Classic 3-Nested-Loops Algorithm (i, j, k)
        // for i from 0 to this.rows: // Iterate over rows of A
        // for j from 0 to other.getCols(): // Iterate over cols of B
        //
        // double dotProductSum = 0.0;
        //
        // for k from 0 to this.cols: // Iterate to compute the dot product
        // // Multiply element (i, k) from A with element (k, j) from B
        // // Add the result to dotProductSum
        //
        // // Set the dotProductSum in the result matrix at position (i, j)
        // // result.set(i, j, dotProductSum);
        for (int i = 0; i < this.rows; i++) {
            for (int j = 0; j < other.getCols(); j++) {
                double dotProductSum = 0.0;

                for (int k = 0; k < this.cols; k++) {
                    dotProductSum += this.data[i * this.cols + k] * other.data[k * other.getCols() + j];
                }
                result.data[i * result.getCols() + j] = dotProductSum; // or
                // result.set(i, j, dotProductSum);
            }
        }

        return result;
    }

    // -------------------------------------------------------------
    // PHASE 4: Transformations and Vector Integration

    // 1. Transpose Matrix
    public Matrix transpose() {
        // Your code here...
        Matrix result = new Matrix(this.cols, this.rows);
        for (int i = 0; i < this.rows; i++) {
            for (int j = 0; j < this.cols; j++) {
                result.data[j * this.rows + i] = this.data[i * this.cols + j];
            }
        }
        return result;
    }

    //// 2. Overloaded Multiply: Matrix * Vector (NOT OPTIMIZED)
    //// Tip: You will need to make sure your Matrix class can "see" your Vector class
    //// (they should be in the same folder/package).
    // public Vector multiply(Vector v) {
    // // Your code here...
    // if (this.cols != v.getDimension()) {
    // throw new IllegalArgumentException("Error:vector lenght is different than
    // columns in matrix");
    // }
    // Vector result = new Vector(this.rows);
    // Vector temp = new Vector(this.cols);
    //
    // for (int i = 0; i < this.rows; i++) {
    // temp = this.getRow(i);
    // result.set(i, temp.dotProduct(v));
    // }
    // return result;
    // }

    // 2. Overloaded Multiply: Matrix * Vector
    // Tip: You will need to make sure your Matrix class can "see" your Vector class
    // (they should be in the same folder/package).
    public Vector multiply(Vector v) {
        // Your code here...
        if (this.cols != v.getDimension()) {
            throw new IllegalArgumentException("Error:vector lenght is different than columns in matrix");
        }
        Vector result = new Vector(this.rows);
        for (int i = 0; i < this.rows; i++) {
            double dotProductSum = 0.0;
            for (int j = 0; j < this.cols; j++) {
                dotProductSum += this.data[i * this.cols + j] * v.get(j);
            }
            result.set(i, dotProductSum);
        }
        return result;
    }

    // 3. Element-wise multiplication (Hadamard Product)
    public Matrix hadamard(Matrix other) {
        // Your code here...
        if (this.rows != other.getRows() || this.cols != other.getCols()) {
            throw new IllegalArgumentException(
                    "Error: Dimensions of the input matrix should be (rows, cols) = (" + rows + "," + cols + ")");
        }
        Matrix result = new Matrix(this.rows, this.cols);
        for (int i = 0; i < this.data.length; i++) {
            result.data[i] = this.data[i] * other.data[i];
        }
        return result;
    }

    // -------------------------------------------------------------
    // PHASE 5: In-Place and High-Performance Operations
    // Rule: NO 'new' keyword allowed inside these methods!

    // 1. In-Place Scale
    // Task: Multiply every element in THIS matrix by the scalar.
    public void scaleInPlace(double scalar) {
        // Loop through this.data and multiply by scalar
        for (int i = 0; i < this.data.length; i++) {
            this.data[i] *= scalar;
        }
    }

    // 2. In-Place Add
    // Task: Add the 'other' matrix to THIS matrix. THIS matrix is modified.
    public void addInPlace(Matrix other) {
        if (this.rows != other.getRows() || this.cols != other.getCols()) {
            throw new IllegalArgumentException("Dimensions must match for addition.");
        }
        // Loop through the flat array and add 'other.data' to 'this.data'
        // Your code here...
        for (int i = 0; i < this.data.length; i++) {
            this.data[i] += other.data[i];
        }
    }

    // 3. In-Place Subtract
    // Task: Subtract the 'other' matrix from THIS matrix.
    public void subtractInPlace(Matrix other) {
        // Validate dimensions, then subtract element by element
        // Your code here...
        if (this.rows != other.getRows() || this.cols != other.getCols()) {
            throw new IllegalArgumentException("Dimensions must match for addition.");
        }
        for (int i = 0; i < this.data.length; i++) {
            this.data[i] -= other.data[i];
        }
    }

    // 4. Hadamard In-Place (Element-wise multiplication)
    public void hadamardInPlace(Matrix other) {
        // Validate dimensions, then multiply element by element
        // Your code here...
        if (this.rows != other.getRows() || this.cols != other.getCols()) {
            throw new IllegalArgumentException("Dimensions must match for addition.");
        }
        for (int i = 0; i < this.data.length; i++) {
            this.data[i] *= other.data[i];
        }
    }

    // -------------------------------------------------------------
    // 5. Explicit Destination Multiply: A * B = C
    // Task: Multiply this matrix (A) by 'other' (B), and store in 'result' (C).
    // The 'result' matrix is already instantiated before calling this method.
    public void multiplyInto(Matrix other, Matrix result) {

        // 1. Validate A and B inner dimensions
        if (this.cols != other.getRows()) {
            throw new IllegalArgumentException("Inner dimensions must match.");
        }

        // 2. Validate 'result' matrix dimensions
        // Result MUST be of size (this.rows, other.getCols())
        if (result.getRows() != this.rows || result.getCols() != other.getCols()) {
            throw new IllegalArgumentException("Result matrix has incorrect dimensions.");
        }

        // 3. Nested loops for multiplication
        // Tip: Since 'result' might have old data, you MUST reset the sum to 0.0
        // before computing the dot product.
        for (int i = 0; i < this.rows; i++) {
            for (int j = 0; j < other.getCols(); j++) {

                double dotProductSum = 0.0;

                for (int k = 0; k < this.cols; k++) {
                    dotProductSum += this.data[i * this.cols + k] * other.data[k * other.getCols() + j];
                }

                // Write the calculated sum directly into the result array
                // NOTE: result is a Matrix object, so we access its array directly!
                result.data[i * result.getCols() + j] = dotProductSum;
            }
        }
    }

    // -------------------------------------------------------------
    // 5. Native Integration (toString)
    // Task: Print the matrix beautifully in the console.
    // Tip: Add a newline '\n' at the end of every row.
    // @Override
    // public String toString() {
    // // Your code here...
    // String s = "[\n";
    // for (int i = 0; i < data.length; i++) {
    // s = s + " " + Double.toString(this.data[i]);
    // if ((i + 1) % this.cols == 0) {
    // s = s + "\n";
    // }
    // }
    // s = s + "]";
    // return s;
    // }

    // -------------------------------------------------------------
    // 5. Native Integration (toString) - OPTIMIZED VERSION
    // Task: Print the matrix beautifully and efficiently in the console.
    // Tip: String concatenation in loops is O(n^2) in Java.
    // Always use StringBuilder for heavy text processing.
    @Override
    public String toString() {
        // 1. Initialize StringBuilder (much faster than String concatenation)
        StringBuilder sb = new StringBuilder();
        sb.append("[\n");

        // 2. Loop through the flat array
        for (int i = 0; i < this.data.length; i++) {
            sb.append(" ").append(this.data[i]);

            // 3. Add newline at the end of each row
            if ((i + 1) % this.cols == 0) {
                sb.append("\n");
            }
        }
        sb.append("]");

        // 4. Convert to String only once at the very end
        return sb.toString();
    }

}