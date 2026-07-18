package org.cubemc.server.console

import org.cubemc.api.server.Server
import org.jline.reader.*

class ConsoleCompleter(private val server: Server) : Completer {
    override fun complete(reader: LineReader, line: ParsedLine, candidates: List<Candidate>) {
        TODO("Not yet implemented")
    }
}