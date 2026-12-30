package ms67i.dao
/**
 * Пакет DAOmodel.kt предназначен для операций с базой данных:
 * 1) Проверка существования таблиц
 * 2) определение идентификатора текущего "автора"
 * 3) сохранение проекта в базу данных (class ProdjectR -> EdgeTask, Knot)
 * 4) извлечение проекта из базы данных
 * 5) нахождение свободных идентификаторов сущностей текущего проекта (fun whatIdDb)
 * 6) хранение оперативной информации: Идентификатор текущего проекта (), идентификатор автора (idAuthor),
 *  количество дней до текущей даты (nowDate) и свободные идентификаторы всех таблиц.
 * 7) хранение списков для оперативного доступа: копия списка проектов class ProjectDb,
 * текущий проект class ProdjectR со списками EdgeTask, Knot и проекты (ProdjectR) для оперативного переключения, интеграции
 */
import ms67i.dao_entity.AuthorDb
import ms67i.dao_entity.BaseItem
import ms67i.dao_entity.EdgeDb
import ms67i.dao_entity.ErrorPrnt
import ms67i.dao_entity.KnotDb
import ms67i.dao_entity.LinkDBase
import ms67i.dao_entity.MirrorProject
import ms67i.dao_entity.ProjectDb
import ms67i.dao_entity.SynchronizationStatus
import ms67i.dao_entity.CalendarDb
import ms67i.dao_entity.ResourceDb
import ms67i.graph.entityGr.EdgeTask
import ms67i.graph.entityGr.ProdjectR
import ms67i.graph.entityPubl.TaskDescript
import ms67i.dao_entity.CategoryDb
import ms67i.dao_entity.CompanionObjects
import ms67i.dao_entity.TreeWbsDb
import ms67i.primavera.ConstraintTypEnm
import ms67i.primavera.PrimStringToInt.lstTaskDscr
import ms67i.primavera.StatusEnm
import ms67i.primavera.TskTypEnm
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
//var offcetMirror:Int = 0 //Смещение идентификаторов работ внутри проекта привязанных к зеркалу проекта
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
val lstCalendar: MutableList<LinkDBase> = mutableListOf()
val lstResource: MutableList<LinkDBase> = mutableListOf(ResourceDb())
val lstCategory: MutableList<LinkDBase> = mutableListOf(CategoryDb())
val lstTreeWbs: MutableList<LinkDBase> = mutableListOf(TreeWbsDb())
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
fun inizializSesion(conn: ConnectSecDBase,test: String=""): ErrorPrnt {
    idAuthor=0
    val user = test.ifEmpty { System.getProperty("user.name") }
    var isNewAutor=true
    val x = AuthorDb()

//    val conn = ConnectSecDBase()
    //Проверка наличия таблиц Пользователей

//    val lst: MutableList<LinkDBase> = mutableListOf(x)
    val istab= conn.isTable(AuthorDb.parametrDAO)

    if (istab==0){  //не корректная структура таблицы
        println("Error structure table <Author> in to base ")
        return ErrorPrnt.STRUCTURE_TABLE_ERROR
    }
    if (istab<0) { //таблицы не существует
        println("--- Create first User ---")
        conn.createTable(AuthorDb)
    } else {    //таблица существует и соответствует
//        val y =conn.read(lst)
        for (itm in conn.read(AuthorDb)){
            val x = itm as AuthorDb
            if (x.name.equals(user,false)) {
                idAuthor= x.author
                isNewAutor=false
                break
            }
            idAuthor = if (itm.author>idAuthor) itm.author+1 else idAuthor
        }
    }
    //если автор не найден, то создаю запись о нем в базе

    if (isNewAutor) {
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
    val countMirr = conn.testTableAndCreateRead(MirrorProject)
    ErrorPrnt.NORMAL.prn("countMirr = $countMirr")
    //Проверка таблицы (ProjectDbSim) проектов
    val countPrj = conn.testTableAndCreateRead(ProjectDb)
    ErrorPrnt.NORMAL.prn("countPrj = $countPrj")
    //Проверка таблицы дуг (EdgeDbSim)
    val lstEdge: MutableList<LinkDBase> = mutableListOf(EdgeDb())
    val countEdge = conn.testTableAndCreateRead(EdgeDb,false)
    ErrorPrnt.NORMAL.prn("countEdge = $countEdge")
    //Проверка таблицы узлов (KnotDbSim)
    val lstKnot: MutableList<LinkDBase> = mutableListOf(KnotDb())
    val countKnot = conn.testTableAndCreateRead(KnotDb,false)
    ErrorPrnt.NORMAL.prn("countKnot = $countKnot")
    //Проверка таблицы описания (CalendarDbSim)
//    val lstCalnd: MutableList<LinkDBase> = mutableListOf(CalendarDb())
    val countTitl = conn.testTableAndCreateRead(CalendarDb,false)
    ErrorPrnt.NORMAL.prn("countCalendar = $countTitl")
    val countCat = conn.testTableAndCreateRead(CategoryDb,false)
    ErrorPrnt.NORMAL.prn("countCategory = $countCat")
    val countWbs = conn.testTableAndCreateRead(TreeWbsDb,false)
    ErrorPrnt.NORMAL.prn("countCategory = $countWbs")
    return ErrorPrnt.NORMAL
}//inizializSesion ===================================================
//----------------Calendar---------------------------

/**
 * Добавление календаря или выдача идентификатора существующего по совпадению имени
 * Добавление осуществляется как проектный, но идентификатор делаю сквозным
 * Результат: возвращаю идентификатор (сквозной) внутритроектный
 */
fun putCalendar(name: String, idPrjN: Int=0 ): Int{
    val kl= CalendarDb
    if (name.isEmpty()) return ErrorPrnt.NAME_IS_EMPTY.prn()
    if (! kl.isReadLst)
        ConnectSecDBase().reLoadLstClass(listOf(CalendarDb),idPrjN)
    val y = kl.lst.find { (it as CalendarDb).name.equals(name, true) }
    if (y!=null) return y.idInPr
    val i=  whatIdDb(CalendarDb,idPrjN)
    val x=CalendarDb()
    x.idPrj = idPrjN
    x.idInPr = i
    x.name = name
    x.status = StatusEnm.ACTIV.ordinal +BaseItem.LOCALCREATE //Сдан впервые локально
    x.orderI= i
    kl.lst.add(x)
    return i
}//=========================================================

//++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++
fun putCategory(x: CategoryDb): Int{
    return putCategory(x.type,x.title,x.idPrj)}
fun putCategory(type:Int=-1, title:String = "", idPrjN: Int=0): Int{
    if (title.isEmpty()) return ErrorPrnt.NAME_IS_EMPTY.prn()
    if (! CategoryDb.isReadLst)
        ConnectSecDBase().reLoadLstClass(listOf(CategoryDb),idPrjN)
    val y = lstCategory.find { (it as CategoryDb).title.equals(title, true) }
    if (y!=null) return y.idInPr
    var i=CategoryDb.lastIndex - 1
    val x = CategoryDb()
    var b: Boolean
    do {
        i++
        b = false
        for (e in lstCategory) if (e.idInPr == i) {
            b = true; break
        }
    } while (b)
    CategoryDb.lastIndex = i //сохраняю для следующего прохода
    x.idPrj = idPrjN
    x.idInPr = i
    x.status = StatusEnm.ACTIV.ordinal +BaseItem.LOCALCREATE //Сдан впервые локально
    x.orderI= i
    x.title = title
    lstCategory.add(x)
    return i
}//-----------------------------------------------------------------
fun putTreeWbs(type:Int, idPrjN: Int=0, name: String, category: Int=-1, title:String = ""): Int{
    if (name.isEmpty()) return ErrorPrnt.NAME_IS_EMPTY.prn()
    if (! TreeWbsDb.isReadLst)
        ConnectSecDBase().reLoadLstClass(listOf(TreeWbsDb),idPrjN)
    var level =-1 //уровень вложенности
    var root =-1
    var bg: Int //начальное значение
    var en =-1//конечное значение
    var str: String
    var i: Int
    do {
        level++
        bg=en+1
        en =name.indexOf('.',bg)//конечное значение
        str = if (en>0) name.substring(bg,en)
        else name.substring(bg)
        val x = TreeWbsDb()
        x.idPrj = idPrjN
        x.type = type
        x.name = str
        x.level = level
        x.root = root
        val y = lstTreeWbs.find { (it as TreeWbsDb).isEquivalent(x) }
        if (y!=null) {
            i = y.idInPr
            y as TreeWbsDb
            if (y.category<0 && category>=0 ) y.category=category
            if (y.title.isEmpty() && title.isNotEmpty() ) y.title=title
        }
        else{
            i=TreeWbsDb.lastIndexGlobal - 1

            var b: Boolean
            do {
                i++
                b = false
                for (e in lstTreeWbs) if (e.idInPr == i) {
                    b = true; break
                }
            } while (b)

            x.idInPr = i
            x.orderI= i
            x.status = StatusEnm.ACTIV.ordinal +BaseItem.LOCALCREATE //Сдан впервые локально
            x.category = category
            x.title = title
            lstTreeWbs.add(x)
        }
        root= i
    } while (en>0)
    return i
}//----------------------------------
//==================================================================
/**
 *
 */
fun putResource(x: ResourceDb): Int{
    return putResource(x.name,x.title,x.idPrj,x.type,x.role,x.unitMeasure,x.defaultUnit)
}
fun putResource(name: String, title:String = "", idPrjN: Int=0,
                type:Int=-1,role:Int =-1,unitMeasure:Int=-1,defaultUnit:Int=-1): Int {
    if ((name.isEmpty()) && (title.isEmpty())) return ErrorPrnt.NAME_IS_EMPTY.prn()
    if (!ResourceDb.isReadLst) {
        ConnectSecDBase().reLoadLstClass(listOf(ResourceDb),idPrjN)
        println(" Read Base (putResource) ${lstResource.size}")
    }
    var resName:ResourceDb? = null
    var resTitl:ResourceDb? = null
    for (y in lstResource) {
        if ((name.isNotEmpty()) && ((y as ResourceDb).name.equals(name, true))) resName=y
        if ((name.isNotEmpty()) && ((y as ResourceDb).title.equals(title, true))) resTitl=y
        if (resTitl!=null && resName!=null) break
    }//for lstResource
    print("\n@ `$name` `$title`  ${resName!=null} ${resTitl!=null} ${resTitl===resName}")
    var x = ResourceDb()
    when {
        (resTitl == null && resName == null) -> {//Не нацйдено. Создаем
            print(" 00 ")
            var i = ResourceDb.lastIndex - 1
            var b: Boolean
            do {
                i++
                b = false
                for (e in lstResource) if (e.idInPr == i) {
                    b = true; break
                }
            } while (b)
            ResourceDb.lastIndex = i //сохраняю для следующего прохода
            x.idPrj = idPrjN
            x.idInPr = i
            x.status = StatusEnm.ACTIV.ordinal + BaseItem.LOCALCREATE //Сдан впервые локально
            x.orderI = i
            x.name = name
            x.title = title
            x.type = type
            x.role = role
            x.unitMeasure = unitMeasure
            x.defaultUnit = defaultUnit
            lstResource.add(x)
            return i
        }

        (resTitl != null && resName == null) -> {
            x = resTitl
            x.name=name
            print(" N ")
        }
        (resTitl == null && resName != null) -> {
            x = resName
            x.title=title
            print(" T ")
        }
        else -> {
            print(" xx ")
            if (resTitl !== resName){
                resTitl!!.status += BaseItem.DELETE
            }
            x = resName!!
            x.title=title
        }
    }
    print(" e ")
    x.status += BaseItem.UPDATE //Сдан впервые локально
    if (type<0) return x.idInPr
    print(" w ")
    x.type = type
    x.role = role
    x.unitMeasure = unitMeasure
    x.defaultUnit = defaultUnit
    return x.idInPr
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
            itm.status+=(BaseItem.SYNCHRON)+ BaseItem.MODIFIED
            rez++
        }
    return rez
}

//--------------------------------------------------------

/**
 * Сохранение нового проекта.
 * Параметр: идентификатор группирующего уровня проекта, куда добавить проект?
 * Где 0- самый верхний уровень.
 * Результат: возвращаю идентификатор созданного проекта
 */

/**
 * Сохранение в базе данных созданного или отредактированного проекта
 */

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
    conn.reLoadLstClass(listOf(ProjectDb))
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
        //--------------------------VVVVVVVVVVVV----------------------------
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

/**
 * Универсальная функция определения первого свободного идентификатора объекта в списке
 * Учитываю, что список сформирован с фильтром на идентификатор проекта
 * Статус не учитывается так, как в любой момент может поменяться
 * и идентификатор должен быть зарезервирован.
 */
private fun whatIdDb(kl: CompanionObjects,idPrj:Int=0,beg: Int=-1): Int {
    val idPrjQ = idPrj.coerceAtLeast(0)//if (idPrj <1) 0 else idPrj
    var i = if(beg<0) { (if (idPrjQ < 1) kl.lastIndexGlobal else kl.lastIndexProject )-1 } else beg
    i = i.coerceAtLeast(-1)
    var b: Boolean
    do {
        i++
        b = false
        for (e in kl.lst) if ((e.idInPr == i )&& (idPrjQ == e.idPrj)){
            b = true; break
        }
    } while (b)
    if(idPrjQ<1) kl.lastIndexGlobal=i else kl.lastIndexProject=i
    return i
}//isID
