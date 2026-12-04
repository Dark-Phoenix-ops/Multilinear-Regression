
public class Vector {
    private double[] v;

    // 1. Constructor vacío
    // Decidimos que por defecto cree un vector 3D de ceros.
    public Vector() {
        this.v = new double[3]; // Los elementos se llenan con 0.0 automáticamente
    }

    // 2a. Constructor parametrizado (por dimensión)
    // Crea un vector de 'n' dimensiones lleno de ceros
    public Vector(int dimension) {
        this.v = new double[dimension];
    }

    // 2b. Constructor parametrizado (por dimensión y valor constante)
    public Vector(int dimension, double value) {
        this.v = new double[dimension];
        for (int i = 0; i < dimension; i++) {
            this.v[i] = value;
        }
    }

    // 2c. Constructor parametrizado (por arreglo de valores)
    public Vector(double... values) {
        // Inicializamos nuestro arreglo interno con el mismo tamaño
        this.v = new double[values.length];

        // Copiamos los elementos uno por uno para proteger nuestra clase
        for (int i = 0; i < values.length; i++) {
            this.v[i] = values[i];
        }

        // Tip Pro: En Java también puedes usar this.v = values.clone();
        // para hacer esto mismo en una sola línea.
    }

    // 3. Constructor de copia
    // Recibe otro Vector y clona su estado
    public Vector(Vector otherVector) {
        // Como 'otherVector' es de la misma clase, podemos acceder a su atributo
        // privado
        // 'v'
        this.v = otherVector.v.clone();
    }

    // 2d. Constructor parametrizado (Vector aleatorio en un rango específico)
    // Ejemplo: new Vector(5, -1.0, 1.0) crea un vector 5D con valores entre -1 y 1
    public Vector(int dimension, double min, double max) {
        this.v = new double[dimension];
        for (int i = 0; i < dimension; i++) {
            this.v[i] = min + (max - min) * Math.random();
        }
    }

    // Patrón de diseño: Método de Fábrica Estático (Static Factory Method)
    // Genera un vector con valores aleatorios estándar entre 0.0 y 0.999...
    public static Vector createRandom(int dimension) {
        Vector randomVec = new Vector(dimension); // Llama al constructor de ceros
        for (int i = 0; i < dimension; i++) {
            randomVec.set(i, Math.random());
        }
        return randomVec;
    }

    // ----------------------------------------------------------------
    // Methods for operations with vectors...

    // Returns the value this.v[index]
    public double get(int index) {
        if (index < 0 || index >= this.v.length) {
            throw new IndexOutOfBoundsException("Error: index out of range. Current dimension: " + this.v.length);
        }
        return this.v[index];
    }

    // Set the value this.v[index] = value
    public void set(int index, double value) {
        if (index < 0 || index >= this.v.length) {
            throw new IndexOutOfBoundsException("Error: index out of range. Current dimension: " + this.v.length);
        }
        this.v[index] = value;
    }

    // Makes a copy u=v and returns it, without modifying the original
    public double[] getArrayCopy() {
        return this.v.clone();
    }

    // Makes a copy of the Vector using our own copy constructor
    public Vector copy() {
        return new Vector(this); // Usa tu propio constructor de copia
    }

    // Return the dimension or length of the vector
    public int getDimension() {
        return this.v.length;
    }

    // Return the sum of all elements of the vector.
    public double sum() {
        double total = 0.0;
        for (double d : this.v) {
            total += d;
        }
        return total;
    }

    // Return the average computed with the elements of the vector.
    public double average() {
        if (this.v.length == 0) {
            return 0.0;
        }
        double total = this.sum();
        return total / this.v.length;
    }

    // Return the standard deviation
    public double standardDeviation() {
        if (this.v.length == 0) {
            return 0.0;
        }
        double mean = this.average();
        double sumOfSquares = 0.0;
        for (int i = 0; i < v.length; i++) {
            sumOfSquares += (this.v[i] - mean) * (this.v[i] - mean);
        }
        sumOfSquares = sumOfSquares / this.v.length;
        return Math.sqrt(sumOfSquares);
    }

    // Return Z-score (x_i' = (x_i - mu)/sig )
    // mu : average
    // sig : standard deviation
    public Vector zScore() {
        Vector result = new Vector(this.v.length);
        double mu = this.average();
        double st = this.standardDeviation();
        for (int i = 0; i < v.length; i++) {
            double temp = (this.v[i] - mu) / st;
            result.set(i, temp);
        }
        return result;
    }

    //
    public Vector scale(double scalar) {
        double[] result = new double[this.v.length];
        for (int i = 0; i < this.v.length; i++) {
            result[i] = this.v[i] * scalar;
        }
        return new Vector(result);
    }

    // add an scalar to a vector
    public Vector add(double value) {
        double[] result = new double[this.v.length];
        for (int i = 0; i < v.length; i++) {
            result[i] = this.v[i] + value;
        }
        return new Vector(result);
    }

    // addition of vectors
    public Vector add(Vector otherVector) {
        if (this.v.length != otherVector.v.length) {
            throw new IllegalArgumentException("Error: Vectors should have the same dimension");
        }

        double[] sum = new double[this.v.length];

        for (int i = 0; i < sum.length; i++) {
            sum[i] = this.v[i] + otherVector.v[i];
        }
        return new Vector(sum);
    }

    // substraction of vectors
    public Vector subtract(Vector other) {
        if (this.v.length != other.v.length) {
            throw new IllegalArgumentException("Error: Vectors should have the same dimension");
        }

        double[] diff = new double[this.v.length];

        for (int i = 0; i < diff.length; i++) {
            diff[i] = this.v[i] - other.v[i];
        }
        return new Vector(diff);
    }

    //
    public double dotProduct(Vector other) {
        if (this.v.length != other.v.length) {
            throw new IllegalArgumentException("Error: vectors should have the same dimension");
        }

        double result = 0;
        for (int i = 0; i < v.length; i++) {
            result += this.v[i] * other.v[i];
        }
        return result;
    }

    // Compute the cos(theta) where theta is the angle between vectors A and B
    // cos(theta) = A.B / ||A||*||B||
    public double cosineSimilarity(Vector other) {
        double magnitudeA = this.norm2();
        double magnitudeB = other.norm2();

        if (magnitudeA == 0.0 || magnitudeB == 0) {
            throw new IllegalArgumentException("Error: vectors have zero magnitude");
        }

        return this.dotProduct(other) / (magnitudeA * magnitudeB);
    }

    // Compute the angle betweem vectors A and B
    // theta = acos( (A.B) / (||A||*||B||) )
    public double angle(Vector other) {
        double cosTheta = this.cosineSimilarity(other);
        return Math.acos(cosTheta);
    }

    //
    //
    public double norm2() {
        double result;
        result = this.dotProduct(this);
        return Math.sqrt(result);
    }

    public Vector normalize() {
        double magnitude = this.norm2();
        if (magnitude == 0) {
            throw new IllegalArgumentException("Error: null vector (zero magnitude) cannot be normalized");
        }
        return this.scale(1.0 / magnitude);
    }

    // Distance between Vectors...
    // NOTE: Not optimyzed version!!!
    public double distanceNotOpt(Vector otherVector) {
        Vector newVector = this.add(otherVector.scale(-1.0));
        return newVector.norm2();
    }

    public double distance(Vector otherVector) {
        if (this.v.length != otherVector.v.length) {
            throw new IllegalArgumentException("Error: Vectors should have the same dimensions");
        }

        double sumOfSquares = 0.0;
        double diff = 0.0;
        for (int i = 0; i < v.length; i++) {
            diff = otherVector.v[i] - this.v[i];
            sumOfSquares += diff * diff;
        }
        return Math.sqrt(sumOfSquares);
    }

    @Override
    public boolean equals(Object obj) {
        // 1. Si son exactamente el mismo objeto en memoria, obvio son iguales
        if (this == obj) {
            return true;
        }

        // 2. Si el otro objeto es nulo, o si ni siquiera es de la clase Vector, no son
        // iguales
        if (obj == null || this.getClass() != obj.getClass()) {
            return false;
        }

        // 3. Hacemos Casting (¿Recuerdas el concepto 2.1 de tu temario?)
        // Convertimos el 'Object' genérico a nuestro tipo 'Vector'
        Vector other = (Vector) obj;

        // 4. Si tienen dimensiones distintas, no son iguales
        if (this.v.length != other.v.length) {
            return false;
        }

        // 5. Comparamos los valores elemento a elemento
        // for (int i = 0; i < this.v.length; i++) {
        // if (this.v[i] != other.v[i]) {
        // return false; // Al primer número distinto, rompemos y devolvemos falso
        // }
        // }
        // 5. Comparamos con un margen de tolerancia pequeñísimo (Epsilon)
        double epsilon = 1e-10; // 0.0000000001
        for (int i = 0; i < this.v.length; i++) {
            if (Math.abs(this.v[i] - other.v[i]) > epsilon) {
                return false;
            }
        }

        // Si sobrevivió a todas las pruebas, ¡los vectores son matemáticamente
        // idénticos!
        return true;
    }

    // -------------------------------------------------------------
    // Sort Methods...

    // Swap v[i] <--> v[j]
    public void swap(int i, int j) {
        double temp;
        temp = this.get(i);
        this.set(i, v[j]);
        this.set(j, temp);
    }

    // Bubble Sort Algorithm...
    public void bubbleSort() {
        int n = this.v.length;
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (v[j] > v[j + 1]) {
                    this.swap(j, j + 1);
                }
            }

        }
    }

    // Selection Sort Algorithm
    public void selectionSort() {
        int maxIndex = this.v.length;
        for (int i = 0; i < maxIndex; i++) {
            int minIndex = i;
            for (int j = i + 1; j < maxIndex; j++) {
                if (v[j] < v[minIndex]) {
                    minIndex = j;
                }
            }
            if (minIndex != i) {
                this.swap(i, minIndex);
            }
        }
    }

    // -------------------------------------------------------------
    // Método auxiliar rápido para ver qué hay dentro del vector
    // NOTE: The value of a String variable cannot be changed!!!
    // Analyze in class what is happening with the variable "s"
    @Override
    // public String toString() {
    // String s;
    // s = "[";
    // for (double val : v) {
    // s = s + " " + Double.toString(val);
    // }
    // s = s + " ]";
    // return s;
    // }
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (double val : v) {
            sb.append(" ").append(val);
        }
        sb.append(" ]");
        return sb.toString();
    }
}