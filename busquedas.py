from array import array
from statistics import median
from time import perf_counter_ns
import sys


def datos(n):
    estado = 20261013
    valores = []
    clave = 0
    for D in range(n - 1):
        estado = (1664525 * estado + 1013904223) & 0xffffffff
        clave += 1 + ((estado >> 16) % 3)
        valores.append(float(clave * n))
    ausente = float((clave + 1) * n)
    valores.append(float(n * 2**60))
    for D in range(n - 1, 0, -1):
        estado = (1664525 * estado + 1013904223) & 0xffffffff
        DM = estado * (D + 1) >> 32
        valores[D], valores[DM] = valores[DM], valores[D]
    return valores, ausente


def secuencial(valores, clave):
    for D in range(len(valores)):
        if valores[D] == clave:
            return D
    return -1


def binaria(valores, clave):
    izq, der = 0, len(valores) - 1
    while izq <= der:
        medio = (izq + der) // 2
        if valores[medio] == clave:
            return medio
        if valores[medio] < clave:
            izq = medio + 1
        else:
            der = medio - 1
    return -1


def interpolacion(valores, clave):
    izq, der = 0, len(valores) - 1
    while izq <= der and valores[izq] <= clave <= valores[der]:
        if valores[izq] == valores[der]:
            return izq
        salto = (clave - valores[izq]) / (valores[der] - valores[izq])
        pos = izq + int(salto * (der - izq))
        if valores[pos] == clave:
            return pos
        if valores[pos] < clave:
            izq = pos + 1
        else:
            der = pos - 1
    return -1


class TablaHash:
    def __init__(self, valores):
        self.valores = valores
        self.cabeza = array("i", [-1]) * len(valores)
        self.siguiente = array("i", [-1]) * len(valores)
        for D in range(len(valores)):
            cubeta = int(valores[D] % len(valores))
            self.siguiente[D] = self.cabeza[cubeta]
            self.cabeza[cubeta] = D

    def buscar(self, clave):
        if not self.valores:
            return -1
        pos = self.cabeza[int(clave % len(self.valores))]
        while pos != -1:
            if self.valores[pos] == clave:
                return pos
            pos = self.siguiente[pos]
        return -1


def medir(operacion, esperado):
    tiempos = []
    for D in range(5):
        inicio = perf_counter_ns()
        resultado = operacion()
        tiempos.append((perf_counter_ns() - inicio) / 1000000)
        if resultado != esperado:
            raise ValueError((resultado, esperado))
    return median(tiempos)


def ejecutar(n):
    valores, clave = datos(n)
    ordenados = valores.copy()
    inicio = perf_counter_ns()
    ordenados.sort()
    ordenar = (perf_counter_ns() - inicio) / 1000000
    inicio = perf_counter_ns()
    tabla = TablaHash(valores)
    construir = (perf_counter_ns() - inicio) / 1000000
    mayor = ordenados[-1]
    encontrado = valores[0]
    assert secuencial(valores, encontrado) == tabla.buscar(encontrado) == 0
    assert ordenados[interpolacion(ordenados, encontrado)] == encontrado
    assert binaria(ordenados, clave) == -1
    return [ordenar, construir, medir(lambda: secuencial(valores, clave), -1),
            medir(lambda: binaria(ordenados, mayor), n - 1),
            medir(lambda: interpolacion(ordenados, clave), -1),
            medir(lambda: tabla.buscar(clave), -1)]


if __name__ == "__main__":
    print("lenguaje,n,ordenar_ms,construir_hash_ms,secuencial_ms,binaria_ms,interpolacion_ms,hash_ms", flush=True)
    for D in map(int, sys.argv[1:] or (1000, 10000, 100000, 1000000, 10000000)):
        print("Python", D, *(f"{DM:.6f}" for DM in ejecutar(D)), sep=",", flush=True)
