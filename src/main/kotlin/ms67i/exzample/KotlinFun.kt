package ms67i

import java.io.BufferedReader
import java.io.InputStreamReader

fun prn(){
    println("+++KotlinFun fun prn")
}

fun runtimeTest(){
    val home = System.getProperty("user.home")
    val runtime = Runtime.getRuntime()
    val result = runtime.exec("ls -1 $home")
    val r = String(result.inputStream.readAllBytes(), Charsets.UTF_8).split("\n")
    println("+++++ Execution result: $r")
}

fun executeCommand(command: String): String {
    val processBuilder = ProcessBuilder(*command.split(" ").toTypedArray())
    processBuilder.redirectErrorStream(true) // Объединяет потоки вывода и ошибок
    val process = processBuilder.start()

    // Читаем вывод процесса
    val reader = BufferedReader(InputStreamReader(process.inputStream))
    return reader.useLines { lines ->
        lines.forEach { println("!\t"+it) }.toString()
    }

    // Ждем завершения процесса и получаем код выхода
    return process.waitFor().toString()
}

fun callExecute(){
    val output = executeCommand("ls -l")
    println(">> "+output)
}