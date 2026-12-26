package ms67i.DAOentity

import ms67i.dao.ConnectSecDBase
import ms67i.dao.lstResource
import ms67i.dao.putResource
import ms67i.dao.reLoadResurce
import ms67i.dao.synchronized
import ms67i.dao_entity.ErrorPrnt
import ms67i.dao_entity.ResourceDb
import ms67i.servis.printConecn
import ms67i.servis.prnResourceLst
import ms67i.utilits.nowData
import ms67i.utilits.nowDataLong
import ms67i.utilits.secondsNowInt
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.sql.SQLException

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
        val x= ResourceDb()
        val a= conn.testTableAndCreateRead(mutableListOf(x),true)
        println("Test Table ($a) ${lstResource.size}")
        if (a != ErrorPrnt.NORMAL.cod()) return
        for ( x in conn.read(ResourceDb())) println(x)
//        for ( x in conn.read(x)) println(x)

        println("---")
        println("add id:${putResource("","",4)} ${lstResource.size}")
        println("add id:${putResource("_abcd_","",4)} ${lstResource.size}")
        println("add id:${putResource("","_cdfg_",4)} ${lstResource.size}")
        println("add id:${putResource("_efg_","_efgh_",4)} ${lstResource.size}")
        println("add id:${putResource("_abcd_","_cdfg_",4)} ${lstResource.size}")
        synchronized(lstResource)
        prnResourceLst()
        println(">>> Insert=${conn.insert(lstResource)}")
        println(">>> Insert=${conn.update(lstResource)}")
        println(">>> Modifi=${conn.modifyStatus(lstResource)}")

    }
    @Test
    fun TabelAdd() {
        val conn = ConnectSecDBase()
//        conn.printConecn()
        println("Clear Table ${conn.clearTable(ResourceDb())}")
//        conn.printConecn()
        lstResource.clear()
        assertEquals(-13,putResource("","",4))
        assertEquals(0,lstResource.size)
        ResourceDb.lastIndex=17
        assertEquals(17,putResource("_abcd_","",4))
        assertEquals(18,putResource("","_cdfg_",4))
        assertEquals(19,putResource("_efg_","_efgh_",4))
        assertEquals(17,putResource("_abcd_","_cdfg_",4))
        assertEquals(20,putResource("_xdfg_","",0))
        assertEquals(21,putResource("","_xdfg_",0))
//        prnResourceLst("-0-")
        assertEquals(5,lstResource.size)
        assertTrue {  lstResource[0].isEquivalent(ResourceDb(4, "_abcd_", "_cdfg_")) }
        assertTrue {  lstResource[1].isEquivalent(ResourceDb(4, "", "_cdfg_")) }
        assertTrue {  lstResource[2].isEquivalent(ResourceDb(4, "_efg_", "_efgh_")) }
        synchronized(lstResource)
        assertEquals(4,conn.insert(lstResource))
        assertEquals(0,conn.update(lstResource))
        assertEquals(0,conn.modifyStatus(lstResource))
//        prnResourceLst("-1-")
        val zl= reLoadResurce()
//        prnResourceLst("-2- (${zl})")
        assertEquals(4,zl)
//        println("\nResourceDb.lastIndex ${ResourceDb.lastIndex}")
        assertEquals(20,putResource("_xdfg_","_xdfg_",0)) //идентификатор проекта не изменился

        assertEquals(0,conn.insert(lstResource))
        assertEquals(1,conn.update(lstResource))
        assertEquals(0,conn.modifyStatus(lstResource))
        assertEquals(1,conn.deleteRecord(lstResource))
        prnResourceLst("-3-")
//        println(">>>delete=${conn.deleteRecord(lstResource)}")
        conn.printConecn()
    }

    @Test
    fun TabelTestUpdate() {
        val conn = ConnectSecDBase()
        val r = ResourceDb()
        val lst = conn.read(r)
        if (lst.isEmpty()) return
        for ( x in lst) println(x)
        val i=7
        r.id= i.toLong()
        conn.testUpdate(i.toLong())
    }
}//ResourceDbTest

//-------------------------------------------------------------------------
fun ConnectSecDBase.testUpdate(i: Long): Int{
    val sql="UPDATE ResourceDbSim SET " +
            "status = ?" +
//            ", modifiData = ?, " +
//            "author = ?, orderItm = ?, name = ?, title = ?, type = ?" +
//            ", role = ?, unitMeasure = ?, defaultUnit = ?  " +
            "  WHERE id = ?; "
    var rez =0
    try {
        connect.setAutoCommit(false) // Отключаем автокоммит
        connect.prepareStatement(sql).use { stmt ->
            stmt.setInt(1,5)
//            stmt.setInt(2,6)
//            stmt.setInt(3,7)
//            stmt.setInt(4,5)
//            stmt.setString(5,"3edfg")
//            stmt.setString(6,"3edfg")
//            stmt.setInt(8,5)
//            stmt.setInt(9,5)
//            stmt.setInt(10,5)
//            stmt.setLong(11,i)
            stmt.setLong(2,i)
            stmt.addBatch()

            rez = stmt.executeBatch().sum()
            println("resultat $rez")
        }
        connect.commit()

    } catch (e: SQLException) {
        println(e.message)
        connect.rollback()  //откат транзакции
        ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
    } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
    return rez
}