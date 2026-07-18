package org.cubemc.server.console

import net.minecrell.terminalconsole.SimpleTerminalConsole
import org.cubemc.api.server.Server
import org.jline.reader.*

class ConsoleTerminal(private val server: Server) : SimpleTerminalConsole() {
    override fun isRunning(): Boolean = server.isRunning

    override fun runCommand(command: String?) {
        if (command.isNullOrBlank()) return
        if (command.equals("stop", true)) {
            this.server.shutdown()
        } else {
            this.server.logger.info { "Command: $command" }
        }
    }

    override fun buildReader(builder: LineReaderBuilder): LineReader {
        builder.appName("KorvaMC")
        builder.completer(ConsoleCompleter(server))
        builder.option(LineReader.Option.HISTORY_BEEP, false)
        builder.option(LineReader.Option.HISTORY_IGNORE_DUPS, true)
        builder.option(LineReader.Option.HISTORY_IGNORE_SPACE, true)
        return super.buildReader(builder)
    }

    override fun shutdown() {
        this.server.shutdown()
    }
}