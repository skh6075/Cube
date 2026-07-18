package org.cubemc.server

object Bootstrap {
    @JvmStatic
    fun main(args: Array<String>) {
        val server = CubeServer()
        server.start(System.currentTimeMillis())

        Runtime.getRuntime().addShutdownHook(Thread(server::shutdown))
    }
}