package ms67i.dao

import ms67i.dao_entity.BaseItem
import ms67i.dao_entity.CompanionObjects
import ms67i.dao_entity.ErrorPrnt
import ms67i.dao_entity.LinkDBase
import ms67i.utilits.secondsNowInt
import java.sql.*
import java.io.FileInputStream
import java.io.IOException
import java.util.*
import kotlin.collections.first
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
            0->Class.forName("org.postgresql.Driver").getDeclaredConstructor().newInstance()
            else -> Class.forName("net.sourceforge.jtds.jdbc.Driver").getDeclaredConstructor().newInstance()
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
            val meta = connect.metaData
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
            println("Conect CLOSE/ tables: $i")
        }
    }//prnTableList
    /**
     * Контроль таблиц при инициализации проекта.
     * Если таблица есть, то считываю данные и возвращаю количество считанных сток,
     * Если нет, то создаю пустую таблицу и возвращаю 0.
     * Если формат таблицы не соответствует, то возвращаю -3
     * Если коннект потерян, то -4
     * Если первый объект не инициализирован, то -3
     */
    fun testTableAndCreateRead(itm: CompanionObjects, readDb: Boolean=true): Int {
        return when(isTable(itm.parametrDAO)){
            ErrorPrnt.NORMAL.cod()->if (readDb) reLoadLstClass(listOf(itm)) else 0
            ErrorPrnt.TABLE_NOT_FOUND.cod()->createTable(itm)
            else -> ErrorPrnt.ERRORQ.cod()
        }
    }
    /**
     * Очистка содержимого таблицы
     */
    fun clearTable(itm: CompanionObjects):Int {
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.prn()
        return executeModifi("DELETE FROM ${itm.parametrDAO.tabName}")
    }

    private fun executeModifi(sql: String): Int{
        var rez=0
        return try {
            connect.createStatement().use { q -> rez=q.executeUpdate(sql) }
            rez
        } catch (e: SQLException) { ErrorPrnt.SQL_EXSEPTION.prn(e.message.toString(),sql)
        } catch (ex: Exception) { ErrorPrnt.EXCEPTOIN.prn(ex.message.toString()) }
    }//executeModifi
    /**
     * Удаление таблицы из базы данных
     * Параметр: имя таблицы
     * Результат:
     */
    fun deleteTable(name:String):Int {
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.prn()
        val sql = "DROP TABLE $name"
        return executeModifi(sql)
    }//deleteTable
    /**
     * Создание таблицы базы данных
     * Параметр: имя таблицы, строка параметров полей.
     * Результат: ИСТИНА, если нормально создалась
     */
    fun createTable(itm: CompanionObjects): Int{
        if ( itm.parametrDAO.tabName.isEmpty()) return ErrorPrnt.TABL_NAME_ISEMPTY.prn()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.prn()
        //проверяем дальше соответствие полей
        val sql = itm.parametrDAO.sQLcreateTabl(typeBase)
        val statement: Statement = connect.createStatement()
        try {
            val rowsCount: Int = statement.executeUpdate(sql)
            println("Create Table:${itm.parametrDAO.tabName} =$rowsCount")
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
        var meta: DatabaseMetaData?
        if (paramTable.tabName.isEmpty()) {
            return ErrorPrnt.TABL_NAME_ISEMPTY.prn() }
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        try {
            meta = connect.metaData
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
                if (!rez) println("\tPrimary Key Column: $primaryKeyColumn NOT found")
            }
            return if (rez) ErrorPrnt.NORMAL.cod() else ErrorPrnt.STRUCTURE_TABLE_ERROR.prn("primaryKey")
        } catch (e: SQLException) { throw kotlin.RuntimeException(e) }
    } //isTable

    fun modifyStatus(itmN: CompanionObjects): Int {
        if (itmN.lst.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
//        val itme=itms.first()
        val sql =  itmN.parametrDAO.chageStatus
        var rez =0
        try {
            connect.autoCommit = false // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                for (itm in itmN.lst){
                    if ((itm as BaseItem).id < 0) continue //обход для новых
                    if (itmN.newLinkBase::class != itm::class) continue //обход по несовпадению типов
                    if (itm.status.and(BaseItem.MODIFIED) == 0) continue //обход для
                    getModifiStatus(itm,stmt)
                    stmt.addBatch()
                }
                rez = stmt.executeBatch().sum()
            }
            connect.commit()
            for (itm in itmN.lst) //сбрасываю флаг, если запись прошла без сбоев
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
    fun update(itmN: CompanionObjects): Int {
        if (itmN.lst.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val sql =  itmN.parametrDAO.updateSql
        var rez =0
        try {
            connect.autoCommit = false // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                for (itm in itmN.lst){
                    if ((itm as BaseItem).id < 0) continue //обход для новых
                    if (itmN.newLinkBase::class != itm::class) continue //обход по несовпадению типов
                    if (itm.status.and(BaseItem.UPDATE) == 0) continue //обход если не установлен флаг
                    println("Update: ${itm.id} \t${itm.idInPr} ")
                    getObjUpdate(itm,stmt)
                    stmt.addBatch()
                }
                rez = stmt.executeBatch().sum()
            }
            connect.commit()
            for (itm in itmN.lst) //сбрасываю флаг, если запись прошла без сбоев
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
        var rez =0
        try {
            connect.autoCommit = false // Отключаем автокоммит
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
            connect.autoCommit = false // Отключаем автокоммит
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
            connect.autoCommit = false // Отключаем автокоммит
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

    fun insert(itmN: CompanionObjects): Int{
        if (itmN.lst.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.cod()
        val sql = itmN.parametrDAO.insertSql
        var rowsCount: Int = -1
        try {
            connect.autoCommit = false // Отключаем автокоммит
            connect.prepareStatement(sql).use { stmt ->
                for (itm in itmN.lst) {
                    if ((itm as BaseItem).id >= 0) continue //обход для существующих
                    if (itmN.newLinkBase::class != itm::class) continue //обход по несовпадению типов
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
    fun deleteRecord(itmN: CompanionObjects): Int{
        if (itmN.lst.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY.prn()
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.prn()
        var rez=0
        try {
            connect.autoCommit = false // Отключаем автокоммит
            connect.createStatement().use { q ->
                for (itm in itmN.lst) {
                    if ((itm as BaseItem).id < 0) continue //обход для НЕ существующих
                    if (itmN.newLinkBase::class != itm::class) continue //обход по несовпадению типов
                    if (itm.status < BaseItem.DELETE) continue //обход если НЕ установлен флаг
                    val sql = "DELETE FROM ${itmN.parametrDAO.tabName} ${itmN.whereSqlId(itm.id)}"
                    println("\nDELETE: $sql")
                    q.addBatch(sql)
                    if (itm.idPrj==0) itmN.lastIndexGlobal.coerceAtMost(itm.idInPr)
                    else itmN.lastIndexProject.coerceAtMost(itm.idInPr)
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
    fun deleteRecord(itm: CompanionObjects, id: Long, nameWh: String="", idWh: Int=-1): Int{
        if (connect.isClosed) return ErrorPrnt.CONNECT_CLOSE.prn()
        val sql = if (nameWh.isEmpty()) {
            if (itm.whereSqlId(id).isEmpty()) return ErrorPrnt.SQL_WHEN_ISNOT.prn()
            "DELETE FROM ${itm.parametrDAO.tabName} ${itm.whereSqlId(id)}"
        } else
            "DELETE FROM ${itm.parametrDAO.tabName} WHERE $nameWh = $idWh"
        return executeModifi(sql)
    }//deleteRecord
    /**
     * Чтение содержимого таблицы данных.
     * Исходные данные: массив элементов содержащий один элемент по которому определяется класс
     * Результат: количество считанных объектов или отрицательный код ошибки
     */
    fun reLoadLstClass(lsts: List<CompanionObjects>, idPrjN: Int=-1): Int{
        var i=0
        for (obj in lsts){
            val idPrj = if (obj.lst.isNotEmpty() && idPrjN<0){
                val a = obj.lst.first().idPrj
                val b =obj.lst.last().idPrj
                maxOf(a,b)
            } else idPrjN
            obj.lst.clear()
            obj.lst.addAll(read(obj,0))
            if (idPrj>0) obj.lst.addAll(read(obj,idPrj))
            obj.isReadLst=true
            i+=obj.lst.size
            println("@\tReads=${obj.lst.size}")
        }//for lsts
        return i
    }//reLoadLst--------------------------------------------

    fun read(itm: CompanionObjects, idPrj:Int=-1, limit: Int=-1, offset: Int=-1):MutableList<LinkDBase>{
        val lst = mutableListOf<LinkDBase>()
        if (connect.isClosed){ ErrorPrnt.CONNECT_CLOSE; return lst }
        val where = if(idPrj<0) "" else itm.whereSqlPrj(idPrj)
        val orderLimit=itm.orderSql + if (limit > 1) when(typeBase){
            0-> "LIMIT $limit OFFSET $offset"
            else -> "OFFSET $offset ROWS FETCH NEXT $limit ROWS ONLY"
        } else ""
        val prm = itm.parametrDAO

        connect.createStatement().executeQuery(
            "SELECT * FROM ${prm.tabName} $where $orderLimit")
            .use { rs-> while (rs.next()) lst.add( setObject(itm, rs))}
        println("SQL READ (${lst.size}): SELECT * FROM ${prm.tabName} $where $orderLimit ")
        return lst
    }
}//class ConnectSecDBase ==============================================

private fun setObject(itmb: CompanionObjects, resultSet: ResultSet):LinkDBase{
    val itm = itmb.newLinkBase  //создание нового элемента
    val prm = itmb.parametrDAO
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
    for (j in BaseItem.BEG until itm.paramDAO().lst.size){
        when(val x = itm.get(j)){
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
    for (j in BaseItem.BEG until prm.lst.size){
        when(val x = itm.get(j)){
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
    val obj = itm as BaseItem
    stmt.setInt(1,(obj.status) and( BaseItem.MODIFIED-1))
    stmt.setInt(2,secondsNowInt())
    stmt.setInt(3,idAuthor)
    stmt.setInt(4,obj.orderI)
    stmt.setLong(5,obj.get(0) as Long)
    return stmt
}//getObjCreat

