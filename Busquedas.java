import java.util.Arrays;
import java.util.Locale;
import java.util.function.IntSupplier;

public class Busquedas {
    static long avanzar(long estado) {
        return (1664525L * estado + 1013904223L) & 0xffffffffL;
    }

    static double datos(double[] valores) {
        int n = valores.length;
        long estado = 20261013, clave = 0;
        for (int D = 0; D < n - 1; D++) {
            estado = avanzar(estado);
            clave += 1 + ((estado >> 16) % 3);
            valores[D] = clave * n;
        }
        valores[n - 1] = Math.scalb((double)n, 60);
        for (int D = n - 1; D > 0; D--) {
            estado = avanzar(estado);
            int DM = (int)((estado * (D + 1)) >>> 32);
            double temporal = valores[D];
            valores[D] = valores[DM];
            valores[DM] = temporal;
        }
        return (clave + 1) * n;
    }

    static int secuencial(double[] valores, double clave) {
        for (int D = 0; D < valores.length; D++) {
            if (valores[D] == clave) return D;
        }
        return -1;
    }

    static int binaria(double[] valores, double clave) {
        int izq = 0, der = valores.length - 1;
        while (izq <= der) {
            int medio = (izq + der) >>> 1;
            if (valores[medio] == clave) return medio;
            if (valores[medio] < clave) izq = medio + 1;
            else der = medio - 1;
        }
        return -1;
    }

    static int interpolacion(double[] valores, double clave) {
        int izq = 0, der = valores.length - 1;
        while (izq <= der && valores[izq] <= clave && clave <= valores[der]) {
            if (valores[izq] == valores[der]) return izq;
            double salto = (clave - valores[izq]) / (valores[der] - valores[izq]);
            int pos = izq + (int)(salto * (der - izq));
            if (valores[pos] == clave) return pos;
            if (valores[pos] < clave) izq = pos + 1;
            else der = pos - 1;
        }
        return -1;
    }

    static class TablaHash {
        final double[] valores;
        final int[] cabeza, siguiente;

        TablaHash(double[] valores) {
            this.valores = valores;
            cabeza = new int[valores.length];
            siguiente = new int[valores.length];
            Arrays.fill(cabeza, -1);
            for (int D = 0; D < valores.length; D++) {
                int cubeta = (int)(valores[D] % valores.length);
                siguiente[D] = cabeza[cubeta];
                cabeza[cubeta] = D;
            }
        }

        int buscar(double clave) {
            if (valores.length == 0) return -1;
            int pos = cabeza[(int)(clave % valores.length)];
            while (pos != -1) {
                if (valores[pos] == clave) return pos;
                pos = siguiente[pos];
            }
            return -1;
        }
    }

    static double medir(IntSupplier operacion, int esperado) {
        long[] tiempos = new long[5];
        for (int D = 0; D < tiempos.length; D++) {
            long inicio = System.nanoTime();
            int resultado = operacion.getAsInt();
            tiempos[D] = System.nanoTime() - inicio;
            if (resultado != esperado) throw new AssertionError(resultado);
        }
        Arrays.sort(tiempos);
        return tiempos[2] / 1000000.0;
    }

    static void ejecutar(int n) {
        double[] valores = new double[n];
        double clave = datos(valores);
        double[] ordenados = valores.clone();
        long inicio = System.nanoTime();
        Arrays.sort(ordenados);
        double ordenar = (System.nanoTime() - inicio) / 1000000.0;
        inicio = System.nanoTime();
        TablaHash tabla = new TablaHash(valores);
        double construir = (System.nanoTime() - inicio) / 1000000.0;
        double mayor = ordenados[n - 1];
        if (secuencial(valores, valores[0]) != 0 || tabla.buscar(valores[0]) != 0
                || ordenados[interpolacion(ordenados, valores[0])] != valores[0]
                || binaria(ordenados, clave) != -1) throw new AssertionError();
        System.out.printf(Locale.ROOT, "Java,%d,%.6f,%.6f,%.6f,%.6f,%.6f,%.6f%n",
                n, ordenar, construir, medir(() -> secuencial(valores, clave), -1),
                medir(() -> binaria(ordenados, mayor), n - 1),
                medir(() -> interpolacion(ordenados, clave), -1),
                medir(() -> tabla.buscar(clave), -1));
    }

    public static void main(String[] args) {
        System.out.println("lenguaje,n,ordenar_ms,construir_hash_ms,secuencial_ms,binaria_ms,interpolacion_ms,hash_ms");
        if (args.length == 0) {
            for (int D : new int[]{1000, 10000, 100000, 1000000, 10000000}) ejecutar(D);
        } else {
            for (String D : args) ejecutar(Integer.parseInt(D));
        }
    }
}
