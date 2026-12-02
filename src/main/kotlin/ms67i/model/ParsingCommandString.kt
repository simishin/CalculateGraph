package ms67i.model

import ms67i.utilits.OperationsFile

/**
 * Функционал для анализа командной строки.
 * create 24-06-2026 from ParsingComandString file project xlsxToJson
 * full local
 */
object ParsingCommandString {
    var fileInp: String =""
    var fileOut: String =""
    var fileAdd: String =""//- для модификации

    fun prntArS(args: Array<String>): String{
        var rz =" "
        for (i in args) { rz += i; rz +="  " }
        return rz
    }
    fun printGet(i: Int): String{
        return when(i){//
            -1 -> "NO arguments"
            -2 -> "The source file is not specified"
            -3 -> "The source JSON file is not specified"//нет файла с суффиксом .xlsx или .json
            -4 -> "The source XLSX file is not specified"//не достаточно параметров
            -5 -> "not enough parameters"// не удалось разобрать соотношение между файлами
            -6 -> "Not find File import"
            -7 -> "Not find File update"
            -8 -> "File XLSX is Small import"//проверка длинны файла (5000)
            -9 -> "File JSON is Small import"//проверка длинны файла (50)
            33 -> "Help"
            else -> {
                (if ((i and 1)== 1) ".json" else ".xlsx") + " " +
                        ( when((i ushr 1) and 3){
                            1 -> "полное лог. на консоль"
                            2 -> "лог. в файл"
                            3 -> "полное лог. в файл"
                            else -> "лог. на консоль"
                        }) + " " +
                        ( when((i ushr 3) and 7){
//                1 -> "изменяем тип"
//                2 -> "только создаем"
//                3 -> "создаем и изменяем"
                            4 -> "update"
                            5 -> "update, изменяем тип"
                            6 -> "update, только создаем"
                            7 -> "update, создаем и изменяем"
                            else -> "#${(i ushr 3) and 7}"
                        })
            }//else
        }//when
    }//printGet
    fun isFullLog(i: Int): Boolean = (i and 2) == 2
    fun isLogFile(i: Int): Boolean = (i and 4) == 4
    fun isHelp(i: Int): Boolean = i == 33
    fun isRUpdate(i: Int): Boolean = (i and 32) == 32
    fun isJsonToXlsx(i: Int): Boolean = (i and 1) == 1
    fun taskUpdate(i: Int): Int = (i ushr 3) and 3
    /**
     * Разбор командной строки. Находит имя файла исходных данных и определяет
     * имя файла результата, анализирует дополнительные параметры, предаваемые
     * в командной строке.
     * Результат сохраняет в OperationsFile.fileInp и OperationsFile.fileOut
     * и возвращает: положительный код при нормальном завершении, четный при
     * преобразовании xlsx в json и НЕ четный при json в xlsx
     */
    fun parsingCommandString(args: Array<String>): Int {
        if (args.isEmpty()) return -1
        var x = 0
        var file1 = -2
        var file2 = -2
        var file3 = -2
        var i=-1
        while (++i < args.size)
            when{
                (args[i].startsWith("-")) ->{
                    for (u in args[i]) when(u){
                        'h' -> return 33    //HELP
                        'l' -> x=x or 2     //полное логирование
                        'f' -> x=x or 4     //логирование в файл
                        'c' -> x=x or (16+32) //только создаем
                        't' -> x=x or ( 8+32) //изменяем тип
                        'u' -> x=x or 32    //update
//                        else -> x=x or 2
                    }//for
                }
                (args[i].endsWith(".xlsx") and (file1 < 0)) -> { file1 = i}
                (args[i].endsWith(".json") and (file2 < 0)) -> { file2 = i}
                (args[i].endsWith(".xlsx") and (file3 < 0)) -> { file3 = i}
//            else -> return -3//println("argument No detected!")
            }//while
        when{
            (( file1<0) and (file2<0)) -> return -2///нет файла с суффиксом .xlsx или .json
            (file2==-2) -> {//один xlsx, преобразование xlsx в json
                if ((x and 32)>0) return -3//не достаточно параметров
                fileInp = args[file1]
                fileOut = outFile(args[file1], "json")
            }
            (file1==-2) -> {//один json, преобразование json в xlsx
                if ((x and 32)>0) return -4//не достаточно параметров
                fileInp = args[file2]
                fileOut = outFile(args[file2], "xlsx")
                x ++
            }
            ((file1>-1) and (file2<0) and (file3>-1))-> return -3//println("argument No detected!")
            ((file1>-1) and (file2>-1) and ((x and 32)>0))->{
                fileInp = args[file1]
                fileAdd = args[file2]
                if (file3>-1) fileOut = args[file3]
                else fileOut = outFile(args[file1], "xlsx")
            }

            ( file1 < file2) -> {//два файла, преобразование xlsx в json
                fileInp = args[file1]
                fileOut = outFile(args[file1], args[file2])
            }
            ( file1 > file2) -> {//два файла, преобразование json в xlsx
                fileInp = args[file2]
                fileOut = outFile(args[file2], args[file1])
                x ++
            }
            else -> return -5
        }
        val voli = OperationsFile.volumeFile(fileInp)
        if (voli<0) return -6
//    println("%$x  ${x%2}")
        if ((voli<5000) and ((x%2)==0)) return -8  //for "xlsx"
        if ((voli<50) and ((x%2)==1)) return -9 //for "json"
        if ((x and 32)>0){
            val volj = OperationsFile.volumeFile(fileAdd)
            if (volj<0) return -7
            if (voli<50) return -9
        }
//    OperationsFile.renameToBackUp(OperationsFile.fileOut)
        OperationsFile.systemCopyFile(fileOut, fileOut+"$")

        return x
    }//parsingComandString
    /**
     * Если один аргумент или второй пустой, то он является именем результата
     * Если два аргумента, то второй является новым суффиксом результата.
     * Возвращает Имя файла с измененным расширением либо второй аргумент,
     * если его длинна больше 4 символов
     */
    fun outFile(name: String, param: String ="json"): String {
        if (name.length < 5) return "error"
        if (param.length > 4) return param
        return name.take(name.lastIndexOf('.')+1)+ param
    }//fun
}//ParsingCommandString