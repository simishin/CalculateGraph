package ms67i.DAO

import ms67i.DAO.idAuthor
import ms67i.DAOentity.BaseItem
import ms67i.DAOentity.ErrorPrnt
import ms67i.DAOentity.LinkDBase
import ms67i.utilits.nowData
import ms67i.utilits.secondsNowInt
//import sun.jvm.hotspot.HelloWorld.e
import java.sql.*
import java.io.FileInputStream
import java.io.IOException
import java.util.*
import kotlin.collections.first
import kotlin.collections.forEachIndexed
import kotlin.collections.joinToString
import kotlin.collections.plusAssign
import kotlin.collections.sum
import kotlin.io.use
import kotlin.ranges.until
import kotlin.reflect.KClass
import kotlin.system.exitProcess
import kotlin.text.equals
import kotlin.text.isEmpty
import kotlin.to
import kotlin.use

/**
 * Создан 301026 как развитие object ConnectDb
 * для организации подключения к двум базам данных
 * Типы ошибок:
 * ClassNotFoundException не может найти нужный класс
 * NoSuchMethodException возникает при попытке вызвать метод, не существующий в классе.
 * InvocationTargetException Если вызываемый метод или конструктор выдаёт исключение;
 * InstantiationException возникает при попытке создать экземпляр класса с помощью метода Class.newInstance()
 * IllegalAccessException когда приложение пытается получить доступ к полю, методу или конструктору,
 * но выполняемый в данный момент метод не имеет необходимых прав доступа
 * SQLException
 */
class ConnectSecDBase {//ConnectSecDBase
    var connect:Connection
    init {
        if (!sets){
            println("ConnectSecDBase isNot initialized from data base (file: connectDB.properties)")
            exitProcess(2)
        }
        when(typeBase){
            0->Class.forName("org.postgresql.Driver").getDeclaredConstructor().newInstance();
            else -> Class.forName("net.sourceforge.jtds.jdbc.Driver").getDeclaredConstructor().newInstance();
        }
        connect = DriverManager.getConnection(url, username, password)
    }//init
    companion object{
        var username: String="" //имя пользователя для подключения к базе данных
        var password: String="" //пароль для подключения к базе данных
        var url: String="" //путь к базе данных
        var typeBase: Int=0 //обработанный тип базы данных
        val sets = sete()   //статус получения данных для подключения к базе данных из файла настроек
        fun sete(): Boolean {
            val props = Properties()
            val file = "../../input/connectDB.properties" //находится в корне вместе с pom.xml
                try {
                FileInputStream(file).use { input ->
                    props.load(input)
                    typeBase = when(props.getProperty("type")){
                        "postgresql" -> 0
                        "mssql" ->1
                        else -> -1
                    }
                    username = props.getProperty("username","")
                    password = props.getProperty("password","")
                    url = props.getProperty("url","")
                }
            } catch (e: IOException) { e.printStackTrace() }
            println("Connect set:$typeBase $username:$password > $url")
            return typeBase>=0 && !username.isEmpty() && !password.isEmpty() && !url.isEmpty()
        }//init
    }//companion

    fun close(){ if (!connect.isClosed) connect.close() }

    fun prnTableList(){
        if (connect.isClosed){ ErrorPrnt.CONNECT_CLOSE.prn();return }
        var i=0
        try {
            val meta = connect.getMetaData()
            val catalog: String? = null
            val schemaPattern: String? = null
            val tableNamePattern: String? = null
            val types = arrayOf<String?>("TABLE")
            val rsTables = meta.getTables(catalog, schemaPattern, tableNamePattern, types)

            println(" TABLE: ")
            while (rsTables.next()) {
                val tableName = rsTables.getString(3)
                println("${i++}: " + tableName)
            }//while
        } catch (e: SQLException) { ErrorPrnt.SQL_EXSEPTION.prn(e) }
        finally {
            connect.close()
            println("Conect CLOSE/ tables: ${i}")
        }
    }//prnTableList

    fun testTableAndCreate(itm: LinkDBase): Int{
        val x = isTable(itm)
        return if(x==ErrorPrnt.TABLE_NOT_FOUND.cod())
            createTable(itm) else x
    }
    /**
     * Контроль таблиц при инициализации проекта.
     * Если таблица есть, то считываю данные и возвращаю количество считанных сток,
     * Если нет то создаю пустую таблицу и возвращаю 0.
     * Если формат таблицы не соответствует, то возвращаю -3
     * Если конест потерян, то -4
     * Если первый объект не инициализирован, то -3
     */
    fun testTable(lst: MutableList<LinkDBase>,readDb: Boolean=true): Int {
        val z = when(isTable(lst)){
            ErrorPrnt.NORMAL.cod()->if (readDb) read(lst) else 0
            ErrorPrnt.TABLE_NOT_FOUND.cod()->createTable(lst)
            else -> ErrorPrnt.ERRORQ.cod()
        }
        return z
    }
    /**
     * Очистка содержимого таблицы
     */
    fun clearTable(itm: LinkDBase):Int {
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.prn()
        var rez=0
        val sql = "DELETE TABLE ${itm.paramDAO().tabName}"
        try {
            connect.use { connection -> rez=connection.createStatement().executeUpdate(sql) }
        } catch (e: SQLException) { return ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rez
    }//clearTable

    /**
     * Удаление записей
     */
    fun deleteRecord(itm: LinkDBase, nameWh: String="", idWh: Int=-1): Int{
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.prn()
        var rez=0
        val sql = if (nameWh.isEmpty()) {
            if (itm.whereSql().isEmpty()) return ErrorPrnt.SQL_WHEN_ISNOT.prn()
            "DELETE FROM ${itm.paramDAO().tabName} ${itm.whereSql()}"
            } else
            "DELETE FROM ${itm.paramDAO().tabName} WHERE ${nameWh} = ${idWh}"
        try {
            connect.use { connection -> rez=connection.createStatement().executeUpdate(sql) }
        } catch (e: SQLException) { return ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rez
    }//deleteRecord

    private fun executeModifi(sql: String): Int{
        var rez=0
        return try {
            connect.use { connection -> rez=connection.createStatement().executeUpdate(sql) }
            rez
        } catch (e: SQLException) { ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
        } catch (ex: Exception) { ErrorPrnt.EXCEPTOIN.prn(ex) }
    }//executeModifi

    /**
     * Удаление таблицы из базы данных
     * Параметр: имя объекта
     * Результат:
     */
    fun deleteTable(itm: LinkDBase):Int {
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.prn()
        val sql = "DROP TABLE ${itm.paramDAO().tabName}"
        return executeModifi(sql)
    }//deleteTable
    /**
     * Удаление таблицы из базы данных
     * Параметр: имя таблицы
     * Результат:
     */
    fun deleteTable(name:String):Int {
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.prn()
        val sql = "DROP TABLE ${name}"
        return executeModifi(sql)
    }//deleteTable
    /**
     * Создание таблицы базы данных
     * Параметр: имя таблицы, строка параметров полелй
     * Результат: ИСТИНА, если нормально создалась
     */
    fun createTable(itms: List<LinkDBase>): Int { return createTable(itms.first().paramDAO()) }
    fun createTable(itm:LinkDBase): Int { return createTable(itm.paramDAO()) }
    fun createTable(paramTable: ParametrTable): Int{
        if ( paramTable.tabName.isEmpty()) return ErrorPrnt.TABL_NAME_ISEMPTY.prn()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.prn()
        //проверяем дальше соответствие полей
        val sql = paramTable.sQLcreateTabl(typeBase)
        val statement: Statement = connect.createStatement()
        try {
            val rowsCount: Int = statement.executeUpdate(sql)
            println("Create Table:${paramTable.tabName} =$rowsCount")
        } catch (e: SQLException) { return ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return ErrorPrnt.NORMAL.cod()
    }//createTable

    fun isTable(itms: List<LinkDBase>): Int { return isTable(itms.first().paramDAO()) }
    fun isTable(itm: LinkDBase): Int { return isTable(itm.paramDAO()) }
    /**
     * Проверяет наличие таблицы и соответствие ее структуры
     * @param paramTable информация о таблице
     * @return ИСТИНА если таблица существует и структура соответствует
     * Результат: -1 если не найдена, 0 если не совпадает, 1 если нормально
     */
    fun isTable(paramTable: ParametrTable): Int {
        var meta: DatabaseMetaData? = null
        if (paramTable.tabName.isEmpty()) {
            return ErrorPrnt.TABL_NAME_ISEMPTY.prn() }
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        try {
            meta = connect.getMetaData()
            val catalog: String? = null
            val schemaPattern: String? = null
            val tableNamePattern: String? = null
            val types = arrayOf<String?>("TABLE")
            val rsTables = meta!!.getTables(catalog, schemaPattern, tableNamePattern, types)
            var nx = false
            var tableName: String? = null
            //перебираю таблицы
            while (rsTables.next()) {
                tableName = rsTables.getString(3)
                if (paramTable.tabName.equals(tableName,true)) {
                    nx = true
                    break
                }
            }
            if (!nx) { return ErrorPrnt.TABLE_NOT_FOUND.prn(paramTable.tabName) }
            //проверяем дальше соответствие полей
            val columnNamePattern: String? = null
            val rsColumns = meta.getColumns(catalog, schemaPattern, tableName, columnNamePattern)

            var i= paramTable.lst.size
            while (rsColumns.next()) {
                i--
                if (i<0) {//таблица меньше макета
                    return ErrorPrnt.STRUCTURE_TABLE_ERROR.prn("Smol parameter Table") }
                val columnName = rsColumns.getString("COLUMN_NAME")
                val columnType = rsColumns.getString("TYPE_NAME")
                val columnSize = rsColumns.getInt("COLUMN_SIZE")

                if( !paramTable.analizColumn(columnName, columnType, columnSize)) {
                    return ErrorPrnt.STRUCTURE_TABLE_ERROR.prn("$columnName-$columnType ($columnSize)") }
            }//while
            if (i>0) {//таюлица больше макета
                return ErrorPrnt.STRUCTURE_TABLE_ERROR.prn("More parameter Table") }
            //проверка первичного ключа
            var rez = true
            val rsPK = meta.getPrimaryKeys(catalog, schemaPattern, tableName)
            while (rsPK.next()) {
                val primaryKeyColumn = rsPK.getString("COLUMN_NAME")
                rez = rez && paramTable.analizColumnPrKey(primaryKeyColumn)
                if (!rez) println("\tPrimary Key Column: ${primaryKeyColumn} NOT found")
            }
            return if (rez) ErrorPrnt.NORMAL.cod() else ErrorPrnt.STRUCTURE_TABLE_ERROR.prn("primaryKey")
        } catch (e: SQLException) { throw kotlin.RuntimeException(e) }
    } //isTable

    /**
     * Изменить статус объекта и дату модификации
     */
    fun modifyStatus(itms: MutableList<LinkDBase>): Int {
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val itme=itms.first()
        val sql =  itme.paramDAO().chageStatus
//        println(">>>update $sql")
        var rez: Int=0
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                for (itm in itms){
                    if ((itm as BaseItem).id < 0) continue //обход для новых
                    if (itme::class != itm::class) continue //обход по несовпадению типов
                    if (itm.status.and(BaseItem.MODIFIED) == 0) continue //обход для
                    getModifiStatus(itm,stmt)
                    stmt.addBatch()
                }
                rez = stmt.executeBatch().sum()
            }
            connect.commit()
        } catch (e: SQLException) {
//            ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
            connect.rollback()  //откат транзакции
//            return -2
            return ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rez
    }

    /**
     * Изменение списка элементов в базе с автоматическим заполнением полей
     * автора и даты модификации. Остальные элементы переписываются,
     * кроме идентификатора проекта, идентификатора внутри проекта и даты создания.
     */
    fun update(itms: MutableList<LinkDBase>): Int {
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val itme=itms.first()
        val sql =  itme.paramDAO().updateSql
//        println(">>>update $sql")
        var rez: Int=0
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                for (itm in itms){
//                    getObject(itm,stmt)
//                    stmt.setLong(i,itm.id())
                    getObjModifi(itm,stmt)
                    stmt.addBatch()
                }
                rez = stmt.executeBatch().sum()
            }
            connect.commit()
        } catch (e: SQLException) {
//            ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
            connect.rollback()  //откат транзакции
//            return -2
            return ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rez
    }//update

    fun updateLst(itms: MutableList<LinkDBase>): Int {
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val itme=itms.first()
        val sql =  itme.paramDAO().updateSql
//        println(">>>update $sql")
        var rez: Int=0
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                for (itm in itms){
                    if ((itm as BaseItem).id < 0) continue //обход для новых
                    if (itme::class != itm::class) continue //обход по несовпадению типов
                    if (itm.status.and(BaseItem.UPDATE) == 0) continue //обход для
                    getObjModifi(itm,stmt)
                    stmt.addBatch()
                }
                rez = stmt.executeBatch().sum()
            }
            connect.commit()
        } catch (e: SQLException) {
//            ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
            connect.rollback()  //откат транзакции
//            return -2
            return ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rez
    }//update
    /**
     * Изменение элемента в базе с автоматическим заполнением полей
     * автора и даты модификации. Остальные элементы переписываются,
     * кроме идентификатора проекта, идентификатора внутри проекта и даты создания.
     */
    fun update(itm: LinkDBase): Int {
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val sql =  itm.paramDAO().modifiSql
//        println(">>>update $sql")
        var rez: Int=0
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                getObjModifi(itm,stmt)
                rez=stmt.executeUpdate()
            }
            connect.commit()
        } catch (e: SQLException) {
//            ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
            connect.rollback()  //откат транзакции
//            return -2
            return ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rez
    }//update
    /**
     * Старая версия изменения одного элемента на основе fun getObject
     * (чистое копирование параметров элемента в базу по идентификатору)
     */
//    fun updateQ(itm: LinkDBase): Int {
//        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
//        val sql =  itm.paramDAO().updateSql
//        val i = itm.paramDAO().countCol+1
//        println(">>>update $i: $sql")
//        var rez: Int=0
//        try {
//            connect.setAutoCommit(false) // Отключаем автокоммит
//            connect.prepareStatement(sql).use { stmt ->
//                getObject(itm,stmt)
//                stmt.setLong(i,itm.id())
//                rez=stmt.executeUpdate()
//            }
//            connect.commit()
//        } catch (e: SQLException) {
//            ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
//            connect.rollback()  //откат транзакции
//            return -2
//        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
//        return rez
//    }//update
    /**
     * Добавление элемента в базу с автоматическим заполнением полей
     * автора, даты создания и модификации. (Идентификатор генерируется базой)
     */
    fun insert(itm: LinkDBase): Int {
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val sql =  itm.paramDAO().insertSql
//        println("=>>> ${sql}")
        var rowsCount: Int = -1
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                rowsCount = getObjCreat(itm,stmt).executeUpdate()
            }
            connect.commit()
        } catch (e: SQLException) {
//            ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
//            return -2
            return ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rowsCount
    }
    /**
     * Старая версия добавления одного элемента на основе fun getObject
     * (чистое копирование элемента в базу, кроме идентификатора)
     */
//    fun insertQ(itm: LinkDBase): Int {
//        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
//        val sql =  itm.paramDAO().insertSql
////        println("=>>> ${sql}")
//        var rowsCount: Int = -1
//        try {
//            connect.setAutoCommit(false) // Отключаем автокоммит
//            connect.prepareStatement(sql).use { stmt ->
//                    rowsCount = getObject(itm,stmt).executeUpdate()
//                }
//            connect.commit()
//        } catch (e: SQLException) { return ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
//        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
//        return rowsCount
//    }
    /**
     * Добавление списка элементов в базу с автоматическим заполнением полей
     * автора, даты создания и модификации. (Идентификатор генерируется базой)
     */
    fun insert(itms: MutableList<LinkDBase>): Int{
        if (itms.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val sql = itms.first().paramDAO().insertSql
        var rowsCount: Int = -1
//        println("=>>> ${sql}")
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                    for (itm in itms) getObjCreat(itm,stmt).addBatch()
                    rowsCount = stmt.executeBatch().sum()
                }
            connect.commit()
        } catch (e: SQLException) {
            ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
            connect.rollback()  //откат транзакции
            return -2
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex)
        } finally {
//            if (close){connect.close(); println("Conect CLOSE")}
        }
        return rowsCount
    }//insert

    /**
     * Сохранение в базе только вновь созданных элементов из общего списка.
     * Проверяю по отрицательному идентификатору
     */
    fun insertLst(itms: MutableList<LinkDBase>): Int{
        if (itms.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val firstItm=itms.first()
        val sql = itms.first().paramDAO().insertSql
        var rowsCount: Int = -1
//        println("=>>> ${sql}")
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                for (itm in itms) {
                    if ((itm as BaseItem).id >= 0) continue //обход для существующих
                    if (firstItm::class != itm::class) continue //обход по несовпадению типов
                    getObjCreat(itm, stmt).addBatch()
                }
                rowsCount = stmt.executeBatch().sum()
            }
            connect.commit()
        } catch (e: SQLException) {
            connect.rollback()  //откат транзакции
            ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rowsCount
    }//insert
    /**
     * Чтение содержимого таблицы
     */

    /**
     * Чтение таблицы данных.
     * Исходные данные: массив элементов содержащий один элемент по которому определяется класс
     * Результат: количество считанных объектов или отрицательный код ошибки
     */

    fun read(itms: MutableList<LinkDBase>, nameWh: String, idWh: Int, limit: Int=-1, offset: Int=-1): Int{
        if (nameWh.isEmpty() or ( idWh <0 )) return ErrorPrnt.SQL_WHEN_ISNOT.prn()
        if (itms.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        val itm = itms.first()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val ss= if (limit > 0) when(typeBase){
            0-> "ORDER BY id LIMIT $limit OFFSET $offset"
            else -> "ORDER BY id OFFSET $offset ROWS FETCH NEXT $limit ROWS ONLY"
        } else ""
        val prm = itm.paramDAO()
        itms.clear()
        connect.createStatement().executeQuery(
            "SELECT * FROM ${prm.tabName} WHERE $nameWh = $idWh $ss")
            .use { rs-> while (rs.next()) itms.add( setObject(itm, rs))}
        return itms.size
    }//readTable-------------------------------------------------------

    fun read(itms: MutableList<LinkDBase>, limit: Int=-1, offset: Int=-1): Int{
        if (itms.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        val itm = itms.first()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val where = itm.whereSql()
        val ss=itm.orderSql() + if (limit > 0) when(typeBase){
            0-> "LIMIT $limit OFFSET $offset"
            else -> "OFFSET $offset ROWS FETCH NEXT $limit ROWS ONLY"
        } else ""
        val prm = itm.paramDAO()
        itms.clear()
        connect.createStatement().executeQuery(
            "SELECT * FROM ${prm.tabName} $where $ss")
            .use { rs-> while (rs.next()) itms.add( setObject(itm, rs))}
        return itms.size
    }//readTable-------------------------------------------------------

    fun read(itm: LinkDBase, limit: Int=-1, offset: Int=-1):List<LinkDBase>{
        val lst = mutableListOf<LinkDBase>()
        if (connect.isClosed){ ErrorPrnt.CONNECT_CLOSE; return lst }
        val where = itm.whereSql()
        val ss=itm.orderSql() + if (limit > 0) when(typeBase){
            0-> "LIMIT $limit OFFSET $offset"
            else -> "OFFSET $offset ROWS FETCH NEXT $limit ROWS ONLY"
        } else ""
        val prm = itm.paramDAO()
        connect.createStatement().executeQuery(
            "SELECT * FROM ${prm.tabName} $where $ss")
            .use { rs-> while (rs.next()) lst.add( setObject(itm, rs))}
        return lst
    }

}//class ConnectSecDBase ==============================================

/**
 * Вспомогательная функция для чтения данных из базы
 * вызывается из: read lin 455
 */
private fun setObject(itmb: LinkDBase, resultSet: ResultSet):LinkDBase{
    val itm = itmb.newItm()  //создание нового элемента
    val prm = itm.paramDAO()
    for (i in 0 until prm.lst.size){
        when(prm.lst[i].type){
            TypeColumnDbase.INT->   itm.set(i, resultSet.getInt(i+1))
            TypeColumnDbase.TINYINT-> itm.set(i,resultSet.getByte(i+1))
            TypeColumnDbase.BIGINT-> itm.set(i,resultSet.getLong(i+1))
            TypeColumnDbase.FLOAT-> itm.set(i,resultSet.getFloat(i+1))
            TypeColumnDbase.REAL->  itm.set(i,resultSet.getFloat(i+1))
            TypeColumnDbase.DOUBLE-> itm.set(i,resultSet.getDouble(i+1))
            TypeColumnDbase.VARCHAR->itm.set(i,resultSet.getString(i+1))
            TypeColumnDbase.CHAR->itm.set(i,resultSet.getString(i+1))
            else -> {}
        }//when
    }//for
    return itm
}//setObject
/**
 * Вспомогательная функция для чтения данных из базы
 * вызывается из: save lin 394
 */
private fun getObject(itm: LinkDBase, stmt: PreparedStatement):PreparedStatement{
    var i=0
    val prm = itm.paramDAO()
    for (e in prm.lst){
        if (e.identity) continue //isId блокирует для UPDATE
        i++
        if (i > prm.countCol) break
//        println(">>${i}: ${prm.lst[i].type.name} ${itm.get(i)}")
        when(prm.lst[i].type){
            TypeColumnDbase.INT-> stmt.setInt(i,itm.get(i) as Int)
            TypeColumnDbase.TINYINT-> stmt.setByte(i,itm.get(i) as Byte)
            TypeColumnDbase.BIGINT-> stmt.setLong(i,itm.get(i) as Long)
            TypeColumnDbase.FLOAT-> stmt.setFloat(i,itm.get(i) as Float)
            TypeColumnDbase.REAL-> stmt.setFloat(i,itm.get(i) as Float)
            TypeColumnDbase.DOUBLE-> stmt.setDouble(i,itm.get(i) as Double)
            TypeColumnDbase.VARCHAR->stmt.setString(i,itm.get(i) as String)
            TypeColumnDbase.CHAR->stmt.setString(i,itm.get(i) as String)
            else -> {}
        }//when
    }//for columns
    return stmt
}

/**
 * Взамен getObject с привязкой к структуре и функционалу abstract class BaseItem
 * Вызывается из fun insert(itm: LinkDBase) стр 358
 */
private fun getObjCreat(itm: LinkDBase, stmt: PreparedStatement):PreparedStatement{
    val data =secondsNowInt()
    val obj = itm as BaseItem
    stmt.setInt(1,obj.idPrj)
    stmt.setInt(2,obj.idInPr)
    stmt.setInt(3,(obj.status) and( BaseItem.MODIFIED-1))
    stmt.setInt(4,data)
    stmt.setInt(5,data)
    stmt.setInt(6,idAuthor)
    stmt.setInt(7,obj.orderI)
    for (j in BaseItem.beg until itm.paramDAO().lst.size){
        val x = itm.get(j)
        when(x){
            is String -> stmt.setString(j,x)
            is Int -> stmt.setInt(j,x)
//            is Byte -> stmt.setByte(j,x)
//            is Long -> stmt.setLong(j,x)
//            is Short -> stmt.setShort(j,x)
//            is Double -> stmt.setDouble(j,x)
//            is Float -> stmt.setFloat(j,x)
//            is Boolean -> stmt.setBoolean(j,x)
        }//when
    }//for
    return stmt
}//getObjCreat

private fun getObjModifi(itm: LinkDBase, stmt: PreparedStatement):PreparedStatement{
//    val data =secondsNowInt()
    val obj = itm as BaseItem
    stmt.setInt(1,(obj.status) and( BaseItem.MODIFIED-1))
    stmt.setInt(2,secondsNowInt())
    stmt.setInt(3,idAuthor)
    stmt.setInt(4,obj.orderI)
    var i=5
    val prm = itm.paramDAO()
    for (j in BaseItem.beg until prm.lst.size){
        val x = itm.get(j)
        when(x){
            is String -> stmt.setString(i,x)
            is Int -> stmt.setInt(i,x)
//            is Byte -> stmt.setByte(i,x)
//            is Long -> stmt.setLong(i,x)
//            is Short -> stmt.setShort(i,x)
//            is Double -> stmt.setDouble(i,x)
//            is Float -> stmt.setFloat(i,x)
//            is Boolean -> stmt.setBoolean(i,x)
        }//when
        i++
    }//for
    stmt.setLong(i,obj.get(0) as Long)
    return stmt
}//getObjCreat
/**
 *
 */
private fun getModifiStatus(itm: LinkDBase, stmt: PreparedStatement):PreparedStatement{
//    val data =secondsNowInt()
    val obj = itm as BaseItem
    stmt.setInt(1,(obj.status) and( BaseItem.MODIFIED-1))
    stmt.setInt(2,secondsNowInt())
    stmt.setInt(3,idAuthor)
    stmt.setInt(4,obj.orderI)
    stmt.setLong(5,obj.get(0) as Long)
    return stmt
}//getObjCreat
//--------------------------------------------------
fun getRecordsByIds(connection: Connection, ids: List<Long>): List<Map<String, Any>> {
    val sql = "SELECT id, name, email FROM users WHERE id IN (${ids.joinToString(",") { "?" }})"

    return try {
        connection.use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                ids.forEachIndexed { index, id ->
                    stmt.setLong(index + 1, id)
                }

                stmt.executeQuery().use { rs ->
                    val records = mutableListOf<Map<String, Any>>()
                    while (rs.next()) {
//                        records plusAssign mapOf(
//                            "id" to rs.getLong("id"),
//                            "name" to rs.getString("name"),
//                            "email" to rs.getString("email")
//                        )
                    }
                    records
                }
            }
        }
    } catch (e: SQLException) {
        // Логирование с контекстом
        println("SQL error: ${e.message}")
        e.printStackTrace()

        // Здесь можно выбросить своё доменное исключение или вернуть пустой список
        emptyList()
    }
}//getRecordsByIds

/**
 * Функциональный стиль: runCatching
 * Если вы предпочитаете функциональный стиль и хотите получить
 * Result<List<...>, SQLException>:
 */
/*
Использование:
getRecordsByIdsResult(conn, ids)
    .onSuccess { records -> /* обработка */ }
    .onFailure { e: SQLException -> /* обработка ошибки */ }
    Exzample:
fun test(){
    val ids = listOf(2,3,4,33)
    val x= ConnectSecDBase()
    getRecordsByIdsResult(x.connect, ids) .onSuccess { records -> println(records) }
}
*/
fun getRecordsByIdsResult(connection: Connection, ids: List<Int>): Result<List<Map<String, Any>>> {
    return runCatching {
        val sql = "SELECT id, objToString, typeError FROM CellError WHERE id IN (${ids.joinToString(",") { "?" }})"
        println("=>$sql")
        connection.use { conn ->
            conn.prepareStatement(sql).use { stmt ->
                ids.forEachIndexed { i, id -> stmt.setInt(i + 1, id) }
                stmt.executeQuery().use { rs ->
                    buildList {
                        while (rs.next()) {
//                            MutableList.add(
//                                mapOf(
//                                    "id" to rs.getInt("id"),
//                                    "objToString" to rs.getString("objToString"),
//                                    "typeError" to rs.getInt("typeError")
//                                )
//                            )
                        }
                    }
                }
            }
        }
    }
}//getRecordsByIdsResult

