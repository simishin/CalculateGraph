package ms67i.Primavera

import ms67i.Graph.entityPubl.Calendar
import ms67i.Graph.entityPubl.IdTree
import ms67i.Graph.entityPubl.Prodject
import ms67i.Graph.entityPubl.Resourse
import ms67i.Graph.entityPubl.TaskDescript
import ms67i.Graph.entityPubl.WBS
import ms67i.Graph.entityPubl.WbsCategory
import ms67i.Primavera.entityStr.PrimRelation
import ms67i.utilits.IdFieldObj

/**
 * Преобразование списка работ и связей с выделением вспомогательной информации:
 * список проектов
 * список WBS
 * список основных ресурсов
 * список дерева критериев, пользовательских полей, заметок
 * список назначения критериев заданию, пользовательских полей, заметок
 * список календарей
 * список категорий WBS
 * индексный список начатых и завершенных работ
 * Индексный список работ с первичным ограничением
 * Индексный список работ со вторичным ограничением
 */
object PrimStringToInt {
    var lstTaskDscr = ArrayList<TaskDescript>()//список описания работ

    var lstProdject = ArrayList<IdFieldObj>()//список проектов
    var lstWbs: ArrayList<IdFieldObj> = ArrayList<IdFieldObj>()//список WBS
    var lstResurs = ArrayList<IdFieldObj>()//основных ресурсов
    var lstWbsCategory = ArrayList<IdFieldObj>()//категорий WBS
    var lstCalendar = ArrayList<IdFieldObj>()//список календарей
    var lstFilds = ArrayList<IdFieldObj>()//список дерева критериев, пользовательских полей, заметок
    var lstTaskFilds = ArrayList<String>()//список назначения критериев заданию, пользовательских полей, заметок
    var lstPrgrTask = ArrayList<Int>()//индексный список начатых работ
    var lstComplTask = ArrayList<Int>()//индексный список завершенных работ
    //------------------------------------------------------------------------

    /**
     * Добавление записей в PimaveraIsXlsx.lstRelation
     * на основании полей PrimTask: predList, succList, succDefais, predDefais
     * A1010: FS 12, A1020: FS
     */
    fun addListRelation(str: String, taskId: String, isPr: Boolean=true): Int{
        if (str.isEmpty()) return -2
        if (taskId.isEmpty()) return -1
        var rez=0
        var b=true
        for (e in str.split(",")) {
            if (e.isEmpty()) continue
//            val e1 = e.trim()
            val rl=e.trim().split(" ")
            val idn: String = if (rl[0].endsWith(':')) rl[0].removeSuffix(":") else rl[0]
            if (taskId==idn) continue
            val typ: Int = if (rl.size>1) relatiType(rl[1]) else 1
            val lag: Int = if (rl.size>2) rl[2].toIntOrNull()?:0 else 0

            for (i: Int in PimaveraIsXlsx.lstRelation.indices) {
                b=true
                val itm = PimaveraIsXlsx.lstRelation.elementAt(i)
                if (( isPr && (itm.prdNm==taskId && itm.susNm==idn)) or
                    ((!isPr) && itm.susNm==taskId && itm.prdNm==idn)){
//!!!! возможно нужно связать изменения typ и lag
                    if (typ>1 && itm.typReal==1) itm.typReal=typ
                    if (lag>0 && itm.lag==0) itm.lag=lag
                    b=false
                    rez++
                    break
                }
            }
            if (b) PimaveraIsXlsx.lstRelation.add(
                if ( isPr ) PrimRelation( taskId,idn,typ,lag)
                else        PrimRelation(  idn, taskId,typ, lag)
            )
            println(">${rl.size} \t$idn $typ $lag $taskId")
//            for (x in rl) {println(x)}
        }//for
        return rez
    }

    fun putResourseAndSet( name: String, descript: String=""): Int{
//        println("$name  $descript")
        return putItmListAndSet(name, Resourse(),lstResurs, descript)
    }
    fun putResourse( name: String, descript: String=""): Int{
//        println("$name  $descript")
        return putItmList(name, Resourse(),lstResurs, descript)
    }

    fun putProdject(name: String, descript: String=""): Int{
        return putItmList(name,Prodject(),lstWbsCategory, descript) }

    fun putWBSCategory(name: String, descript: String=""): Int{
        return putItmList(name,WbsCategory(),lstWbsCategory, descript) }



    fun putWBSn( name: String, descript: String=""): Int{
        return putTree(name, WBS(),lstWbs, descript)
    }

    fun putCalendar( name: String, descript: String=""): Int{
        return putTree(name, Calendar(),lstCalendar, descript)
    }


//-------------------------------------------------------

    /**
     * Заполнение древовидного списка элементов
     * с реализацией нахождения уникального идентификатора.
     * Используется data class IdTree как составной идентификатор
     * Объекты определяются через interface IdFieldObj
     * Создан 160726 взамен getIdWbsTree, getTree, addWbs, itmAdd
     */
    private fun putTree(
        name: String,
        obj: IdFieldObj,
        lst: ArrayList<IdFieldObj>,
        descript: String=""
    ): Int {
        if (name.isEmpty()) return -2
        var level: Int=-1 //уровень вложенности
        var root: Int=-1
        var bg:Int=0//начальное значение
        var en:Int=-1//конечное значение
        var str: String
        var eId: IdTree
        var rez: Int
        do {
            level++
            bg=en+1
            en =name.indexOf('.',bg)//конечное значение
            if (en>0) str=name.substring(bg,en)
            else      str=name.substring(bg)
            eId = IdTree(str,level,root,descript,-1)
            val x = lst.firstOrNull{ it.isEQ(eId)}
            if (x==null){
                rez = whatID(lst)
                eId.id=rez
                lst.add(obj.new(eId))
            }
            else { rez =   x.id() }
            root= rez
        }while (en>0)
        return rez
    }//putTree

    /**
     * Функция для помещения элементов в линейный список
     * с реализацией нахождения уникального идентификатора.
     * Используется data class IdTree как составной идентификатор
     * Объекты определяются через interface IdFieldObj
     * создан 160726 взамен getIdCategory, getIdProdject, getCalendar
     */
    private fun putItmList(
        name: String,
        obj: IdFieldObj,
        lst: ArrayList<IdFieldObj>,
        descript: String=""
    ): Int {
        if (name.isEmpty()) return -2
        var rez: Int
        var eId: IdTree = IdTree(name,-1,-1,descript)
//        println("$eId")
        val x = lst.firstOrNull{ it.isEQ(eId)}
        if (x==null){
            rez = whatID(lst)
            eId.id=rez
            lst.add(obj.new(eId))
        }
        else { rez =   x.id() }
        return rez
    }//putItmList

    private fun putItmListAndSet(
        name: String,
        obj: IdFieldObj,
        lst: ArrayList<IdFieldObj>,
        descript: String=""
    ): Int {
        if (name.isEmpty()) return -2
        var rez: Int
        var eId: IdTree = IdTree(name,-1,-1,descript)
//        println("$eId")
        val x = lst.firstOrNull{ it.isEQandSET(eId)}
        if (x==null){
            rez = whatID(lst)
            eId.id=rez
            lst.add(obj.new(eId))
        }
        else { rez =   x.id() }
        return rez
    }//putItmList

    /**
     * Работа со списками ресурсов
     * Результат - количество возможных модификаций записей, количество повторов
     */
    fun putListResourceTitle(str: String): Int{
        if (str.isEmpty()) return -2
        var eId: IdTree
        var rez=0
        for (e in str.split(",")){
            if (e.isEmpty()) continue
//            val e1 = e.trim()
//            println("'$e1'")
            eId = IdTree("",-1,-1,e.trim(),-1)
            val x = lstResurs.firstOrNull{ it.isEQandSET(eId)}
            if (x==null){
                eId.id = whatID(lstResurs)
                lstResurs.add(Resourse(eId))
            } else rez++
        }//for str
        return rez
    }//putListResource


}//object PublicList