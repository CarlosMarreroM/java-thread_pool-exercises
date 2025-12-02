package org.docencia.hilos;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/*
    Ejercicio 1 – Servidor de Mazmorras Online
    -----------------------------------------

    Este ejercicio simula cómo un servidor atiende peticiones de jugadores
    que quieren entrar a distintas mazmorras.

    Cada jugador que intenta entrar a una mazmorra genera una tarea.
    Esa tarea es un Runnable, porque no hay que obtener un valor como resultado.
    Solo se ejecuta un flujo de trabajo:

        - Preparar la mazmorra.
        - Simular carga (sleep).
        - Confirmar que está lista.

    Para gestionar esas peticiones se usa un ExecutorService con
    newFixedThreadPool(3). Esto representa un pool de 3 "GM bots".

    El punto más importante del ejercicio es entender:

        - No se crea un hilo por jugador.
        - El pool crea solo 3 hilos.
        - Todas las tareas se someten al pool.
        - Si los hilos están ocupados, las tareas esperan en una cola.
        - Cada hilo procesa varias tareas consecutivas (reutilización de hilos).

    Este patrón evita crear miles de hilos y mejora el rendimiento del servidor.
*/

public class ServidorMazmorras {

    /*
        Esta clase representa una petición de entrada a mazmorra.
        Implementa Runnable, porque no tiene que devolver ningún valor.

        El método run() simula el trabajo de preparar la mazmorra:

            - Muestra qué hilo del pool está atendiendo la petición.
            - Espera un tiempo aleatorio para simular carga.
            - Muestra un mensaje indicando que la mazmorra ya está lista.

        Es importante notar que Thread.currentThread().getName()
        nos permite identificar qué hilo del pool lleva la tarea.
    */
    static class PeticionMazmorra implements Runnable {

        private final String nombreJugador;
        private final String mazmorra;

        public PeticionMazmorra(String nombreJugador, String mazmorra) {
            this.nombreJugador = nombreJugador;
            this.mazmorra = mazmorra;
        }

        @Override
        public void run() {
            String hilo = Thread.currentThread().getName();
            System.out.println("[" + hilo + "] Preparando mazmorra '" + mazmorra +
                    "' para el jugador " + nombreJugador);

            try {
                // Simula tiempo de procesamiento del servidor
                Thread.sleep(1000 + (int)(Math.random() * 1000));
            } catch (InterruptedException e) {
                System.out.println("[" + hilo + "] Petición de " + nombreJugador + " interrumpida");
                Thread.currentThread().interrupt();
                return;
            }

            System.out.println("[" + hilo + "] Mazmorra '" + mazmorra +
                    "' lista para " + nombreJugador + " 🎮");
        }
    }

    /*
        Método principal del ejercicio.

        Pasos importantes:

        1. Crear un pool de hilos con 3 hilos fijos.
           newFixedThreadPool(3) garantiza que SOLO habrá 3 hilos activos.

        2. Crear arrays de jugadores y mazmorras para simular peticiones.

        3. En un bucle, enviar cada petición al pool con execute().
           A diferencia del ejercicio 2, aquí NO necesitamos submit(),
           porque Runnable no devuelve resultado.

        4. Llamar a shutdown() cuando no queramos enviar más tareas.
           shutdown() no detiene los hilos inmediatamente,
           solo indica que no se aceptarán nuevas tareas.

        5. (Opcional pero recomendado) Esperar a que el pool termine
           todas las tareas antes de finalizar el programa.
    */
    public static void main(String[] args) {

        // Creamos un pool de 3 hilos (tres GM bots)
        ExecutorService gmBots = Executors.newFixedThreadPool(3);

        // Algunos jugadores de ejemplo
        String[] jugadores = {
                "Link", "Zelda", "Geralt", "Yennefer", "Gandalf",
                "Frodo", "Aragorn", "Leia", "Luke", "DarthVader"
        };

        // Mazmorras disponibles
        String[] mazmorras = {
                "Catacumbas de Hyrule",
                "Torre Oscura",
                "Moria",
                "Estrella de la Muerte",
                "Nido de Dragón"
        };

        /*
            Enviamos 10 peticiones al pool.

            Como el pool solo tiene 3 hilos:

             - 3 peticiones serán atendidas inmediatamente.
             - Las otras 7 se quedarán en espera (cola interna del pool).
             - A medida que un hilo termina, recoge la siguiente tarea de la cola.

            Esto demuestra la reutilización de hilos:
            los mismos 3 hilos procesarán todas las peticiones, una tras otra.
        */
        for (int i = 0; i < jugadores.length; i++) {
            String jugador = jugadores[i];
            String dungeon = mazmorras[i % mazmorras.length];
            gmBots.execute(new PeticionMazmorra(jugador, dungeon));
        }

        /*
            shutdown() indica que no habrá más tareas.
            Las tareas pendientes aún se ejecutarán.
        */
        gmBots.shutdown();
        System.out.println("Servidor: todas las peticiones han sido enviadas a los GM bots.");

        /*
            Esperamos a que el pool termine para un cierre ordenado.
            Esto es útil en servidores reales para evitar cortar tareas a la mitad.
        */
        try {
            if (!gmBots.awaitTermination(30, TimeUnit.SECONDS)) {
                System.out.println("Las tareas tardan demasiado. Apagado forzado.");
                gmBots.shutdownNow();
            }
        } catch (InterruptedException e) {
            gmBots.shutdownNow();
            Thread.currentThread().interrupt();
        }

        System.out.println("Servidor: apagado completo.");
    }
}
