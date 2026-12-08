package ms67i.DAO

import ms67i.DAOentity.AuthorDb
import ms67i.DAOentity.BaseItem
import ms67i.DAOentity.EdgeDb
import ms67i.DAOentity.LinkDBase
import ms67i.DAOentity.ProjectDb
import ms67i.Graph.entityGr.ProdjectR
import ms67i.Graph.entityPubl.TaskDescript
import ms67i.Primavera.ConstraintTypEnm
import ms67i.Primavera.StatusEnm
import ms67i.Primavera.TskTypEnm
import ms67i.utilits.nowData

/**
 * Инициализация приложения:
 * 1) Проверка наличия таблиц Пользователей (AuthorDbSim) в базе данных,
 * проверка пользователя и запоминание его идентификатора
 * Параметр: не системное имя пользователя
 * 2) Проверка таблицы (ProjectDbSim) проектов, чтение и поиск свободного идентификатора
 * 3) Проверка таблицы дуг (EdgeDbSim)
 * 4) Проверка таблицы узлов (KnotDbSim)
 * 5) Проверка таблицы описания (TitleDbSim)
 */
fun inizializSesion(test: String=""): ConnectSecDBase {
    idAuthor=0
    val user = if (test.isEmpty()) System.getProperty("user.name") else test
    val conn = ConnectSecDBase()
    //Проверка наличия таблиц Пользователей
    val x = AuthorDb()
    val lst: MutableList<LinkDBase> = mutableListOf(x)
    val istab= conn.isTable(x.parametrDAO)
    var isAutor=true
    if (istab==0){  //не коорректная структура таблицы
        println("Error structure table <Author> in to base ")
        return conn
    }
    if (istab<0) { //таблицы не существует
        println("--- Create first User ---")
        conn.createTable(x.parametrDAO, false)
    } else {    //таблица существует и соответствует
        val y =conn.read(lst)
        for (itm in lst){
            val x = itm as AuthorDb
            if (x.name.equals(user,false)) {
                idAuthor= x.author
                isAutor=false
                break
            }
            idAuthor = if (itm.author>idAuthor) itm.author+1 else idAuthor
        }
    }
    if (isAutor) {
        x.idPrj = 0
        x.idInPr = 0
        x.status = StatusEnm.ACTIV.ordinal
        x.create = nowDate
        x.modifi = nowDate
        x.author = idAuthor
        x.orderI = 0
        x.name = user
        x.descript = "local"
        val y = conn.insert(x)
        if (y != 1) println("Error insert Author to base ($y)")
    }
    println("=== idAuthor: $idAuthor")
    //Проверка таблицы (ProjectDbSim) проектов
    val p = ProjectDb()
    val lstPrj: MutableList<LinkDBase> = mutableListOf(p)
    val istabPrj= conn.isTable(x.parametrDAO)
//    var isAutor=true
    if (istabPrj==0){  //не коорректная структура таблицы
        println("Error structure table <ProjectDbSim> in to base ")
        return conn
    }
    if (istabPrj<0) { //таблицы не существует
        println("--- Create first User ---")
        conn.createTable(p.parametrDAO, false)
    } else {    //таблица существует и соответствует
        val y =conn.read(lstPrj)
        for (itm in lstPrj){
//            val x = itm as AuthorDb
//            if (x.name.equals(user,false)) {
//                idAuthor= x.author
//                isAutor=false
//                break
//            }
//            idAuthor = if (itm.author>idAuthor) itm.author+1 else idAuthor
        }
    }
    //Проверка таблицы дуг (EdgeDbSim)

    //Проверка таблицы узлов (KnotDbSim)

    //Проверка таблицы описания (TitleDbSim)

    return conn
}//inizializSesion


/**
 * Взаимодействие графа в оперативной памяти с базой данных. Верхний уровень
 * Создан 161026
 */
val nowDate = nowData() //текущая дата в формате числа дней от 1700 года (формат xlsx)
var idAuthor: Int=-1    //идентификатор логина пользователя для записи в базу данных
var idNewProdject = 0
//--------------------------------------------------------
fun findNewLocalId(id: Int): Int{
//    if (dataBaseTableProdject.isEmpty()) return 0
    var i = id - 1
    var b = false
    do {
        i++
        b = false
//        for (e in dataBaseTableProdject) if (e.localId() == i) {
//            b = true; break
//        }
    } while (b)
    return i
}//findLocalId

fun findLocalIdEdge(id: Long): Int{
    var rez=-1
//    for (x in dataBaseTableEdge)
//        if (x.id == id) { rez = x.localId(); break}
    return rez
}//findLocalIdEdge
/**
 * Сохранение нового проекта.
 * Параметр: идентификатор группирующего уровня проекта, куда добавить проект?
 * Где 0- самый верхний уровень.
 * Результат: возвращаю идентификатор созданного проекта
 */
fun ProdjectR.saveNewProdject(idPrj: Int=0): Long{
    //нахожу свободный локальный идентификатор
    idNewProdject=findNewLocalId(idNewProdject)
    //проверяю и при необходимости создаю первую дугу.
//    val idEdgeDb = EdgeDb.find(descr.idProdj,descr.idDescr)
    //создаю дугу для нового проекта
    val EdgeDb= EdgeDb.create(idNewProdject,descr)
    //создаю объект проекта
//    val itm = ProdjectDb(-1, DateTim.nowDataLong,
//        idNewProdject,idPrj,
//        -1, DateTim.nowDataLong,0,0)

    return 0
}//saveNewProdject
/**
 * Сохранение в базе данных созданного или отредактированного проекта
 */
fun ProdjectR.saveProjectToDb(): Boolean{
    return true
}//saveProjectToDb
/**
 * Загрузка в оперативную память проекта из базы данных
 */
fun loadProjectFromDb(idPrj: Int=0): ProdjectR? {


    val descr: TaskDescript=TaskDescript(7,//id
        9,//idTask
        StatusEnm.ACTIV,
        12,//wbsId
        TskTypEnm.Task,
        ConstraintTypEnm.NOT,
        "a0001",//actId
        "test-first")//task
    return ProdjectR(descr = descr)
}//loadProjectFromDb

/**
 * Универсальная функция определения первого свободного идентификатора объекта в списке
 * использует интерфейс IdFieldObj
 */
fun whatIdDb(lst: List<LinkDBase>, id: Int = lst.size): Int {
    var i = id - 1
    var b = false
    do {
        i++
        b = false
        for (e in lst) if ((e as BaseItem).idInPr == i) {
            b = true; break
        }
    } while (b)
    return i
}//isID
