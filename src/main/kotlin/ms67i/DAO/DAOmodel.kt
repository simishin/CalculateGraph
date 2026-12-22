package ms67i.DAO
/**
 * Пакет предназначен для операций с базой данных:
 * 1) Проверка существования таблиц
 * 2) определение идентификатора текущего "автора"
 * 3) сохранение проекта в базу данных (class ProdjectR -> EdgeTask, Knot )
 * 4) извлечение проекта из базы данных
 * 5) нахождение свободных идентификаторов сущностей текущего проекта (fun whatIdDb)
 * 6) хранение опретиной информации: Идентификатор текущего проекта (), идентификатор автора (idAuthor),
 *  количество дней до текущей даты (nowDate) и свободные идентификаторы всех таблиц.
 * 7) хранение списков для оперативного доступа: копия списка проектов class ProjectDb,
 * текущий проект class ProdjectR со списками EdgeTask, Knot и проекты (ProdjectR) для оперативного переключения, интеграции
 */
import ms67i.DAOentity.AuthorDb
import ms67i.DAOentity.BaseItem
import ms67i.DAOentity.EdgeDb
import ms67i.DAOentity.ErrorPrnt
import ms67i.DAOentity.KnotDb
import ms67i.DAOentity.LinkDBase
import ms67i.DAOentity.MirrorProject
import ms67i.DAOentity.ProjectDb
import ms67i.DAOentity.SynchronizationStatus
import ms67i.DAOentity.CalendarDb
import ms67i.Graph.entityGr.EdgeTask
import ms67i.Graph.entityGr.ProdjectR
import ms67i.Graph.entityPubl.TaskDescript
import ms67i.Primavera.ConstraintTypEnm
import ms67i.Primavera.PrimStringToInt.lstTaskDscr
import ms67i.Primavera.StatusEnm
import ms67i.Primavera.TskTypEnm
import ms67i.utilits.nowData

/**
 * Глобальные константы настройки приложения
 */
const val mirrorCountMAX=12 //Кочество зеркал
const val MAXidLength= 32   //Максимальная длинна идентификатора
/**
 * Список известных зеркал
 */
val lstMirror: MutableList<LinkDBase> = mutableListOf(MirrorProject())
val lstProject: MutableList<LinkDBase> = mutableListOf(ProjectDb())
var offcetMirror:Int = 0    //Смещение идентификаторов работ внутри проекта привязанных к зеркалу проекта
/**
 * Взаимодействие графа в оперативной памяти с базой данных. Верхний уровень
 * Создан 161026
 */
val nowDate = nowData() //текущая дата в формате числа дней от 1700 года (формат xlsx)
var idAuthor: Int=-1    //идентификатор логина пользователя для записи в базу данных
var idNewProdject = 0
/**
 * Списки отображения данных базы для оперативной работы
 */
val lstCalendar: MutableList<LinkDBase> = mutableListOf(CalendarDb())

/**
 * Инициализация приложения:
 * 1) Проверка наличия таблиц Пользователей (AuthorDbSim) в базе данных,
 * проверка пользователя и запоминание его идентификатора
 * Параметр: не системное имя пользователя
 * 2) Проверка таблицы (ProjectDbSim) проектов, чтение и поиск свободного идентификатора
 * 3) Проверка таблицы дуг (EdgeDbSim)
 * 4) Проверка таблицы узлов (KnotDbSim)
 * 5) Проверка таблицы описания (TitleDbSim)
 * 6) Проверяем таблицу зеркал (MirrorProjectSim)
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
        conn.createTable(x.parametrDAO)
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
    //если автор не найден, то создаю запись о нем в базе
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
    ErrorPrnt.NORMAL.prn("=== idAuthor: $idAuthor")
    //Проверка таблицы (MirrorProjectSim) зеркал
    val countMirr = conn.testTable(lstMirror)
    ErrorPrnt.NORMAL.prn("countMirr = $countMirr")
    //Проверка таблицы (ProjectDbSim) проектов
    val countPrj = conn.testTable(lstProject)
    ErrorPrnt.NORMAL.prn("countPrj = $countPrj")
    //Проверка таблицы дуг (EdgeDbSim)
    val lstEdge: MutableList<LinkDBase> = mutableListOf(EdgeDb())
    val countEdge = conn.testTable(lstEdge,false)
    ErrorPrnt.NORMAL.prn("countEdge = $countEdge")
    //Проверка таблицы узлов (KnotDbSim)
    val lstKnot: MutableList<LinkDBase> = mutableListOf(KnotDb())
    val countKnot = conn.testTable(lstKnot,false)
    ErrorPrnt.NORMAL.prn("countKnot = $countKnot")
    //Проверка таблицы описания (CalendarDbSim)
    val lstCalnd: MutableList<LinkDBase> = mutableListOf(CalendarDb())
    val countTitl = conn.testTable(lstCalnd,false)
    ErrorPrnt.NORMAL.prn("countCalendar = $countTitl")
    return conn
}//inizializSesion
//----------------Calendar---------------------------
/**
 * Чтение календаря из базы с сохранением в локальном списке.
 * Вначале читаю глобальный (с идентификатором проекта =0),
 * а затем читаю календари проекта.
 * Использую статический список календарей: lstCalendar
 * Должна вызываться перед конвертацией проекта
 */
fun readCalendar(idPrj: Int=0){
    val conn = ConnectSecDBase()
    lstCalendar.clear()
    lstCalendar.addAll(conn.read(CalendarDb(0)))
    if (idPrj>0) lstCalendar.addAll(conn.read(CalendarDb(idPrj)))
//    lstCalendar.add(CalendarDb())
//    conn.read(lstCalendar,"idPrj",0)
//    if (idPrj>0) conn.read(lstCalendar,"idPrj",idPrj)
    conn.close()
    CalendarDb.isReadLst=true
}

/**
 * Добавление календаря или выдача идентификатора существующего по совпадению имени
 * Добавление осуществляется как проектный, но идентификатор делаю сквозным
 */
fun putCalendar(name: String, idPrjN: Int=0 ): Pair<Int,Int>{
    if (! CalendarDb.isReadLst) readCalendar(idPrjN)
    val y = lstCalendar.find { (it as CalendarDb).name.equals(name, true) }
    if (y!=null) return Pair((y as CalendarDb).idPrj,y.idInPr)
    var rez=-1
    for (k in lstCalendar){
        k as CalendarDb
//        if (k.idPrj!=idPrjN) continue Пусть идентификатор будет сквозной
        if (rez<k.idInPr) rez=k.idInPr
    }
    val x=CalendarDb()
    x.idPrj = idPrjN
    x.idInPr = rez
    x.name = name
    x.status = StatusEnm.ACTIV.ordinal +BaseItem.LOCALCREATE //Сдан впервые локально
    x.orderI= rez
    lstCalendar.add(x)
    return Pair(idPrjN,rez+1)
}

/**
 * Временная заглушка. Пока не проработаны функция синхронизации зеркал
 * Просто синхронизирую все подряд.
 * Результат: количество синхронизаций
 */
fun synchronized(itms: MutableList<LinkDBase>): Int{
    var rez=0
    for (itm in itms)
        if ((itm as BaseItem).status.and(BaseItem.SYNCHRON)==0 ){
            itm.status+=(BaseItem.SYNCHRON)
            rez++
        }
    return rez
}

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
//    val EdgeDb= EdgeDb.create(idNewProdject,descr)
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
 * Сохранение в базе Созданного проекта
 * 1) получение идентификатора из списка свободных
 * 2) сохранение параметров проекта
 * 3) сохранение узлов со списком подстановок
 * 4) сохранение дуг с описанием и подмененными идентификаторами узлов
 * 5)
 */
fun ProdjectR.createProjectToDb(rootPrj: Int=0): ErrorPrnt{
    //получение идентификатора из списка свободных
    if (lstProject.isEmpty()) return ErrorPrnt.LIST_IS_EMPTY
    idNewProdject=-1
    for (i in lstProject)
        if ((i as ProjectDb).mirrorStatus[0]== SynchronizationStatus.approved_not_used.ch){
            idNewProdject=i.idInPr
            break
        }
    if (idNewProdject<0) return ErrorPrnt.NO_FREE_IDENTIFIER
    //сохранение параметров проекта
    val prj = ProjectDb()
    prj.idInPr=idNewProdject
    prj.idPrj=rootPrj
    prj.status=this.descr.status.ordinal
    prj.name=this.descr.actId
    prj.descript=this.descr.taskName
    prj.calendarPr=this.descr.calendar
    prj.mirrorAuthor=0  //0=локально созданный
    prj.dataDat=this.descr.dataEarlSt
    prj.mirrorStatus= SynchronizationStatus.approved_used_begin_updating_project.ch+
            prj.mirrorStatus.substring(1)
    val conn = ConnectSecDBase()
    conn.insert(prj)    //сохранили в базе данных
    //обновляю список проектов
    conn.read(lstProject)
    //сохранение узлов со списком подстановок
    val lstKDb: MutableList<LinkDBase> = mutableListOf(KnotDb())
    for ( i in lstKnot.indices){
        val x= KnotDb()
        x.idPrj=idNewProdject
        x.idInPr=lstKnot[i].idDescr
        x.status=lstKnot[i].status.ordinal
        x.orderI=i
        x.earlyTask=lstKnot[i].earlyTask
        x.lateTask=lstKnot[i].lateTask
        lstKDb.add(x)
        //целевые даты не нашел в TaskDescript
    }
    conn.insert(lstKDb) //сохраняю в базе
    //сохранение дуг с описанием и подмененными идентификаторами узлов
    val lstEdge: MutableList<LinkDBase> = mutableListOf(EdgeDb())
    for ( i in lstEdge.indices){
        val y= lstEdge[i] as EdgeTask
        val d = lstTaskDscr.firstOrNull { it.idDescr == y.idDescr }?:
            TaskDescript(-1,-1,StatusEnm.PLAN,-1,
            TskTypEnm.Task,ConstraintTypEnm.NOT,"","")
        val x= EdgeDb()
        x.idPrj=idNewProdject
        x.idInPr=y.id
        x.status=y.status.ordinal
        x.orderI=i
        x.name=d.actId          //String
        x.descript=d.taskName   //String
        x.idWB= d.wbsId
        x.parametr=EdgeDb.parametrFrom(y.status,y.type,d.constType,d.duratiType)
        x.predId=y.predId
        x.succId=y.succId
        x.idEdgeRoot=y.idEdgeRoot
        x.resourceId=d.resourceId
        x.durationAct=y.actDur
        x.durationOrg=d.durationOrg
        x.durationRem=d.durationRem
        x.calendar=d.calendar
        x.dataConsPrm=d.dataConsPrm
        x.dataConsSec=d.dataConsSec
        x.dataActStr=d.dataActStr
        x.dataActFin=d.dataActFin
        x.dataEarlSt=d.dataEarlSt
        x.dataEarlFn=d.dataEarlFn
        x.dataLateSt=d.dataLateSt
        x.dataLateFn=d.dataLateFn
        x.dataPlanSt=d.dataPlanSt
        x.dataPlanFn=d.dataPlanFn
        x.freeFloat=d.freeFloat
        lstKDb.add(x)
    }
    conn.insert(lstEdge) //Сохраняю в базе.
    //Закрываю соединение
    conn.close()
    return ErrorPrnt.NORMAL
}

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
 * использует интерфейс LinkDBase
 * Учитываю, что список сформирован с фильтром на идентификатор проекта
 * Статус не учитывается так, как в любой момент может поменяться
 * и идентификатор должен быть зарезервирован.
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
