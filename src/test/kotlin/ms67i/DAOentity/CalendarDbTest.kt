package ms67i.DAOentity

import ms67i.dao.ConnectSecDBase
import ms67i.dao.lstCalendar
import ms67i.dao.putCalendar
import ms67i.dao.synchronized
import ms67i.dao_entity.CalendarDb
import ms67i.dao_entity.ErrorPrnt
import ms67i.servis.prnCalendarLst
import ms67i.utilits.nowData
import ms67i.utilits.nowDataLong
import ms67i.utilits.secondsNowInt
import org.junit.jupiter.api.AfterEach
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
        for ( x in conn.read(CalendarDb())) println(x)
        conn.close()
    }

    @Test
    fun getTabel() {
        val conn = ConnectSecDBase()
        val x= CalendarDb()
        val a= conn.testTableAndCreateRead(mutableListOf(x),false)
        println("--- ($a)")
        if (a != ErrorPrnt.NORMAL.cod()) return

//        for ( x in conn.read(x)) println(x)

        val  y = putCalendar("asvW_Calendar",2)
        println("== id:$y")
        synchronized(lstCalendar)
        prnCalendarLst()

        val  z =conn.insert(lstCalendar)
        println(">>> Insert=$z")
//        for ( x in conn.read(x)) println(x)
        val  у =conn.modifyStatus(lstCalendar)
        println(">>> Modifi=$у")



        conn.close()
    }

    @Test
    fun ClearTabel() {
        val conn = ConnectSecDBase()
        val  z = conn.clearTable(CalendarDb())
        println("==$z")
    }

}