# Práctica 1. Búsqueda

Análisis y Diseño de Algoritmos · Java y Python

Se ejecutaron cuatro búsquedas sobre cinco tamaños. Para 10 millones de elementos, la binaria necesitó 24 sondeos y la consulta tardó 0.0007 ms en Java y 0.0041 ms en Python. Antes de consultar se invirtieron 818.312 ms y 4073.334 ms, respectivamente, en ordenar. Esta diferencia importa cuando se decide si conviene ordenar para una sola consulta o para muchas.

## Datos y elección del peor caso

Cada programa genera los cinco datasets en memoria. Se usa la misma semilla (20261013), el mismo generador congruencial de 32 bits y la misma mezcla Fisher–Yates. Para cada tamaño n se generan n−1 claves distintas acumulando incrementos pseudoaleatorios de 1 a 3 y multiplicando por n. Se agrega un valor extremo M = n·2⁶⁰ y se mezcla el arreglo. Las claves se representan exactamente con doble precisión en ambos lenguajes para los tamaños probados. Es una distribución elegida para provocar el peor caso, con orden y separaciones aleatorios.

Sea u la última clave generada antes de agregar M, y sea q = u+n. La clave q está ausente y es menor que M. Todos los métodos usan el mismo dataset para cada n.

| Algoritmo | Consulta y razón | Peor caso |
|---|---|---|
| Secuencial | Busca q en el arreglo mezclado. Al estar ausente, examina las n posiciones. | Θ(n) |
| Binaria | Busca M en el arreglo ordenado. Con el punto medio redondeado hacia abajo, el extremo derecho está en un nivel de máxima profundidad: ⌊log₂ n⌋+1 sondeos. | Θ(log n) |
| Interpolación | Busca q dentro del rango ordenado. M estira la escala hasta que la posición estimada coincide con el extremo izquierdo en cada paso. Revisa n−1 candidatos antes de salir por la condición de rango. | Θ(n) |
| Tabla hash | Usa n cubetas, función clave módulo n y encadenamiento. Todas las claves, incluso q, son múltiplos de n. La consulta fallida recorre la cadena completa. | Θ(n) |

Para verificar el caso de interpolación, se puede acotar el salto antes de truncarlo. El menor dato es positivo, q ≤ 3n², y el mayor dato ordinario es menor que 3n². Por tanto, el salto es menor que 3n³/(M−3n²) = 3n²/(2⁶⁰−3n). Incluso para n = 10 millones la cota es menor que 0.001. Al convertir el salto a entero se obtiene cero. El diseño también permite comprobar las colisiones de hash sin incluir contadores dentro de los intervalos medidos.

## Tabla de resultados

Tiempos en **milisegundos**. Cada búsqueda muestra la mediana de cinco consultas sobre la misma estructura. Ordenar y construir la tabla se midieron una vez por tamaño y lenguaje. Binaria e interpolación comparten la misma copia ordenada y el costo de ordenarla aplica a cualquiera de ellas.

| Lenguaje | Elementos | Ordenar | Construir hash | Secuencial | Binaria | Interpolación | Hash |
|---|---:|---:|---:|---:|---:|---:|---:|
| Java | 1,000 | 8.6791 | 10.3763 | 0.0134 | 0.0005 | 0.0751 | 0.0184 |
| Java | 10,000 | 3.6623 | 0.4899 | 0.1792 | 0.0005 | 0.8495 | 0.1763 |
| Java | 100,000 | 11.9842 | 3.0956 | 0.1625 | 0.0007 | 1.1947 | 0.3839 |
| Java | 1,000,000 | 101.2423 | 7.8177 | 0.4271 | 0.0007 | 8.4460 | 1.2330 |
| Java | 10,000,000 | 818.3120 | 54.4025 | 4.1728 | 0.0007 | 87.7149 | 13.0780 |
| Python | 1,000 | 0.0843 | 0.3145 | 0.0334 | 0.0014 | 0.2921 | 0.0709 |
| Python | 10,000 | 0.8265 | 2.1593 | 0.2687 | 0.0015 | 2.4771 | 0.5904 |
| Python | 100,000 | 16.9160 | 31.2294 | 7.3558 | 0.0017 | 26.4511 | 14.0143 |
| Python | 1,000,000 | 283.1777 | 316.2788 | 123.4341 | 0.0019 | 245.3524 | 158.1388 |
| Python | 10,000,000 | 4073.3340 | 3970.1715 | 1460.2851 | 0.0041 | 2530.9466 | 1822.8625 |

Windows, Python 3.12.14 y JDK 25.0.4.1. Se ejecutó primero Java y después Python. Se usaron `System.nanoTime()` y `perf_counter_ns()`. La generación, la copia inicial, las comprobaciones y la impresión quedan fuera de los intervalos. La construcción hash incluye la reserva de cubetas y enlaces. Las consultas se hicieron sobre estructuras reutilizadas. Los tiempos cortos incluyen la llamada y el costo del reloj. La primera fila de Java puede reflejar inicialización de la JVM y compilación en caliente. Los valores son mediciones de esta corrida.

## Gráficas comparativas

Los ejes usan escalas logarítmicas. Entre marcas consecutivas de tiempo hay un factor de diez. Las dos gráficas de búsqueda comparten los mismos límites verticales.

![Tiempos de búsqueda en Java](Java.svg)

![Tiempos de búsqueda en Python](Python.svg)

![Comparación del ordenamiento y la construcción hash](preparacion.svg)

## Interpretación

Con 10 millones de elementos, la búsqueda secuencial en Java tomó 4.17 ms y la búsqueda hash 13.08 ms. Ambas examinaron la misma cantidad de claves, pero la tabla también siguió los enlaces entre entradas. Al concentrar las claves en una sola cubeta se pierde la ventaja que suele dar una distribución uniforme.

En Python, la interpolación tardó 2530.95 ms en ese dataset. Aunque parte de un arreglo ordenado, el valor extremo hizo que avanzara un candidato por iteración. La binaria conservó su profundidad logarítmica porque elige la posición central mediante índices. Si las consultas se repiten, el costo inicial de ordenar se reparte entre todas ellas.

## Reproducir la práctica

Desde la carpeta del repositorio, con Python 3 y un JDK instalado:

```bash
python busquedas.py
javac Busquedas.java
java -Xmx1g Busquedas
```

Ambos programas imprimen CSV y comprueban los índices obtenidos. Para ejecutar solo algunos tamaños, por ejemplo, usa `python busquedas.py 1000 10000` o `java Busquedas 1000 10000`. Los datasets completos se regeneran en cada ejecución a partir de la semilla. Las mediciones originales se incluyen en [resultados.csv](resultados.csv).
