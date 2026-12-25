package ms67i.DAO

import ms67i.DAOentity.BaseItem
import ms67i.DAOentity.ErrorPrnt
import ms67i.DAOentity.LinkDBase
import ms67i.utilits.secondsNowInt
import java.sql.*
import java.io.FileInputStream
import java.io.IOException
import java.util.*
import kotlin.collections.first
import kotlin.collections.forEachIndexed
import kotlin.collections.joinToString
import kotlin.collections.sum
import kotlin.io.use
import kotlin.ranges.until
import kotlin.system.exitProcess
import kotlin.text.equals
import kotlin.text.isEmpty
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

    /**
     * Результат: при создании таблицы возвращается ErrorPrnt.NORMAL.cod()
     */
//    fun testTableAndCreate(itm: LinkDBase): Int{
//        val x = isTable(itm.paramDAO())
//        return if(x==ErrorPrnt.TABLE_NOT_FOUND.cod())
//            createTable(itm.paramDAO()) else x
//    }
    /**
     * Контроль таблиц при инициализации проекта.
     * Если таблица есть, то считываю данные и возвращаю количество считанных сток,
     * Если нет, то создаю пустую таблицу и возвращаю 0.
     * Если формат таблицы не соответствует, то возвращаю -3
     * Если коннект потерян, то -4
     * Если первый объект не инициализирован, то -3
     */
    fun testTableAndCreateRead(lst: MutableList<LinkDBase>, readDb: Boolean=true): Int {
        val z = when(isTable(lst.first().paramDAO())){
            ErrorPrnt.NORMAL.cod()->if (readDb) read(lst) else 0
            ErrorPrnt.TABLE_NOT_FOUND.cod()->createTable(lst.first().paramDAO())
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
//        val sql = "DELETE TABLE ${itm.paramDAO().tabName}"
        val sql = "DELETE FROM ${itm.paramDAO().tabName}"

        try {
            connect.createStatement().use { q -> rez=q.executeUpdate(sql) }
//            connect.createStatement().executeUpdate(sql)
        } catch (e: SQLException) { return ErrorPrnt.SQL_EXSEPTION.prn(e,sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rez
    }//clearTable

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
        if (itms.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val itme=itms.first()
        val sql =  itme.paramDAO().chageStatus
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
            for (itm in itms) //сбрасываю флаг, если запись прошла без сбоев
                if ((itm as BaseItem).status.and(BaseItem.MODIFIED) != 0)
                    itm.status-=BaseItem.MODIFIED
        } catch (e: SQLException) {
            connect.rollback()  //откат транзакции
            return ErrorPrnt.SQL_EXSEPTION.prn(e.message.toString(),sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rez
    }

    /**
     * Изменение списка элементов в базе с автоматическим заполнением полей
     * автора и даты модификации. Остальные элементы переписываются,
     * кроме идентификатора проекта, идентификатора внутри проекта и даты создания.
     */
    fun updateAll(itms: MutableList<LinkDBase>): Int {
        if (itms.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val itme=itms.first()
        val sql =  itme.paramDAO().updateSql
        var rez: Int=0
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                for (itm in itms){
                    getObjUpdate(itm,stmt)
                    stmt.addBatch()
                }
                rez = stmt.executeBatch().sum()
            }
            connect.commit()
        } catch (e: SQLException) {
            connect.rollback()  //откат транзакции
            return ErrorPrnt.SQL_EXSEPTION.prn(e.message.toString(),sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rez
    }//update

    fun update(itms: MutableList<LinkDBase>): Int {
        if (itms.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val itme=itms.first()
        val sql =  itme.paramDAO().updateSql
        var rez: Int=0
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                for (itm in itms){
                    if ((itm as BaseItem).id < 0) continue //обход для новых
                    if (itme::class != itm::class) continue //обход по несовпадению типов
                    if (itm.status.and(BaseItem.UPDATE) == 0) continue //обход если не установлен флаг
                    println("Update: ${itm.id} \t${itm.idInPr} ")
                    getObjUpdate(itm,stmt)
                    stmt.addBatch()
                }
                rez = stmt.executeBatch().sum()
            }
            connect.commit()
            for (itm in itms) //сбрасываю флаг, если запись прошла без сбоев
                if ((itm as BaseItem).status>=BaseItem.UPDATE)
                    itm.status=itm.status.and((BaseItem.UPDATE+BaseItem.MODIFIED).inv())
        } catch (e: SQLException) {
            connect.rollback()  //откат транзакции
            return ErrorPrnt.SQL_EXSEPTION.prn(e.message.toString(),sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rez
    }//update
    /**
     * Изменение элемента в базе с автоматическим заполнением полей
     * автора и даты модификации. Остальные элементы переписываются,
     * кроме идентификатора проекта, идентификатора внутри проекта и даты создания.
     */
    fun updateAll(itm: LinkDBase): Int {
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val sql =  itm.paramDAO().modifiSql
        var rez: Int=0
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                getObjUpdate(itm,stmt)
                rez=stmt.executeUpdate()
            }
            connect.commit()
        } catch (e: SQLException) {
            connect.rollback()  //откат транзакции
            return ErrorPrnt.SQL_EXSEPTION.prn(e.message.toString(),sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rez
    }//update

    /**
     * Добавление элемента в базу с автоматическим заполнением полей
     * автора, даты создания и модификации. (Идентификатор генерируется базой)
     */
    fun insert(itm: LinkDBase): Int {
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val sql =  itm.paramDAO().insertSql
        var rowsCount: Int = -1
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                rowsCount = getObjCreat(itm,stmt).executeUpdate()
            }
            connect.commit()
        } catch (e: SQLException) {
            connect.rollback()  //откат транзакции
            return ErrorPrnt.SQL_EXSEPTION.prn(e.message.toString(),sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rowsCount
    }
    /**
     * Добавление только вновь созданных элементов из общего списка элементов
     * в базу с автоматическим заполнением полей
     * автора, даты создания и модификации. (Идентификатор генерируется базой)
     */
    fun insert(itms: MutableList<LinkDBase>): Int{
        if (itms.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val firstItm=itms.first()
        val sql = itms.first().paramDAO().insertSql
        var rowsCount: Int = -1
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                for (itm in itms) {
                    if ((itm as BaseItem).id >= 0) continue //обход для существующих
                    if (firstItm::class != itm::class) continue //обход по несовпадению типов
                    if (itm.status >= BaseItem.DELETE) continue //обход если установлен флаг
                    getObjCreat(itm, stmt).addBatch()
                }
                rowsCount = stmt.executeBatch().sum()
            }
            connect.commit()
        } catch (e: SQLException) {
            connect.rollback()  //откат транзакции
            ErrorPrnt.SQL_EXSEPTION.prn(e.message.toString(),sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex) }
        return rowsCount
    }//insert
    /**
     * Удаление записей
     */
    fun deleteRecord(itms: MutableList<LinkDBase>): Int{
        if (itms.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.prn()
        val itmf=itms.first()
        if (itmf.whereSql(true).isEmpty()) return ErrorPrnt.SQL_WHEN_ISNOT.prn()
        var rez=0
        try {
            connect.setAutoCommit(false) // Отключаем автокоммит
            connect.createStatement().use { q ->
                for (itm in itms) {
                    if ((itm as BaseItem).id < 0) continue //обход для существующих
                    if (itmf::class != itm::class) continue //обход по несовпадению типов
                    if (itm.status < BaseItem.DELETE) continue //обход если установлен флаг
                    val sql = "DELETE FROM ${itm.paramDAO().tabName} ${itm.whereSql(true)}"
                    println("\nDELETE: $sql")
                    q.addBatch(sql)
                }
                rez = q.executeBatch().sum()
            }
            connect.commit()
        } catch (e: SQLException) { return ErrorPrnt.SQL_EXSEPTION.prn(e.message.toString())
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex.message.toString()) }
        return rez
    }//deleteRecord
    /**
     * Удаление записей
     */
    fun deleteRecord(itm: LinkDBase, nameWh: String="", idWh: Int=-1): Int{
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.prn()
        var rez=0
        val sql = if (nameWh.isEmpty()) {
            if (itm.whereSql(true).isEmpty()) return ErrorPrnt.SQL_WHEN_ISNOT.prn()
            "DELETE FROM ${itm.paramDAO().tabName} ${itm.whereSql(true)}"
        } else
            "DELETE FROM ${itm.paramDAO().tabName} WHERE ${nameWh} = ${idWh}"
        try {
            connect.use { connection -> rez=connection.createStatement().executeUpdate(sql) }
        } catch (e: SQLException) { return ErrorPrnt.SQL_EXSEPTION.prn(e.message.toString(),sql)
        } catch (ex: Exception) { return ErrorPrnt.EXCEPTOIN.prn(ex.message.toString()) }
        return rez
    }//deleteRecord
    /**
     * Чтение содержимого таблицы данных.
     * Исходные данные: массив элементов содержащий один элемент по которому определяется класс
     * Результат: количество считанных объектов или отрицательный код ошибки
     */
    fun read(itms: MutableList<LinkDBase>, limit: Int=-1, offset: Int=-1): Int{
        if (itms.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        if (connect.isClosed){ return ErrorPrnt.CONNECT_CLOSE.prn()}
        val itm = itms.first()
        itms.clear()
        val x= read(itm, limit, offset)
        println("Read clear <${itm::class.simpleName}> size: ${x.size}")
        itms.addAll(x)
        return itms.size
    }//readTable-------------------------------------------------------

    fun read(itm: LinkDBase, limit: Int=-1, offset: Int=-1):MutableList<LinkDBase>{
        val lst = mutableListOf<LinkDBase>()
        if (connect.isClosed){ ErrorPrnt.CONNECT_CLOSE; return lst }
        val where = itm.whereSql(limit==1)
        val orderLimit=itm.orderSql() + if (limit > 1) when(typeBase){
            0-> "LIMIT $limit OFFSET $offset"
            else -> "OFFSET $offset ROWS FETCH NEXT $limit ROWS ONLY"
        } else ""
        val prm = itm.paramDAO()
        println("SQL READ: SELECT * FROM ${prm.tabName} $where $orderLimit")
        connect.createStatement().executeQuery(
            "SELECT * FROM ${prm.tabName} $where $orderLimit")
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
            is Long -> stmt.setLong(j,x)
//            is Short -> stmt.setShort(j,x)
            is Double -> stmt.setDouble(j,x)
//            is Float -> stmt.setFloat(j,x)
//            is Boolean -> stmt.setBoolean(j,x)
        }//when
    }//for
    return stmt
}//getObjCreat

private fun getObjUpdate(itm: LinkDBase, stmt: PreparedStatement):PreparedStatement{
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
            is String -> { stmt.setString(i, x) }
            is Int -> { stmt.setInt(i, x) }
//            is Byte -> stmt.setByte(i,x)
            is Long -> { stmt.setLong(i, x) }
//            is Short -> stmt.setShort(i,x)
            is Double -> { stmt.setDouble(i, x) }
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

