package ms67i.DAOentity

import ms67i.DAO.ConnectSecDBase
import ms67i.DAO.lstCalendar
import ms67i.DAO.lstResource
import ms67i.DAO.putCalendar
import ms67i.DAO.putResource
import ms67i.DAO.synchronized
import ms67i.servis.prnCalendarLst
import ms67i.servis.prnResourceLst
import ms67i.utilits.nowData
import ms67i.utilits.nowDataLong
import ms67i.utilits.secondsNowInt
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class ResourceDbTest {
    @BeforeEach
    fun setUp() {
        println(">>> ResourceDbTest ${nowData()} day ${nowDataLong} > ${secondsNowInt()}")
    }

    @AfterEach
    fun tearDown() {
        println("\n=== ResourceDbTest ===")
        val conn = ConnectSecDBase()
        for ( x in conn.read(ResourceDb())) println(x)
        conn.close()
    }
    @Test
    fun printLst(){
        println(">>> ResourceDbTest >>>")
        val conn = ConnectSecDBase()
        for ( x in conn.read(ResourceDb())) println(x)
        conn.close()
    }
    @Test
    fun ClearTabel() {
        val conn = ConnectSecDBase()
        val  z = conn.clearTable(ResourceDb())
        println("==$z")
    }
    @Test
    fun getType() {
        val conn = ConnectSecDBase()
        val x=ResourceDb()
        val a= conn.testTableAndCreateRead(mutableListOf(x),true)
        println("Test Table ($a) ${lstResource.size}")
        if (a != ErrorPrnt.NORMAL.cod()) return
        for ( x in conn.read(ResourceDb())) println(x)
//        for ( x in conn.read(x)) println(x)

        println("---")
        println("add id:${putResource("_abcd_","",4)} ${lstResource.size}")
        println("add id:${putResource("","_ABCD_",4)} ${lstResource.size}")
        println("add id:${putResource("_abc_","_ABC_",4)} ${lstResource.size}")
        synchronized(lstResource)
        prnResourceLst()

//        val  z =conn.insert(lstResource)
        println(">>> Insert=${conn.insert(lstResource)}")
//        for ( x in conn.read(x)) println(x)
//        val  у =conn.modifyStatus(lstResource)
        println(">>> Modifi=${conn.modifyStatus(lstResource)}")
    }
    @Test
    fun TabelAdd() {
        val conn = ConnectSecDBase()
        for ( x in conn.read(ResourceDb())) println(x)
        println("Read ${lstResource.size}")
        println("add id:${putResource("_abcd_","_ABCD_",4)} ${lstResource.size}")
        synchronized(lstResource)
        prnResourceLst()
    }
}//ResourceDbTest