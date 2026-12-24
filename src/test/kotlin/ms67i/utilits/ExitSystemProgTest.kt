package ms67i.utilits

import ms67i.DAO.lstCalendar
import ms67i.JsonXlsx.OperationJSON
import ms67i.JsonXlsx.entityJSON.SerializMs67i
import ms67i.JsonXlsx.entityJSON.SheetXlsxJson
import ms67i.Primavera.PimaveraIsXlsx
import ms67i.Primavera.PimaveraIsXlsx.lstRelation
import ms67i.Primavera.PimaveraIsXlsx.lstTask
import ms67i.Primavera.PimaveraIsXlsx.setingsIdTask
//import ms67i.Primavera.PrimStringToInt.lstCalendar
import ms67i.Primavera.PrimStringToInt.lstResurs
import ms67i.Primavera.PrimStringToInt.lstTaskDscr
import ms67i.Primavera.PrimStringToInt.lstWbs
import ms67i.Primavera.PrimStringToInt.lstWbsCategory
//import ms67i.Primavera.PublicList.lstWbsT

import ms67i.utils.ExitSystemProg
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class ExitSystemProgTest {
    @Test
    fun testLocaftion() {
        println("Запуск внешеного приложения из " + System.getProperty("user.dir"))
        println("object ExitSystemProg.isLocalStart() => " + System.getProperty("user.name"))//mishin@CONSTELLATION.LOCAL
        println(" " + System.getProperty("user.home"))///home/CONSTELLATION.LOCAL/mishin
        println(" " + System.getProperty("os.name"))//Linux
        println(" " + System.getProperty("os.version"))//6.1.141-1-generic
        var local = 0;
        println("${ExitSystemProg.isLocalStart().also { local = it }}")//определения места запуска
        assertNotEquals(local, 0, "nof testing local machina")

        assertFalse(ExitSystemProg.execlTraslate())//Запуск внешнего преобразования
        ExitSystemProg.dir("../../input")
    }//testLocaftion-----------------------------------------------

    @Test
    fun testExistExtProg() {
        var local = 0;
        println("Local Start: ${ExitSystemProg.isLocalStart().also { local = it }}")//определения места запуска
        assertNotEquals(local, 0, "nof testing local machina")
//        ExitSystemProg.dir("../../input")
        println("${ExitSystemProg.execlTraslate()}")//Запуск внешнего преобразования
        //Строка с именем файла исходных данных
        val fileXlsx = ExitSystemProg.pathFileIn("simish.xlsx")
        val fileJson = OperationsFile.outFile(fileXlsx)
        println("$fileXlsx -> $fileJson")

//        val inTabl = ReadWriteXLSXfile()
        val arSh = ArrayList<SheetXlsxJson>()
//        val arr:ArrayList<SerializMs67i> = inTabl.lstSheet as ArrayList<SerializMs67i>
        val arr: ArrayList<SerializMs67i> = arSh as ArrayList<SerializMs67i>
        arr.add(SheetXlsxJson())
        OperationJSON.readArrObjectR(fileJson, arr)//читаю JSON
//        println(">>>>>>>> ${arr.size}")
//        for (i in arr) println(i.prnt())
        PimaveraIsXlsx.detect(arr)

        println("lstTask = ${lstTask.size}")
        for (q in lstTask) println("${q.prn()}")
//        val i = whatID(lstTask)
//        var j: Int =-1
//        j=whatID(lstTask,14)
//        println("lstRelation = ${lstRelation.size} \t ${whatID(lstTask)} \t ${j}")
        setingsIdTask()
        for (q in lstRelation) println("${q.prn()}")
//        for (e in lstRsrc)println("$e")
//        for (e in lstTaskRsrc)println("$e")
//        for (e in lstProjCost)println("$e")
//        println("itmUser == ${itmUser?.seting}")

        val d = PimaveraIsXlsx.itmUser
//        println("seting:'${d?.seting}'")
        val b0 = d?.formatData()
//        println("b01 = $b0 \t${d?.isPrimUser()}")

//        val b1 = initListTaskId(d) //Инициализация stTaskId,  lstTaskDscr
//        println("b1 = $b1")
//        val b2 =initListRelationId()//Инициализация lstRelatId
//        println("b2 = $b2")
//        for (p in lstRelatId) println("$p")
//        for (t in lstTaskId) println("$t")
        println()
        for (d in lstTaskDscr)println("$d")

//        for (e in lstProdject)println("$e")
        for (e in lstWbs)println("$e")
        println("lstResurs=${lstResurs.size}")
        for (e in lstResurs)println("$e")
        for (e in lstCalendar)println("$e")
        for (e in lstWbsCategory)println("$e")
    }//fun

}//class ExitSystemProgTest