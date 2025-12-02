package org.docencia.hilos;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/*
    Ejercicio 2 – Calculadora de Daño Crítico
    ----------------------------------------

    Este ejercicio simula el cálculo de daño de varios personajes de una RAID.
    Cada personaje realiza un ataque, pero el daño depende de:

        - Daño base.
        - Probabilidad de crítico.
        - Multiplicador crítico si el golpe crítico se activa.

    Cada cálculo se hace en paralelo usando un pool de hilos.
    Para ello usamos:

        Callable<Integer> → tareas que devuelven un valor (el daño final).
        ExecutorService   → ejecuta las tareas en varios hilos.
        Future<Integer>   → recoge el valor devuelto cuando la tarea termine.

    El objetivo es ver cómo se pueden lanzar cálculos al mismo tiempo y luego
    obtener los resultados uno por uno.
*/

public class CalculadoraDanoCritico {

    /*
        Esta clase representa un ataque.

        Cada ataque contiene:
            - nombre del atacante
            - daño base del ataque
            - probabilidad de crítico (por ejemplo 0.25 = 25 %)
            - multiplicador del daño crítico (por ejemplo 2.5 = daño * 2.5)

        No tiene lógica, solo almacena datos.
     */
    static class Ataque {
        final String atacante;
        final int danoBase;
        final double probCritico;
        final double multiplicadorCritico;

        Ataque(String atacante, int danoBase, double probCritico, double multiplicadorCritico) {
            this.atacante = atacante;
            this.danoBase = danoBase;
            this.probCritico = probCritico;
            this.multiplicadorCritico = multiplicadorCritico;
        }
    }

    /*
        Esta clase es la tarea que calcula el daño final del ataque.

        Implementa Callable<Integer> para poder devolver un valor: el daño final.
        Esto la diferencia de Runnable, que no puede devolver ningún resultado.

        El método call() es el que ejecutará el pool de hilos.

        El proceso es:
            - Se anuncia qué hilo está calculando el ataque.
            - Se decide aleatoriamente si el golpe es crítico, según la probabilidad.
            - Se espera un tiempo para simular carga de trabajo del servidor.
            - Se calcula el daño final.
            - Se devuelve el daño.

        El valor devuelto será recogido en el Future correspondiente.
    */
    static class TareaCalcularDano implements Callable<Integer> {

        private final Ataque ataque;

        TareaCalcularDano(Ataque ataque) {
            this.ataque = ataque;
        }

        @Override
        public Integer call() throws Exception {
            String hilo = Thread.currentThread().getName();
            System.out.println("[" + hilo + "] Calculando daño para " + ataque.atacante);

            // Determinar si el ataque es crítico según la probabilidad indicada
            boolean esCritico = Math.random() < ataque.probCritico;
            double multiplicador = esCritico ? ataque.multiplicadorCritico : 1.0;

            // Simulación de tiempo de cálculo
            Thread.sleep(500 + (int)(Math.random() * 500));

            // Daño final según si fue crítico o no
            int danoFinal = (int) (ataque.danoBase * multiplicador);

            System.out.println("[" + hilo + "] " + ataque.atacante +
                    (esCritico ? " ¡CRÍTICO!" : " golpe normal") +
                    " -> daño: " + danoFinal);

            return danoFinal;
        }
    }

    /*
        Método principal del ejercicio.

        Pasos que se realizan:

        1. Se crea un pool fijo de 4 hilos. Eso significa que como máximo
           se ejecutarán 4 cálculos de daño en paralelo.

        2. Se crea una lista de Future<Integer> donde se guardarán las tareas
           enviadas al pool junto con su resultado.

        3. Se definen varios ataques, simulando los personajes de una RAID.

        4. Cada ataque se envía al pool mediante pool.submit(...).
           A diferencia de execute(), submit() devuelve un Future,
           y ese Future representa el resultado que devolverá la tarea.

        5. Una vez enviadas todas las tareas, se recorren los Future y se llama
           a future.get(). Ese get() bloquea hasta que el cálculo haya terminado.

        6. Se suman todos los daños para obtener el daño total de la raid.

        7. Finalmente, se apaga el pool.

    */
    public static void main(String[] args) {

        // Creamos un pool con 4 hilos como máximo
        ExecutorService pool = Executors.newFixedThreadPool(4);

        // Lista donde guardaremos los Future devueltos por submit()
        List<Future<Integer>> futuros = new ArrayList<>();

        // Datos de ataques simulados
        Ataque[] ataques = {
                new Ataque("Mago del Fuego", 120, 0.30, 2.5),
                new Ataque("Guerrero",      150, 0.15, 2.0),
                new Ataque("Pícaro",         90, 0.50, 3.0),
                new Ataque("Arquera Élfica",110, 0.35, 2.2),
                new Ataque("Invocador",      80, 0.40, 2.8),
                new Ataque("Paladín",       130, 0.10, 1.8),
                new Ataque("Bárbaro",       160, 0.20, 2.1),
                new Ataque("Nigromante",    100, 0.25, 2.3),
        };

        // Cada ataque se envía al pool. submit() devuelve un Future.
        for (Ataque ataque : ataques) {
            Future<Integer> futuro = pool.submit(new TareaCalcularDano(ataque));
            futuros.add(futuro);
        }

        // Recogemos todos los resultados de los Future
        int totalRaid = 0;
        for (Future<Integer> futuro : futuros) {
            try {
                int dano = futuro.get();   // Espera si es necesario
                totalRaid += dano;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("La lectura del resultado fue interrumpida.");
            } catch (ExecutionException e) {
                System.out.println("Error calculando daño: " + e.getCause());
            }
        }

        // Mostramos el resultado final de la raid
        System.out.println("\nDaño total de la raid: " + totalRaid + "\n");

        // Apagado del pool
        pool.shutdown();
    }
}
