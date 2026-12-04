package ms67i.DAOentity

import ms67i.DAO.ConnectSecDBase
import ms67i.DAO.inizializSesion
import ms67i.utilits.nowData
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class BaseItemTest {
    @BeforeEach
    fun setUp() {
        println(">>> BaseItemTest ${nowData()}")
    }

    @AfterEach
    fun tearDown() {
        println(">>> BaseItemTest >>>")
    }
    /**
     * Проверка элемента на функциональность методов
     */
    @Test
    fun testA() {
        val x = AuthorDb()
        x.set(0,12L)
        x.set(1,20)
        x.set(2,30)
        x.set(3,40)
        x.set(4,50)
        x.set(5,60)
        x.set(6,70)
        x.set(7,"x7")
        x.set(8,"x8")
        x.set(9,10)
        println("${x.toString()}")
        assertEquals(12L,x.get(0))
        assertEquals(20,x.get(1))
        assertEquals(30,x.get(2))
        assertEquals(40,x.get(3))
        assertEquals(50,x.get(4))
        assertEquals(60,x.get(5))
        assertEquals(70,x.get(6))
        assertEquals("x7",x.get(7))
        assertEquals("x8",x.get(8))
        assertEquals(-3,x.get(9))
    }//testA
    /**
     * Чтение списка таблиц из базы
     */
    @Test
    fun testB() {
        val conn = ConnectSecDBase()
        conn.prnTableList()
        conn.close()
    }
    /**
     *  Удаление таблицы
     */
    @Test
    fun testC() {
        val x = AuthorDb()
        val conn = ConnectSecDBase()
        println("delete:"+conn.deleteTable(x))
    }
    /**
     * Создание таблицы
     */
    @Test
    fun testD() {
        val x = AuthorDb()
        val conn = ConnectSecDBase()
        val istab= conn.isTable(x.parametrDAO)
        println("isTable: _$istab _")
        if (istab<0) {conn.createTable(x.parametrDAO,false) }
        conn.prnTableList()
        conn.close()
    }
    /**
     * Запись и чтение данных
     */
    @Test
    fun testE() {
        val conn = ConnectSecDBase()
        val x = AuthorDb()
        val lst: MutableList<LinkDBase> =  ArrayList<LinkDBase>()
        lst.add(x)
        val y =conn.read(lst)
        for (e in lst) println("${e.toString()}  ")
        println("=${y}")

        x.set(0,12L)
        x.set(1,20)
        x.set(2,30)
        x.set(3,40)
        x.set(4,50)
        x.set(5,60)
        x.set(6,70)
        x.set(7,80)
        x.set(8,"x7")
        x.set(9,"x8")
        x.set(10,10)
        println("${x.toString()}")
        val i: Int= conn.insert(x)
        conn.close()
    }

    /**
     * Чтение Авторов
     */
    @Test
    fun testF() {
        val conn = ConnectSecDBase()
        val lst: MutableList<LinkDBase> = mutableListOf(AuthorDb())
        val y =conn.read(lst)
        for (e in lst) println("${e.toString()}  ")
        println("=${y}")
        conn.close()
    }
    /**
     * Проверка инициализации сессии
     */
    @Test
    fun testG() {
        val conn =inizializSesion()
        val lst: MutableList<LinkDBase> = mutableListOf(AuthorDb())
//        val conn = ConnectSecDBase()
        val y =conn.read(lst)
        for (e in lst) println("${e.toString()}  ")
        println("=${y}")
        conn.close()
    }

    /**
     * Проверка удаления записи по идентификатору
     */
    @Test
    fun testH() {
        val conn = ConnectSecDBase()
        val x = AuthorDb()
        x.id=13
        println("=${conn.deleteRecord(x)}")

    }
    /**
     * Проверка изменения записи
     */
    @Test
    fun testJ() {
        val conn = ConnectSecDBase()
        val x = AuthorDb()
        x.idPrj=0
        val lst: MutableList<LinkDBase> = mutableListOf(x)
        val i =conn.read(lst)
        println("=${i}")
        val k= lst.first() as AuthorDb
        k.status++
        conn.update(k)
        val j =conn.read(lst)
        for (e in lst) println("${e.toString()}  ")
        println("=${j}")
        conn.close()
    }

}//class BaseItemTest