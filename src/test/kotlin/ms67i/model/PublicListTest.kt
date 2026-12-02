package ms67i.model

//import ms67i.Primavera.PublicList.getCalendar
//import ms67i.Primavera.PublicList.getIdWbsTree
import ms67i.Primavera.PrimStringToInt.lstCalendar
import ms67i.Primavera.PrimStringToInt.lstProdject
import ms67i.Primavera.PrimStringToInt.lstWbs
import ms67i.Primavera.PrimStringToInt.lstWbsCategory
//import ms67i.Primavera.PublicList.lstWbsT
import ms67i.Primavera.PrimStringToInt.putCalendar
import ms67i.Primavera.PrimStringToInt.putWBSCategory
//import ms67i.Primavera.PublicList.putWBS
import ms67i.Primavera.PrimStringToInt.putWBSn
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class PublicListTest {
    fun prnProject(){
        println("Prodject.size:"+lstProdject.size)
        for (e in lstProdject){ println(e) }
    }
//    fun prnWbsT(){
//        println("Wbs.size:"+lstWbsT.size)
//        for (e in lstWbsT){ println(e) }
//    }
    fun prnWbs(){
        println("Wbs.size:"+lstWbs.size)
        for (e in lstWbs){ println(e) }
    }
    @Test
    fun getLstWbs160726() {
        lstWbs.clear()
        assertEquals(-2,putWBSn(""))
        var z = -2
        z = putWBSn("luisa")

        z = putWBSn("simish.as")

        z = putWBSn("simish.2.2-wsd")

        z = putWBSn("simish.1.1-sssd")
        prnWbs()
//        println(">>>$z")
    }//getLstWbs160726

    @Test
    fun getLstWbs() {
        lstProdject.clear()
        assertEquals(-2,putWBSn(""))//если пусто
        assertEquals(0,putWBSn("luisa"))//только имя поекта
//        prnProject()
//        assertEquals(1,lstProdject.size)
        assertEquals(1,putWBSn("begin"))//только имя поекта
        assertEquals(2,putWBSn("simish"))//только имя поекта
        assertEquals(3,putWBSn("simish.as"))
        assertEquals(3,putWBSn("simish.as"))
        assertEquals(4,putWBSn("simish.2"))
        assertEquals(5,putWBSn("simish.2.2-wsd"))
        assertEquals(7,putWBSn("simish.1.1-sssd"))
        assertEquals(8,putWBSn("simish.2.2-liga"))
        prnWbs()
//        var str="simish.1"
//        str="simish.2"
//        str="simish.2.1"
//        val z1 =getIdWbsTree(str)
//        prnWbs()
//        println("level: $z1 \t")
    }//getLstWbs
    @Test
    fun putCatecoryTest(){
        lstWbsCategory.clear()
        assertEquals(-2,putWBSCategory(""))
        assertEquals(0,putWBSCategory("luisa"))
        assertEquals(0,putWBSCategory("luisa"))
        var r=putWBSCategory("asd")
        println("Wbs.size:"+lstWbsCategory.size+"\t  "+r)
        for (e in lstWbsCategory){ println(e) }
    }

    @Test
    fun getLstCalendar() {
        lstCalendar.clear()
        assertEquals(-2,putCalendar(""))//если пусто
        assertEquals(-1,putCalendar("calen-1"))//только имя поекта
        assertEquals(-1,putCalendar("calen-1"))//
        assertEquals(1,lstCalendar.size)
        assertEquals(1,putCalendar("calen-1.u1-1"))//
        assertEquals(2,putCalendar("calen-1.u1-2"))//
        assertEquals(4,putCalendar("calen-2.u1-1"))//
        assertEquals(7,putCalendar("calen-3.y3-1.a3-1"))//
        assertEquals(8,lstCalendar.size)
//        val x = getCalendar("calen-3")
//        println(">>$x \t${lstCalendar.size}")
        for (e in lstCalendar){ println(e) }

    }
}//PublicListTest