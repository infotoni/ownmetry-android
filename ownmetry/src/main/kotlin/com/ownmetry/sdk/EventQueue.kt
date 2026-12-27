package com.ownmetry.sdk

import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Cola acotada en memoria (20 eventos). Un solo hilo drena y envia sin bloquear
 * la app. Si la cola esta llena, se descarta el evento mas antiguo o el nuevo.
 */
internal class EventQueue(
    private val transport: Transport,
    maxSize: Int = 20,
) {
    private val queue = ArrayBlockingQueue<String>(maxSize)
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()

    fun enqueue(payload: String) {
        queue.offer(payload)
        drain()
    }

    fun clear() {
        queue.clear()
    }

    private fun drain() {
        executor.execute {
            while (true) {
                val payload = queue.poll() ?: return@execute
                transport.send(payload)
                // Si falla (false), el evento se descarta: la cola no debe
                // crecer indefinidamente ni bloquear la app.
            }
        }
    }
}
