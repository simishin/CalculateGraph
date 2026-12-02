package ms67i.Primavera

import ms67i.Graph.entityPubl.TaskDescript
import ms67i.Graph.entityPubl.WBS
import ms67i.Primavera.PrimStringToInt.addListRelation
import ms67i.Primavera.PrimStringToInt.lstTaskDscr
import ms67i.Primavera.PrimStringToInt.lstWbs
import ms67i.Primavera.PrimStringToInt.putCalendar
import ms67i.Primavera.PrimStringToInt.putResourse
import ms67i.Primavera.PrimStringToInt.putWBSCategory
import ms67i.Primavera.PrimStringToInt.putWBSn
import ms67i.Primavera.entityID.PrimTaskGr
import ms67i.Primavera.entityStr.PrimUser

/**
 * Создан 310726.
 * Преобразование графика формата примаверы в промежуточный формат
 * для дальнейшего преобразования в стандартный граф
 * (fun object PrimToGraph.convertPrimaveraFormatToGraph) с созданием
 * двух временных списков - работ и зависимостей.
 * Процедура выполняется последовательным запуском двух функций:
 * initListTaskGr(primUser) для создания списка работ и
 * initListRelationGrN() для создания списка зависимостей.
 * Перед запуском должна быть выполнена инициализация способа
 * преобразования дат: val primUser = PrimUser(); primUser.formatData().
 * Где зависимость собрана в Long-значение
 * Объект преобразования Строковых значений
 */
object PrimConvert {
    //временные списки существующие только в момент преобразования в граф
    var lstTaskGr = ArrayList<PrimTaskGr>()//список работ
    var lstReltGr = ArrayList<Long>()//список зависимостей
// 32+32=30+30+3+1;

    fun longRlGr(idr: Int, ids: Int): Long {
        return ((idr.toLong() and 0x3FFFFFFF) shl 34) + ((ids and 0x3FFFFFFF) shl 4) }
    fun prdId(x: Long): Int {
        return (x ushr 34).toInt() }
    fun susId(x: Long): Int {
        return ((x ushr 4).toInt() and 0x3FFFFFFF) }
    fun typRelat(x: Long): RelTypEnm {
        return RelTypEnm.entries[((x and 0x7).toInt())] }
    fun prnRelat(x: Long): String {
        return "(%2d %2s %2d)".format(prdId(x), typRelat(x).name, susId(x)) }
    //--------------------------------------------------------------------
    /**
     * Создаю пред-работу, связываю с ней основную работу.
     * При необходимости изменяю существующую связь
     */
    fun addPredecessor(itmTskGr: PrimTaskGr): PrimTaskGr{
        //Анализирую на существование вехи и если есть, то конец.
        if (itmTskGr.idPrdTask>=0) return lstTaskGr[itmTskGr.idPrdTask]
        //создаю веху и связь
        val idTaskGr = lstTaskGr.size
        val retSize=lstReltGr.size
        lstReltGr.add(longRlGr(idTaskGr,itmTskGr.id))
        val newTask= PrimTaskGr(
            idTaskGr,
            itmTskGr.idDescr,
            TskTypEnm.Str,
            itmTskGr.constType,//обобщенное ограничение
            0,//длительность
            -1,
            itmTskGr.id,
            -1,
            retSize,
        )
        lstTaskGr.add(newTask)
        //Анализирую на существование связи.
        if (itmTskGr.idPrdRl>=0){
            val x = lstReltGr[itmTskGr.idPrdRl]
            val p = prdId(x)
            val s = susId(x)
//            print(" \nPR[${itmTskGr.idPrdRl}] $p()->$s($idTaskGr)  ")
            lstReltGr[itmTskGr.idPrdRl]=longRlGr(p,idTaskGr)
        }
        //Корректирую параметры базовой работы.
        itmTskGr.idPrdTask=idTaskGr
        itmTskGr.idPrdRl=retSize
        return newTask
    }//addPredecessor
    /**
     * Создаю пост-работу, связываю с ней основную работу.
     * При необходимости изменяю существующую связь
     */
    fun addSuccessor(itmTskGr: PrimTaskGr): PrimTaskGr{
        //Анализирую на существование вехи и если есть, то перехожу на нее.
        if (itmTskGr.idSucTask>=0){
            return lstTaskGr[itmTskGr.idSucTask] }
        //создаю веху и связь
        val idTaskGr = lstTaskGr.size
        val retSize=lstReltGr.size
        lstReltGr.add(longRlGr(itmTskGr.id,idTaskGr))
        val newTask= PrimTaskGr(
            idTaskGr,
            itmTskGr.idDescr,
            TskTypEnm.Fin,
            itmTskGr.constType,//обобщенное ограничение
            0,//длительность
            itmTskGr.id,
            -1,
//            retSize,
            retSize
            ,-1)
        lstTaskGr.add(newTask)
        //Анализирую на существование связи.
        if (itmTskGr.idSucRl>=0){
            val x = lstReltGr[itmTskGr.idSucRl]
            val p = prdId(x)
            val s = susId(x)
//            print(" \nSU[${itmTskGr.idSucRl}] $p()->$s($idTaskGr)  ")
            lstReltGr[itmTskGr.idSucRl]=longRlGr(idTaskGr,s)
        }
        //Корректирую параметры базовой работы.
        itmTskGr.idSucTask=idTaskGr
        itmTskGr.idSucRl=retSize
        return newTask
    }//addSuccessor
    /**
     * Только создание связи с прописыванием параметров без анализа.
     * Вызывается из initListRelationGrN()
     */
    fun createRelationGR(prdTsk: PrimTaskGr, sucTsk: PrimTaskGr, lag: Int) {
        val retSize=lstReltGr.size
        if (lag > 0) {
            val idTaskGr = lstTaskGr.size
            lstTaskGr.add( PrimTaskGr(
                idTaskGr,               //id:Int
                -1,                     //idDescr:Int
                TskTypEnm.LAG,          // type:TskTypEnm
                ConstraintTypEnm.NOT,   //constType:ConstraintTypEnm
                lag, //длительность из задержки
                -1,-1,                  //idPrdTask:Int, idSucTask:Int
                retSize,                //idPrdRl:Int
                retSize+1 ))            //idSucRl:Int
            //----------------------
            lstReltGr.add(longRlGr(prdTsk.id,idTaskGr))
            prdTsk.idSucRl=retSize
            lstReltGr.add(longRlGr(idTaskGr,sucTsk.id))
            sucTsk.idPrdRl=retSize+1
        } else {
            val rez=longRlGr(prdTsk.id,sucTsk.id)
            lstReltGr.add(rez)
            prdTsk.idSucRl=retSize
            sucTsk.idPrdRl=retSize
//            sucTsk.idPrdTask=prdTsk.id
        }
    }//createRelationGR
    //-------------------------------------------------------------------
    /**
     * Создание списка зависимостей типа FS в виде lstReltGr = ArrayList<Long>()
     * из списка зависимостей разных типов PimaveraIsXlsx.lstRelation объектов PrimRelation,
     * которые в свою очередь формируются из таблицы заданий и таблицы зависимостей
     * с одновременным созданием вех предшествующих и последующих работам(заданиям).
     * Предшественники-вехи создаются addPredecessor(sucTsk), а
     * вехи-последователи addSuccessor(prdTsk).
     * Сами зависимости создаются в createRelationGR(prdTsk,sucTsk,itm.lag) вместе с
     * заданиями - задержками.
     * Вызывается после initListTaskGr(primUser), когда сформированы основные списки
     */
    fun initListRelationGrN(): Boolean {
        if (lstTaskGr.isEmpty()) {
            println("lstTaskGr is Not initialize ( fun initListRelationGrN )")
            return true }
        if (lstTaskDscr.isEmpty()) {
            println("lstTaskDscr is Not initialize ( fun initListRelationGrN )")
            return true }
        if (PimaveraIsXlsx.lstRelation.isEmpty()) {
            println("PimaveraIsXlsx.lstRelation is Not initialize ( fun initListRelationGrN )")
            return false }
//        println("-----------initListRelationGrN------------")

        for (itm in PimaveraIsXlsx.lstRelation) {
            if (itm.prdNm.isEmpty() or itm.susNm.isEmpty()) continue
            //преобразую строковой идентификатор в ссылку на объект TaskDescript
            var prDscr:TaskDescript?=null//TaskDescript.id
            var suDscr:TaskDescript?=null//TaskDescript.id
            for (e in lstTaskDscr){
                if ((prDscr==null) and (e.actId==itm.prdNm)) prDscr=e
                if ((suDscr==null) and (e.actId==itm.susNm)) suDscr=e
                if ((prDscr!=null) and (suDscr!=null)) break
            }

            if ((prDscr==null) or (suDscr==null)) continue

            var prdTsk: PrimTaskGr=lstTaskGr[prDscr!!.idEdgeRoot]//ссылка на пред-работу
            var sucTsk: PrimTaskGr=lstTaskGr[suDscr!!.idEdgeRoot]//ссылка на пост-работу

//            print("${RelTypEnm.entries[itm.typReal]} " +
//                    "${prdTsk.id}: ${prdTsk.idPrdTask} ${prdTsk.idSucTask} ${prdTsk.idPrdRl} ${prdTsk.idSucRl} " +
//                    "-> ${sucTsk.id}: ${sucTsk.idPrdTask} ${sucTsk.idSucTask} ${sucTsk.idPrdRl} ${sucTsk.idSucRl} = \n")
//            print(">> ${itm.prdNm} ${prdTsk.id} >> ${sucTsk.id} ${itm.susNm}  = ${RelTypEnm.entries[ itm.typReal]}")
//анализирую тип зависимости и конвертирую в FS
            when(itm.typReal){
                RelTypEnm.FS.ordinal -> {
//                    print(" ${prdTsk.idPrdTask} ${prdTsk.idSucTask} -> ${sucTsk.idPrdTask} ${sucTsk.idSucTask}")
                    if (prdTsk.idSucTask<0) {//idPrdTask
                        //проверяю существование ранней связи.
                        if (prdTsk.idSucRl >= 0) {//Связь существует. Создаю веху
                            prdTsk=addSuccessor(prdTsk)
//                            print(" A")
                        }
//                        else print(" B")
                    } else { //пред-работа существует
//                        print(" C")
                        prdTsk=lstTaskGr[prdTsk.idSucTask]

                    }//С предшественником определились.
                    //Разбираюсь с последователем
                    if (sucTsk.idPrdTask<0) {//idPrdTask
                        //проверяю существование ранней связи.
                        if (sucTsk.idPrdRl >= 0) {//Связь существует. Создаю веху
                            sucTsk=addPredecessor(sucTsk)
//                            print(" D")
                        }
//                        else print(" E")
                    } else { //пред-работа существует
//                        print(" F")
                        sucTsk=lstTaskGr[sucTsk.idPrdTask]

                    }//С предшественником определились.
                    //Создаем связь
                    createRelationGR(prdTsk,sucTsk,itm.lag)
                }
                RelTypEnm.SS.ordinal -> {
                    prdTsk=addPredecessor(prdTsk)
                    //Разбираюсь с последователем
                    if (sucTsk.idPrdTask<0) {//idPrdTask
                        //проверяю существование ранней связи.
                        if (sucTsk.idPrdRl >= 0) {//Связь существует. Создаю веху
                            sucTsk=addPredecessor(sucTsk)
//                            print(" D")
                        }
//                        else print(" E")//связи нет - создаю
                    } else { //пред-работа существует
//                        print(" F")//существует предшественник или это веха
                        sucTsk=lstTaskGr[sucTsk.idPrdTask]

                    }//С предшественником определились.
                    //Создаем связь
                    createRelationGR(prdTsk,sucTsk,itm.lag)
                }
                RelTypEnm.FF.ordinal -> {
                    if (prdTsk.idSucTask<0) {//idPrdTask
                        //проверяю существование ранней связи.
                        if (prdTsk.idSucRl >= 0) {//Связь существует. Создаю веху
                            prdTsk=addSuccessor(prdTsk)
//                            print(" A")
                        }
//                        else print(" B")
                    } else { //пред-работа существует
//                        print(" C")
                        prdTsk=lstTaskGr[prdTsk.idSucTask]

                    }//С предшественником определились.
                    //Разбираюсь с последователем
                    sucTsk=addSuccessor(sucTsk)
                    //Создаем связь
                    createRelationGR(prdTsk,sucTsk,itm.lag)
                }
                RelTypEnm.SF.ordinal -> {
                    prdTsk=addPredecessor(prdTsk)
                    //Разбираюсь с последователем
                    sucTsk=addSuccessor(sucTsk)
                    //Создаем связь
                    createRelationGR(prdTsk,sucTsk,itm.lag)
                }
                else -> println("ERROR initListRelationGr - convert")
            }//when typReal
//            print(" \n")
        }//for PimaveraIsXlsx.lstRelation
        return false
    }//initListRelationGrN
    //-------------------------------------------------------------------
    //===============================================================================
    /**
     * Добавление элемента работы в список PrimConvert.lstTaskGr
     * созданной на основе списка PimaveraIsXlsx.lstTask объектов PrimTask
     * со строковыми и целочисленными параметрами.
     * В процессе выделяю ограничения, создавая для них вехи со
     * связями на основную работу.
     * Возвращает целочисленный идентификатор созданной работы.
     * Вызывается из object PrimConvert fun initListTaskGr(p: PrimUser?)
     */
    fun addTaskGr( e: TaskDescript): Int{
//        var idr=-1
//        var ids=-1
        //вожу ограничение КАК МОЖНО ПОЗЖЕ
        val isLate: Boolean= (e.constType.w>3)
        val type = when(e.type){
//            TskTypEnm.Task->{
//                if(isLate) TskTypEnm.TaskLt
//                else  TskTypEnm.Task
//            }
//            TskTypEnm.TskR->{
//                if(isLate) TskTypEnm.TaskRLt
//                else  TskTypEnm.TskR
//            }
            else -> e.type
        }
        print(" ${e.type.name}")
//создаю основной объект
        val idTaskGr=lstTaskGr.size
        val x = PrimTaskGr(
            idTaskGr,
            e.idDescr,
            type,
            ConstraintTypEnm.NOT,
            e.durationRem,
            -1,-1
        )
        lstTaskGr.add(x)
        //превращаю ограничения работы в вехи с ограничениями
        //разрешаю создание пред и пост работ только для заданий
        when(e.type) {
            TskTypEnm.Task, TskTypEnm.TskR -> {
                when (e.constType.w) {//выбор по типу ограничения
                    1, 5 -> {//Start
                        addPredecessor(x)
                    }
                    2, 6 -> {//Finish
                        addSuccessor(x)
                    }
                    3 -> {
                        addPredecessor(x)
                        addSuccessor(x)
                    }
                }//when constPrm
            }//when type
            TskTypEnm.Str, TskTypEnm.Fin -> {
                x.idPrdTask=idTaskGr    //блокирую создание предшественника
                x.idSucTask=idTaskGr    //блокирую создание последователя
                x.constType=e.constType //:ConstraintTypEnm =:ConstraintTypEnm
            }
            else -> {//для Hummach & WBS

            }
        }//when activType
//        println("  (${idTaskGr})  object PrimConvert.addTaskGr Z")
        return idTaskGr
    }//addTaskGr==================================================

   /**
     * Функция формирования списка работ PrimConvert.lstTaskGr и частично списа зависимостей lstReltGr
     * получившихся при расшивке ограничений наложенных на работы.
     * Так же формируется список lstTaskDscr объектов TaskDscript описывающих
     * Создана 030826 как альтернатива object PrimStringToInt fun initListTaskId
     * Входным параметром является параметры преобразования даты из строки в число
     * Результат: ИСТИНА, если что-то пошло не так
     */
    fun initListTaskGr(p: PrimUser?): Boolean{
        if (p==null){
            println("PrimUser is Not initialize ( PimaveraIsXlsx.formatData() )")
            return true}

//        lstTaskDscr.clear()
//        var idTaskGr=0//идентификатор создаваемого элемента
        if (p.isPrimUser()) return true//Проверка на инициализацию PrimUser
        for (itm in PimaveraIsXlsx.lstTask){//перебираю объекты PrimTask
            if (itm.actId.isEmpty()) continue
            //новое после 030826
            /**
             * Формирование списка связей на основе полей в таблице работ:
             * predList, succList, succDefais, predDefais
             * до того как будет обработана таблица связей
             */
            addListRelation(itm.predList,itm.actId)
            addListRelation(itm.predDefais,itm.actId)
            addListRelation(itm.succList,itm.actId,false)
            addListRelation(itm.succDefais,itm.actId,false)
            /**
             * Пополняю список WBS и вношу ссылку на этот элемент в
             * параметры текущего объекта lstTaskDscr
             */
            //определили индекс Категории для заполнения списка WBS
            val c= putWBSCategory(itm.wbsCategory)
            //заполнение WBS
            val w = putWBSn(itm.wbsId)
            val x = lstWbs.firstOrNull{ it.id()==w}
            if (x != null){
                x as WBS
                x.category=c
                val n = itm.wbsName
                if (n.isNotEmpty()) x.descript=n
            }
            //заполнение описания
//            idTaskGr=whatID(lstTaskGr,idTaskGr)
//            idTaskGr=lstTaskGr.size//add 130826
            /**
             * Формирую объект ОПИСАНИЯ работы TaskDescript
             * и сохраняю ссылку на него в параметре idDescr текущего объекта
             * PrimTaskGr
             */
            val iddb = lstTaskDscr.size+70//30-выбран для отладки, а так любой из базы
            val y = TaskDescript(
                iddb,
                itm.id,
                StatusEnm.entries[itm.activStatus],
                putWBSn(itm.wbsId),
                TskTypEnm.entries[itm.activType],
                constraintTypeConvert(itm.constPrm,itm.constSec),
                itm.actId,
                itm.taskName,
                lstTaskGr.size,//idTaskGr,
                putResourse(itm.resourceId,itm.resourcList),
                itm.durationAct,
                itm.durationRem,
                itm.durationRem,
                itm.duratType,
                putCalendar(itm.calendar),
                p.translData( itm.dataConsPrm),
                p.translData( itm.dataConsSec),
                p.translData( itm.dataActStr),
                p.translData( itm.dataActFin),
//                p.translData( itm.dataStart),
//                p.translData( itm.dataFinish),
                p.translData( itm.dataEarlSt),
                p.translData( itm.dataEarlFn),
                p.translData( itm.dataLateSt),
                p.translData( itm.dataLateFn),
//                p.translData( itm.dataExpcFn),
//                p.translData( itm.dataExpcSt),
                p.translData( itm.dataPlanFn),
                p.translData( itm.dataPlanSt),
//                p.translData( itm.dataExtEaFn),
//                p.translData( itm.dataExtEaSt),
//                p.translData( itm.dataExtLtFn),
//                p.translData( itm.dataExtLtSt),
                itm.freeFloat //для тестирования
            )
            lstTaskDscr.add(y)
            addTaskGr(y)+1
        }//for
        return false
    }//initListTaskId

}//PrimConvert