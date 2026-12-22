package ms67i.DAOentity

import ms67i.DAO.ConnectSecDBase
import ms67i.DAO.lstCalendar
import ms67i.DAO.putCalendar
import ms67i.DAO.synchronized
import ms67i.servis.prnCalendarLst
import ms67i.utilits.nowData
import ms67i.utilits.nowDataLong
import ms67i.utilits.secondsNowInt
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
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
        val x=CalendarDb()
        val a= conn.testTableAndCreate(x)
        println("--- ($a)")
        if (a != ErrorPrnt.NORMAL.cod()) return

//        for ( x in conn.read(x)) println(x)

        putCalendar("afgx_Calendar",2)
        synchronized(lstCalendar)
        prnCalendarLst()

        val  z =conn.insertLst(lstCalendar)
        println(">>> Insert=$z")
//        for ( x in conn.read(x)) println(x)

        conn.close()
    }

//    @Test
//    fun setTabel() {
//    }

}