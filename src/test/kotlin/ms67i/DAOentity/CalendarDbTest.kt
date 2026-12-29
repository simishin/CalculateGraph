package ms67i.DAOentity

import ms67i.dao.ConnectSecDBase
import ms67i.dao.putCalendar
import ms67i.dao.synchronized
import ms67i.dao_entity.CalendarDb
import ms67i.dao_entity.ErrorPrnt
import ms67i.servis.prnClassLst
import ms67i.utilits.nowData
import ms67i.utilits.nowDataLong
import ms67i.utilits.secondsNowInt
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class CalendarDbTest {
    @BeforeEach
    fun setUp() {
        println(">>> CalendarDbTest ${nowData()} day ${nowDataLong} > ${secondsNowInt()}")
    }

    @AfterEach
    fun tearDown() {
        println(">>> CalendarDbTest >>>")
        val conn = ConnectSecDBase()
        for ( x in conn.read(CalendarDb)) println(x)
        conn.close()
    }
    @Test
    fun ClearTabel() {
        val conn = ConnectSecDBase()
        val  z = conn.clearTable(CalendarDb)
        println("==$z")
    }
    @Test
    fun getTabel() {
        val conn = ConnectSecDBase()
//        val x= CalendarDb()
        val a= conn.testTableAndCreateRead(CalendarDb,false)
        println("--- ($a)")
        if (a != ErrorPrnt.NORMAL.cod()) return

//        for ( x in conn.read(x)) println(x)

        val  y = putCalendar("asvW_Calendar",2)
        println("== id:$y")
        synchronized(CalendarDb.lst)
//        prnCalendarLst()
        prnClassLst(CalendarDb)
        val  z =conn.insert(CalendarDb)
        println(">>> Insert=$z")
//        for ( x in conn.read(x)) println(x)
        val  у =conn.modifyStatus(CalendarDb)
        println(">>> Modifi=$у")
        conn.close()
    }

    @Test
    fun CalendarClass() {
        val conn = ConnectSecDBase()
        if (conn.isTable(CalendarDb.parametrDAO )!=ErrorPrnt.NORMAL.cod()) ErrorPrnt.TABLE_NOT_FOUND.prn()
//        CalendarDb.lst.clear()
        assertEquals(0,CalendarDb.lst.size)
        CalendarDb.lst.addAll( conn.read(CalendarDb,2))
        assertEquals(3,CalendarDb.lst.size)
        val d = listOf(CalendarDb)
        conn.reLoadLstClass(d)
        prnClassLst(CalendarDb)
        assertEquals(3,CalendarDb.lst.size)
        assertEquals(0,putCalendar("AvW",0))
        println("== id:${putCalendar("svW",2)}  >>>${CalendarDb.lastIndexGlobal} ${CalendarDb.lastIndexProject} ")
        synchronized(CalendarDb.lst)//ставит два флага M & S
        prnClassLst(CalendarDb)

    }
    @Test
    fun CalendarClassQ() {
        val conn = ConnectSecDBase()
        if (conn.isTable(CalendarDb.parametrDAO )!=ErrorPrnt.NORMAL.cod()) ErrorPrnt.TABLE_NOT_FOUND.prn()
        assertEquals(0,CalendarDb.lst.size)
        assertEquals(3,putCalendar("svW",2))
        assertEquals(0,putCalendar("AvW",0))
        prnClassLst(CalendarDb)
    }

}