package io.github.cantreproduce.dopler.cli

import picocli.CommandLine
import kotlin.system.exitProcess

@Suppress("SpreadOperator")
fun main(args: Array<String>) {
    exitProcess(CommandLine(DoplerCli()).execute(*args))
}
