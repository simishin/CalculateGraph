package ms67i.primavera

import ms67i.graph.entityPubl.TaskDescript
import ms67i.primavera.entityStr.PrimRelation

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
//    var lstWbs: ArrayList<IdFieldObj> = ArrayList()//список WBS
//    var lstResurs = ArrayList<IdFieldObj>()//основных ресурсов
//    var lstWbsCategory = ArrayList<IdFieldObj>()//категорий WBS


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

}//object PublicList ===============================================