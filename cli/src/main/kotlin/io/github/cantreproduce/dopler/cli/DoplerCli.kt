package io.github.cantreproduce.dopler.cli

import picocli.CommandLine.Command
import picocli.CommandLine.Model.CommandSpec
import picocli.CommandLine.Spec
import java.io.PrintStream
import java.util.concurrent.Callable

@Command(
    name = "dopler-generator",
    mixinStandardHelpOptions = true,
    version = ["1.0"],
    description = ["Generates random DOPLER models."],
    subcommands = [GenerateCommand::class],
)
class DoplerCli : Callable<Int> {
    @Spec
    lateinit var spec: CommandSpec

    override fun call(): Int {
        printUsage(System.out)
        return 2
    }

    private fun printUsage(out: PrintStream) {
        spec.commandLine().usage(out)
    }
}
