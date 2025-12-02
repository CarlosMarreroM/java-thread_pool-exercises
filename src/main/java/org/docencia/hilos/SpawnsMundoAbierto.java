package org.docencia.hilos;

import java.time.LocalTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/*
    Ejercicio 3 – Spawns de Enemigos en un Mundo Abierto
    ---------------------------------------------------

    En este ejercicio se simula un motor de juego que crea spawns de enemigos
    cada cierto tiempo. En lugar de lanzar hilos "manualmente", utilizamos un
    ScheduledExecutorService, que permite programar tareas de manera periódica
    o con retrasos específicos.

    Este patrón es extremadamente común en videojuegos y servidores:

        - Eventos que se repiten cada X segundos.
        - Spawns de enemigos.
        - Limpieza de recursos.
        - Actualización del mundo del juego (ticks).

    Los métodos clave del ScheduledExecutorService son:

        schedule(...)                → Ejecuta una vez en el futuro.
        scheduleAtFixedRate(...)    → Ejecuta repetidamente cada período fijo.
        scheduleWithFixedDelay(...) → Como el anterior, pero espera a que
                                      termine la tarea antes de contar el retraso.

    En este ejercicio usamos scheduleAtFixedRate, que ejecuta la tarea
    cada "periodo" exacto, sin importar lo que tarde en ejecutarse.
*/

public class SpawnsMundoAbierto {

    /*
        Esta clase representa la tarea que crea un spawn.

        Cada vez que se ejecuta run():

            - Selecciona una zona del mundo al azar.
            - Selecciona un enemigo al azar.
            - Muestra un mensaje con la hora actual y el hilo que ejecutó el spawn.

        La selección es aleatoria para simular variedad en el mundo del juego.
    */
    static class SpawnTarea implements Runnable {

        private final String[] zonas = {
                "Bosque Maldito",
                "Ruinas Antiguas",
                "Pantano Radiactivo",
                "Ciudad Cibernética",
                "Templo Prohibido"
        };

        private final String[] enemigos = {
                "Slime Mutante",
                "Esqueleto Guerrero",
                "Mecha-Dragón",
                "Bandido del Desierto",
                "Lich Supremo"
        };

        @Override
        public void run() {
            String hilo = Thread.currentThread().getName();

            String zona = zonas[(int)(Math.random() * zonas.length)];
            String enemigo = enemigos[(int)(Math.random() * enemigos.length)];

            System.out.println("[" + LocalTime.now() + "][" + hilo + "] Spawn de " +
                    enemigo + " en " + zona);
        }
    }

    /*
        Método principal del ejercicio.

        Pasos importantes:

        1. Crear un ScheduledExecutorService con 2 hilos.
           Esto permite que, si una tarea tarda demasiado, otra pueda ejecutarse en paralelo.

        2. Programar la tarea SpawnTarea para que se ejecute cada 2 segundos,
           empezando inmediatamente (retraso inicial = 0).

           scheduleAtFixedRate(tarea, inicio, periodo, unidad)

           Esto significa:
                - Se lanza la tarea ahora mismo.
                - 2 segundos después vuelve a ejecutarse.
                - No espera a que la anterior haya terminado para volver a lanzar otra.
                - Si la tarea tarda más que el período, puede solaparse.

        3. Dejar que el mundo "viva" durante 12 segundos usando Thread.sleep.

        4. Detener el scheduler de forma ordenada:
                - shutdown()
                - awaitTermination()
                - shutdownNow() si no responde.

        Esto imita cómo un servidor de videojuegos cerraría un sistema de spawns.
    */
    public static void main(String[] args) throws InterruptedException {

        // Creamos un scheduler con 2 hilos de trabajo
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

        // Ejecutar un spawn cada 2 segundos, sin retraso inicial
        scheduler.scheduleAtFixedRate(
                new SpawnTarea(),  // tarea
                0,                 // inicio inmediato
                2,                 // cada 2 segundos
                TimeUnit.SECONDS
        );

        // Dejamos que el mundo abierto funcione 12 segundos
        Thread.sleep(12000);

        // Apagado ordenado del scheduler
        System.out.println("Deteniendo spawns...");
        scheduler.shutdown();

        // Esperamos hasta 5 segundos para que todas las tareas finalicen
        if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
            System.out.println("Forzando parada de spawns.");
            scheduler.shutdownNow();
        }

        System.out.println("Servidor de mundo abierto detenido.");
    }
}
