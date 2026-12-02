package ms67i.utilits

import java.io.File
import java.io.PrintWriter
import java.time.LocalDate
import java.time.LocalTime
/**
 * Создан 170626 для логирования выполняемых операций
 */
@Suppress("unused")
object LoggerMs67i {
    private var isInit = true//only initialize
    private var isLog =false //писать все данные или только необходимые
    private var fileName =""
    private var lst = PrintWriter(System.out,true)

    fun enableLog(){ isLog =false }//писать все данные
    fun disableLog(){isLog =true}//писать только необходимые
    /**
     * Писать данные
     */
    fun logger(str: String){
        if (!isLog) return
        lst.print(str)
//        lst.flush()
    }
    fun prLog(str: String){
        if (!LoggerMs67i.isLog) return
        print(str)
    }
    fun logIf(yes: Boolean,str: String){
        if (!yes) return
        lst.print(str)
    }
    /**
     * Писать все данные
     */
    fun logAlw(str: String){lst.println(str); lst.flush()}
    /**
     * Инициализация. pfileName -имя файла лога (без учета суффикса)
     * pisLog - писать все данные или только необходимые
     * str - дополнительная строка в начале файле лога
     */
    fun initLogger(pfileName: String, pisLog: Boolean=false){
        initLogger(pfileName,"",pisLog)
    }

    fun logFileName(pfileName: String): String{
        if (pfileName.isEmpty()) return ""
        val e = pfileName.indexOfLast { it == '.' }
        return  if (e > 0) pfileName.dropLast(e ) + ".log"
            else "$pfileName.log"
    }//logFileName

    fun initLogger(pfileName: String, str: String, pisLog: Boolean=false){
        isLog = isLog or pisLog
        if (isInit) {
            isInit=false
            if (pfileName.isEmpty()) {
                println("--- Start Logger to consol ---")
                return }
            val e = pfileName.indexOfLast { it == '.' }
            fileName = if (e > 0) pfileName.dropLast(e ) + ".log"
            else "$pfileName.log"
            @Suppress("RedundantExplicitType")
            val itm: File = File(fileName)
            if (itm.isFile) {
                @Suppress("RedundantExplicitType")
                val itmn: File = File("$fileName$")
                itm.renameTo(itmn)
            }
            lst = PrintWriter(fileName)
            println("--- Start Logger to file $fileName ---")
        } else lst.println("--- Seconds initialize ---")
        @Suppress("UNNECESSARY_SAFE_CALL")
        val h = LocalTime.now()?.hour ?:0
        @Suppress("UNNECESSARY_SAFE_CALL")
        val m = LocalTime.now()?.minute?:0
        val today = LocalDate.now()?:""
        val usr = System.getProperty("user.name")?:""
        lst.println("---$usr  $today  ${h}:${m} ---")
        if (str.isEmpty()) return
        lst.println(str)
    }

    @Suppress("RedundantSemicolon")
    fun closeLogger(str: String=""){
        if (!str.isEmpty()) lst.print(str)
        lst.println("\n--close Logger--")
        isInit=true
        lst.flush();
        if (fileName.isEmpty()) return
        lst.close()
        println("--- stop Logger ---")
    }
}//LogerMs67i



