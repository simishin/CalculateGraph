package ms67i.DAOentity

import ms67i.DAO.ConnectSecDBase
import ms67i.DAO.ParametrTable
import ms67i.DAO.inizializSesion
import ms67i.utilits.RootData
import ms67i.utilits.nowData
import ms67i.utilits.nowDataLong
import ms67i.utilits.secondsNowInt
import ms67i.utilits.translData
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDate.ofEpochDay
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.TimeZone


class BaseItemTest {
    @BeforeEach
    fun setUp() {
        println(">>> BaseItemTest ${nowData()} day ${nowDataLong} > ${secondsNowInt()}")
    }

    @AfterEach
    fun tearDown() {
        println(">>> BaseItemTest >>>")
    }
    @Test
    /**
     * Проверка проверки таблицы
     */
    fun test0() {
        val conn = ConnectSecDBase()

        val paramTable="CellError,id:int*ip,objToString:varchar0101,typeError:int";
        var b = ParametrTable("CellErrorZ,id:int*ip,objToString:varchar0101,typeError:int")
        assertEquals(-8,conn.isTable(b))//TABLE_NOT_FOUND
        b = ParametrTable("CellError,id:int*ip,objToStringZ:varchar0101,typeError:int")
        assertEquals(-9,conn.isTable(b))//TRUCTURE_TABLE_ERROR objToString-varchar (101)
        b = ParametrTable("CellError,id:int*i,objToString:varchar0101,typeError:int")
        assertEquals(-9,conn.isTable(b))//TRUCTURE_TABLE_ERROR Primary Key Column: id NOT found
        b = ParametrTable("CellError,id:int*ip,objToString:varchar0101")
        assertEquals(-9,conn.isTable(b))//TRUCTURE_TABLE_ERROR Smol parameter Table
        b = ParametrTable("CellError,id:int*ip,objToString:varchar0101,typeError:int,as:int")
        assertEquals(-9,conn.isTable(b))//STRUCTURE_TABLE_ERROR More parameter Table
        b = ParametrTable("CellError,id:int*ip,objToString:varchar0101,typeError:int")
        assertEquals(1,conn.isTable(b))
//        b.tabName=""
        b = ParametrTable(",id:int*ip,objToString:varchar0101,typeError:int")
        assertEquals(-7,conn.isTable(b)) //Table name isEmpty:()
        val x = AuthorDb()
        val l: MutableList<LinkDBase> = mutableListOf(x)
        val y =conn.isTable(l)

        println("==$y")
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
    /**
     * Отладка работы с датой
     */
    @Test
    fun testK() {
        println(" 43000==${RootData} day month jear")
        println("->${translData(RootData+10)}")
                val begSecund = 1610643835L //2021-01-15T00
        val x = ofEpochDay(12)//количество дней
        println(x)

        val startDate = LocalDate.of(2024, 5, 10)
//        val startInstant = startDate.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()//81269891 sec
        val startInstant = startDate.atStartOfDay(ZoneOffset.UTC).toInstant()           //81269963 sec
        val nowInstant = java.time.Instant.now()

        val duration = Duration.between(startInstant, nowInstant)

        // Только секунды (может быть больше 60, это общее количество секунд)
        val totalSeconds = duration.toSeconds()
        println("Всего секунд: $totalSeconds")

        //Если тебе нужно просто «сколько секунд с эпохи Unix (1970) до сейчас»
        val secondsSinceEpoch = java.time.Instant.now().epochSecond
        println(secondsSinceEpoch)

        val obj = ProjectDb()
        val name = obj::class.simpleName
        println("!!!---${name}")

    }

fun secondsToDateString(secondsSinceEpoch: Long): String {
    // 1. Из секунд делаем момент времени (Instant — всегда в UTC)
    val instant = Instant.ofEpochSecond(secondsSinceEpoch)

    // 2. Превращаем в дату/время в локальном поясе (или укажите свой ZoneId)
    val localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault())

    // 3. Форматируем в строку
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
    return localDateTime.format(formatter)
}


}//class BaseItemTest