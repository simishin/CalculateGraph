package ms67i.utilits

import java.io.File
import java.io.FileWriter
import java.io.IOException
import java.nio.charset.Charset
import kotlin.random.Random
/**
 * Функционал для работы с файловой системой.
 * create 24-06-2026 from OperationsFile file project xlsxToJson
 * full local
 */

object OperationsFile {//class OperationsFile

    /**
     * Возвращает ИСТИНА, если это файл существует
     */
    @JvmStatic
    fun testFile(string: String): Boolean {
        if(string.isEmpty()) return false
//            val item: File = File(string) //существует внутри цикла
        return File(string).isFile()
    }
    /**
     * Проверка размера файла и его существования
     * Возвращает "ИСТИНА", если это файл существует
     */
    @JvmStatic
    fun testVolFile(str: String, length: Int=5000): Boolean {
        if (str.length < 6) return false
        val itm: File = File(str)
        if (! itm.isFile) return false
        val l = itm.length().toInt()
        println("длинна файла $l")
        return l > length
    }

    /**
     * Проверка имени файла на длину (если меньше 6 то -2),
     * на существования файла (если не существует то -1)
     * и на его длину - возвращает длину файла
     */
    @JvmStatic
    fun volumeFile(str: String): Int {
        if (str.length < 6) return -2
        val itm: File = File(str)
        if (! itm.isFile) return -1
        return itm.length().toInt()
    }//volumeFile
    /**
     * Создание резервной копии при существовании такого файла
     */
    @JvmStatic
    fun renameToBackUp(str: String, ext: String="b"): Boolean{
        val s = str.trim()//удаление пробелов
        if (s.length < 6) return false
        val itm: File = File(s)
        if (! itm.isFile) return true
        val itmn: File = File(s+ext)
        itmn.delete()
        return itm.renameTo(itmn)
    }//backUp
    @JvmStatic
    fun delFile(fileName: String): Int{
        if (fileName.isEmpty()) return -2
        val itm: File = File(fileName)
        if (! itm.isFile) return -1
        if (itm.delete()) return 1
        return 0
    }//delFile

    /**
     * Создание файла заданной длинны с рандомным содержанием
     * для тестирования
     */
    @JvmStatic
    fun creatTestFile(fileName: String, lengh: Int=0){
        var fname =fileName
        if (fname.isEmpty()) fname = "test.txt"
        if ("." !in fname) fname += ".txt"
        if (lengh<=0){
            saveStringToFile(fileName,"")
            return
        }
        val saveStringToFile = saveStringToFile(
            fileName,
            Random.nextBytes(lengh).toString()
        )
    }//fun
    /**
     * Копирование файла функцией системы
     */
    @JvmStatic
    fun systemCopyFile(inFile: String, outFile: String): Boolean{
        if (inFile.isEmpty() or outFile.isEmpty()) return false
        val  process = Runtime.getRuntime().exec(arrayOf("cp", inFile, outFile))
        val  result = process.waitFor()
        return result == 0
    }
    /**
     * Сохранение строки в файле
     */
    @JvmStatic
    fun saveStringToFile(fileName: String, outStr: String): Boolean{
        try {
            FileWriter(fileName, false).use { writer ->
                // запись всей строки
                writer.write(outStr)
                writer.flush()
                return true
            }
        } catch (ex: IOException) { println(ex.message) }
        return false
    }
    /**
     * Определение типа операционной системы
     * 1-Windows, 2-Unix/Linux, 3-MacOS, 0-Unknown
     */
    @JvmStatic
    fun detectOperatingSystem(): Int {
        val osName = System.getProperty("os.name").lowercase()
        return when {
            osName.contains("win") -> 1
            osName.contains("nix") || osName.contains("nux") || osName.contains("aix") -> 2
            osName.contains("mac") -> 3
            else -> 0
        }//when
    }//detectOperatingSystem
    /**
     * Задание кодировки символов в зависимости от типа операционной системы
     */
    @JvmStatic
    fun kodCharOs(): Charset {
        return when(detectOperatingSystem()){
            2-> Charsets.UTF_8
            else -> Charsets.US_ASCII
        }
    }//kodCharOs
    /**
     * Если один аргумент или второй пустой, то он является именем результата
     * Если два аргумента, то второй является новым суффиксом результата.
     * Возвращает Имя файла с измененным расширением либо второй аргумент,
     * если его длинна больше 4 символов
     */
    @JvmStatic
    fun outFile(name: String, param: String ="json"): String {
        if (name.length < 5) return "error"
        if (param.length > 4) return param
        return name.take(name.lastIndexOf('.')+1)+ param
    }//fun
}//object OperationsFile