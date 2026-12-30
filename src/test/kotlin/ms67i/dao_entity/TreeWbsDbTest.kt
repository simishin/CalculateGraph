package ms67i.dao_entity

import ms67i.dao.ConnectSecDBase
import ms67i.dao.putResource
import ms67i.dao.putTreeWbs
import ms67i.servis.prnClassLst
import ms67i.utilits.nowData
import ms67i.utilits.nowDataLong
import ms67i.utilits.secondsNowInt
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class TreeWbsDbTest {
    @BeforeEach
    fun setUp() {
        println(">>> TreeWbsDbTest ${nowData()} day ${nowDataLong} > ${secondsNowInt()}")
    }

    @AfterEach
    fun tearDown() {
        println("\n=== TreeWbsDbTest ===")
        val conn = ConnectSecDBase()
        for ( x in conn.read(TreeWbsDb)) println(x)
        conn.close()
    }
    @Test
    fun ClearTabel() {
        val conn = ConnectSecDBase()
        val  z = conn.clearTable(TreeWbsDb)
        println("==$z")
    }
    @Test
    fun TestA() {
        val kl= TreeWbsDb
        kl.lst.clear()
        assertEquals(-13,putTreeWbs(7,44,""))
        assertEquals(0,kl.lst.size)
        kl.lastIndexGlobal=7
        kl.lastIndexProject=19
        println("add id:${putTreeWbs(33,13,"luisa")} sizeLst:${kl.lst.size}")
        println("add id:${putTreeWbs(33,13,"luisa")} sizeLst:${kl.lst.size}")
        println("add id:${putTreeWbs(33,19,"luisa")} sizeLst:${kl.lst.size}")
        assertEquals(2,kl.lst.size)

        assertTrue{kl.lst[0].isEquivalent(TreeWbsDb(33,13,"luisa",0,-1,7)) }
        assertTrue{kl.lst[1].isEquivalent(TreeWbsDb(33,19,"luisa",0,-1,8)) }
        println("add id:${putTreeWbs(33,21,"simish")} sizeLst:${kl.lst.size}")
        println("add id:${putTreeWbs(33,21,"simish.as")} sizeLst:${kl.lst.size}")
        println("add id:${putTreeWbs(33,21,"simish.as")} sizeLst:${kl.lst.size}")
        prnClassLst(kl,"-1-")
        assertEquals(4,kl.lst.size)
        assertTrue{kl.lst[2].isEquivalent(TreeWbsDb(33,21,"simish",0,-1,9)) }
        assertTrue{kl.lst[3].isEquivalent(TreeWbsDb(33,21,"as",1,9,10)) }
        println("add id:${putTreeWbs(33,21,"simish.2")} sizeLst:${kl.lst.size}")
        println("add id:${putTreeWbs(33,21,"simish.2.2-wsd")} sizeLst:${kl.lst.size}")
        println("add id:${putTreeWbs(33,21,"simish.1.1-sssd")} sizeLst:${kl.lst.size}")
        println("add id:${putTreeWbs(33,21,"simish.2.2-liga")} sizeLst:${kl.lst.size}")
        prnClassLst(kl,"-2-")
        assertEquals(9,kl.lst.size)
        assertTrue{kl.lst[4].isEquivalent(TreeWbsDb(33,21,"2",1,9,11)) }
        assertTrue{kl.lst[5].isEquivalent(TreeWbsDb(33,21,"2-wsd",2,11,12)) }
        assertTrue{kl.lst[6].isEquivalent(TreeWbsDb(33,21,"1",1,9,13)) }
        assertTrue{kl.lst[7].isEquivalent(TreeWbsDb(33,21,"1-sssd",2,13,14)) }
        assertTrue{kl.lst[8].isEquivalent(TreeWbsDb(33,21,"2-liga",2,11,15)) }
        val conn = ConnectSecDBase()
        println("Clear Table ${conn.clearTable(kl)}")
        assertEquals(9,conn.insert(kl))
    }
    @Test
    fun TestB() {
        val conn = ConnectSecDBase()
        val kl= TreeWbsDb
        assertEquals(ErrorPrnt.NORMAL.cod(),conn.testTableAndCreateRead(kl,true))
        println("size Read ${kl.lst.size}")
        prnClassLst(kl,"-1-")

        println("add id:${putTreeWbs(7,44,"")} ${kl.lst.size}")
        prnClassLst(kl,"-2-")
    }

}//TreeWbsDbTest