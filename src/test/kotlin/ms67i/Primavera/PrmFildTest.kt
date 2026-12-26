package ms67i.Primavera

import ms67i.primavera.PimaveraIsXlsx
import ms67i.primavera.PrimStringToInt.addListRelation
import ms67i.primavera.PrmFildEnum
import ms67i.primavera.entityStr.PrimRelation
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class PrmFildTest {
    /**
     * Построения таблицы связей работ Примаверы.
     * Список PimaveraIsXlsx.lstRelation
     * Печать списка связей
     */
    @Test
    fun addListRelationTest(){
        PimaveraIsXlsx.lstRelation.add(PrimRelation("A1010","A1020",1,0))
        PimaveraIsXlsx.lstRelation.add(PrimRelation("A1010","A1030",2,0))
        PimaveraIsXlsx.lstRelation.add(PrimRelation("A1010","A1040",1,7))
        PimaveraIsXlsx.lstRelation.add(PrimRelation("A1010","A1050",3,7))
        PimaveraIsXlsx.lstRelation.add(PrimRelation("A1000","A1010",1,0))
        PimaveraIsXlsx.lstRelation.add(PrimRelation("A1000","A1020",1,0))
        PimaveraIsXlsx.lstRelation.add(PrimRelation("A1000","A1030",1,0))
        addListRelation("A1010: FS 12, A1020: FF","A1000")
        addListRelation("A1060, A1070","A1000")
        addListRelation("A1000","A1000")
        addListRelation("A1010","A1000")
        addListRelation("A1010 FF","A2000",false)
        addListRelation("A1010 SS","A2000",false)
        addListRelation("A3000","A1000")
        addListRelation("A3000","A1000")
        addListRelation("A3000 SS","A1000")
        addListRelation("A3000 FF 9","A1000")
        for (e in PimaveraIsXlsx.lstRelation) println(e.prn())
    }//addListRelationTest


            @Test
    fun values() {
        var str=""
        val sizeType= 5
        var arx = IntArray(sizeType)
        println("  "+arx[0]+"  "+arx[1])
        str="delete_record_flag"
        var x: PrmFildEnum = PrmFildEnum.z
        try {
            x = PrmFildEnum.valueOf(str)
            arx[0] =x.ordinal
        }catch (e:IllegalArgumentException){
            x = PrmFildEnum.z
            println("$e")}
        assertEquals(99,arx[0])//проверка на целостность
        println("  "+arx[0]+"  "+arx[1])
//        str="status_code"
//        var a = PrmFild.values()
        x = PrmFildEnum.z
        str=""
        try {
            x = PrmFildEnum.valueOf(str)

            arx[1] =x.ordinal
        }catch (e:IllegalArgumentException){
            x = PrmFildEnum.z
            println("$e")}

        val d = PrmFildEnum.values()[arx[0]]
        println(x.name+"  "+arx[0]+"  "+d.name+"  "+arx[1])

        val i=80
        when (i){
            PrmFildEnum.task_id.ordinal->println("*****")
        }
        val j= PrmFildEnum.task_id.ordinal
        println("---$j")

    }

}