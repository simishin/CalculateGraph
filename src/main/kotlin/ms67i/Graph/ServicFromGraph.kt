package ms67i.Graph

import ms67i.Graph.entityGr.EdgeTask
import ms67i.Graph.entityGr.Knot
import ms67i.Graph.entityGr.ProdjectR
import ms67i.Primavera.PrimStringToInt.lstTaskDscr
import ms67i.utilits.RootData
import ms67i.Primavera.StatusEnm
import ms67i.Primavera.StatusKnot
import ms67i.Primavera.TskTypEnm
import ms67i.Primavera.whatID
import ms67i.utilits.LoggerMs67i.logAlw

/**
 * Создан 250926 для расширения class ProdjectGr.
 * Сервисный функционал для расчета, модификации, преобразования графов.
 * Дополняет функционал object PrimToGraph
 */
/**
 * Внесение фактических дат в расчетный граф объекта ProdjectGr
 * из хранилища - описания
 * (Entering actual dates from the repository)
 * Дата переносятся из хранилища с проверкой на совпадение
 * при обновлении. Устанавливается статус дуги по факту
 * и статус узла на основании ограничений с учетом статуса
 * предшествующих узлу дуг.
 * Result: True- внесение дат успешное
 */
fun ProdjectR.enterActulDatFromRepository(): String{
    val rez = " LOG ProdjectGr.enterActulDatFromRepository : " //результат проверки при обновлении
    /**
     * Просматриваю все дуги
     */
    for (eEdge in lstEdge){
        if (eEdge.idDescr<0) continue//пропускаю не имеющие описания
        /**
         * Подтягиваю фактические даты для дуг и
         * по фактическим датам определяю статус дуги
         */
        val tskDscr=lstTaskDscr.firstOrNull{it.idDescr==eEdge.idDescr}
        if (tskDscr==null) {
            logAlw(" ERROR <${eEdge.idDescr}> is Not find;")
            continue
        }
        val dataActStr = tskDscr.dataActStr
        val dataActFin = tskDscr.dataActFin
        when{
            dataActFin>=RootData -> {
                if (eEdge.status!=StatusEnm.FINSH)
                    logAlw(" ${eEdge.id} change status ${eEdge.status.name} to FINSH;")
                eEdge.status=StatusEnm.FINSH
                if (eEdge.dataFin!=dataActFin)
                    logAlw(" ${eEdge.id} change data finish;")
                eEdge.dataFin=dataActFin
                if (eEdge.dataStr!=dataActStr) logAlw(" ${eEdge.id} change data start;")
                eEdge.dataStr=dataActStr
            }
            dataActStr!=RootData  -> {
                if (eEdge.status!=StatusEnm.PROG)
                    logAlw(" ${eEdge.id} change status ${eEdge.status.name} to PROG;")
                eEdge.status=StatusEnm.PROG
                if (eEdge.dataStr!=dataActStr) logAlw(" ${eEdge.id} change data start;")
                eEdge.dataStr=dataActStr
            }
            else -> {
                if (eEdge.status!=StatusEnm.ACTIV)
                    logAlw(" ${eEdge.id} change status ${eEdge.status.name} to ACTIV;")
                eEdge.status = StatusEnm.ACTIV
            }
        }//when
    }//for lstEdge -------------------------------------------------------
    /**
     * Просматриваю все узлы
     */
    var isPr: Boolean
    var isSu: Boolean
    for (eKnot in lstKnot){
        val id = eKnot.id
        /**
         * Проверяю предшественников на завершение
         */
        var isFinish=true
        for (eEdge in lstEdge)
            if (eEdge.succId==id && eEdge.status!=StatusEnm.FINSH){
                isFinish = false
                break
        }
        if (eKnot.idDescr<0) {//Пропускаю вновь созданные.
            if (isFinish) eKnot.status==StatusKnot.Finish
            continue
        }
        /**
         * Возможно здесь подтянуть фактические даты !!!!!
         * Подбираю фактические даты для узлов созданных из вех
         */
        val tskDscr=lstTaskDscr.firstOrNull{it.idDescr==eKnot.idDescr}
        if (tskDscr==null) {
            logAlw(" ERROR <${eKnot.idDescr}> is Not find;")
            continue
        }
        //пропускаю узлы-вехи с отсутствующими фактическими датами
        if (tskDscr.dataActStr<=RootData && tskDscr.dataActFin<=RootData) continue
        //проверяю исполнение ограничения
        if (eKnot.status!=StatusKnot.Finish)
            logAlw(" ${eKnot.id} change status ${eKnot.status.name} to FINSH;")
        eKnot.status=StatusKnot.Finish
        val x =when (tskDscr.type){
            TskTypEnm.Str->
                 if (tskDscr.dataActStr < tskDscr.dataActFin) tskDscr.dataActStr else tskDscr.dataActFin
            TskTypEnm.Fin->
                if (tskDscr.dataActStr > tskDscr.dataActFin) tskDscr.dataActStr else tskDscr.dataActFin
            else -> RootData
        }
        if (eKnot.earlyTask!=x) logAlw(" ${eKnot.id} change earlyTask;")
        eKnot.earlyTask=x
        eKnot.lateTask=x
    }//for lstKnot

    return rez
}//fun ProdjectGr.enterActulDatFromRepository()

/**
 * Перенос расчищенных дат в хранилище - описание
 * Transfer of cleared dates to the storage.
 */
fun ProdjectR.storeOfCalculateDataToRepository(){
    for (eEdge in lstEdge) {
        if (eEdge.idDescr < 0) continue//пропускаю не имеющие описания
        /**
         * Подтягиваю фактические даты для дуг и
         * по фактическим датам определяю статус дуги
         */
        val tskDscr = lstTaskDscr.firstOrNull { it.idDescr == eEdge.idDescr }
        if (tskDscr == null) {
            logAlw(" ERROR <${eEdge.idDescr}> is Not find;")
            continue
        }
        if (eEdge.predId!=0) {
            val pred = lstKnot.firstOrNull { it.id == eEdge.predId }
            tskDscr.dataEarlSt= pred?.earlyTask?:RootData
            tskDscr.dataEarlFn= pred?.lateTask?:RootData
        }
        if (eEdge.succId!=1) {
            val succ = lstKnot.firstOrNull { it.id == eEdge.succId }
            tskDscr.dataLateSt= succ?.earlyTask?:RootData
            tskDscr.dataLateFn= succ?.lateTask?:RootData
        }
    }//for lstEdge
    for (eKnot in lstKnot){
        if (eKnot.idDescr<0) {//Пропускаю вновь созданные.
            continue
        }
        val tskDscr=lstTaskDscr.firstOrNull{it.idDescr==eKnot.idDescr}
        if (tskDscr==null) {
            logAlw(" ERROR <${eKnot.idDescr}> is Not find;")
            continue
        }
        tskDscr.dataEarlSt= eKnot.earlyTask
        tskDscr.dataEarlFn= eKnot.lateTask
        tskDscr.dataLateSt= eKnot.earlyTask
        tskDscr.dataLateFn= eKnot.lateTask
    }//for lstKnot
}//fun storeOfCalculateDataToRepository
/**
 * Декомпозиция дуги расчетного графив новый граф
 * Параметры: идентификатор дуги, подлежащей декомпозиции;
 * новый начальный идентификатор узлов и новый начальный идентификатор дуг.
 * Результат: новый объект ProdjectGr
 */
//fun ProdjectR.createNewGraphFromEdge(idEdge: Int, newIdKnot: Int=0, newIdEdge: Int=0): ProdjectR? {
//    if (idEdge<0) return null
//    val edge = lstEdge.firstOrNull { it.id==idEdge }
//    if (edge==null) return null
//    //достаю и создаю предшественника
//    val pred = lstKnot.firstOrNull { it.id == edge.predId }
//    if (pred==null) return null
//    val bgn = pred.earlyTask
//    val begKnot: Knot = Knot(newIdKnot,edge.idDescr,idEdge,bgn,bgn)
//    //достаю и создаю последователя
//    val succ = lstKnot.firstOrNull { it.id == edge.succId }
//    if (succ==null) return null
//    val fin = pred.earlyTask
//    val endKnot: Knot = Knot(newIdKnot+1,edge.idDescr,idEdge,fin,fin)
//    //достаю и создаю дугу
//    val x = EdgeTask(newIdEdge,edge.idDescr,idEdge,TskTypEnm.HUM,StatusEnm.PLAN,
//        newIdKnot,newIdKnot+1, edge.restDur)
////    val rez = ProdjectGr(x,begKnot,endKnot)
//    return rez
//}//fun ProdjectGr.createNewGraphFromEdge

/**
 * Нормализация графа.
 * Добавление связок к узлам не имеющих предшественников и/или последователей.
 * Результат: возвращаю модифицированный исходный объект
 * Создан как клон части fun convertPrimaveraFormatToGraph(itmPrj: ProdjectGr)
 * из object PrimToGraph
 */
fun ProdjectR.normalize(): ProdjectR {
    var idEdgeNew = whatID(lstEdge, 0)
    /**
     * Навожу МАРАФЕТ с узлами.
     * Просматриваю все узлы на отсутствие предшествующих и последующих дуг-работ
     * Если последователь или предшественник отсутствует, то соединяю х дугой с
     * первым или нулевым узлом соответственно
     */
    var isPr: Boolean
    var isSu: Boolean
    for (eKnot in lstKnot){
        //подготавливаю логическую переменную
        if (eKnot.constDataPrm<0 && eKnot.constDataSec<0 ) eKnot.idPrimTaskGr=-1
        else eKnot.idPrimTaskGr=1
        if (eKnot.idDescr<0) continue//Пропускаю вновь созданные.
        //Проверяю на существование предшествующей и последующей работы
        isPr=false //проверка существования предшественника
        isSu=false //проверка существования последователя
        for (eEdge in lstEdge){
            if (eEdge.succId==eKnot.id) isSu=true
            if (eEdge.predId==eKnot.id) isPr=true
            if (isPr and isSu) break
        }//for lstEdge
        if (!isPr){ //проверка существования предшественника
            //создаю связку - последователя с первым узлом
            idEdgeNew = whatID(lstEdge, idEdgeNew)
//                print(" E=${idEdgeNew} (${eKnot.id}:1)")
            val newEdge = EdgeTask(
                idEdgeNew,
                -1,
                -1,//резерв на будущее 100826
                TskTypEnm.LINK,
                StatusEnm.ACTIV,
                eKnot.id, //заполняются
                1, //заполняются
                0,  //restDur:Int= 0,//оставшаяся длительность
                0,          //actDur: Int= 0,//Фактическая длительность.
                0,          //rsrvTk: Int= 0,//свободный резерв
                RootData,
                RootData
            )
            lstEdge.add(newEdge)
            idEdgeNew++
        }
        if (!isSu){ //проверка существования последователя
            //создаю связку - предшественника с нулевым узлом

            idEdgeNew = whatID(lstEdge, idEdgeNew)
//                print(" F=${idEdgeNew} (0:${eKnot.id})")
            val newEdge = EdgeTask(
                idEdgeNew,
                -1,
                -1,//резерв на будущее 100826
                TskTypEnm.LINK,
                StatusEnm.ACTIV,
                0, //заполняются
                eKnot.id, //заполняются
                0,          //restDur:Int= 0,//оставшаяся длительность
                0,          //actDur: Int= 0,//Фактическая длительность.
                0,          //rsrvTk: Int= 0,//свободный резерв
                RootData,
                RootData
            )
            lstEdge.add(newEdge)
            idEdgeNew++
        }

        //удираю временные ссылки на PrimTaskGr из поля earlyTask и обнулю его для расчетов
//        eKnot.earlyTask=RootData

        /**
         * Возможно здесь подтянуть фактические даты !!!!!
         * Подбираю фактические даты для узлов созданных из вех
         */
        val tskDscr=lstTaskDscr.firstOrNull{it.idDescr==eKnot.idDescr}
        if (tskDscr==null) continue
        //пропускаю узлы-вехи с отсутствующими фактическими датами
        if (tskDscr.dataActStr<=RootData && tskDscr.dataActFin<=RootData) continue
        //проверяю исполнение ограничения
        if (eKnot.status!=StatusKnot.Finish)
            logAlw(" ${eKnot.id} change status ${eKnot.status.name} to FINSH;")
        eKnot.status=StatusKnot.Finish
        val x =when (tskDscr.type){
            TskTypEnm.Str->
                if (tskDscr.dataActStr < tskDscr.dataActFin) tskDscr.dataActStr else tskDscr.dataActFin
            TskTypEnm.Fin->
                if (tskDscr.dataActStr > tskDscr.dataActFin) tskDscr.dataActStr else tskDscr.dataActFin
            else -> RootData
        }
        if (eKnot.earlyTask!=x) logAlw(" ${eKnot.id} change earlyTask;")
        eKnot.earlyTask=x
        eKnot.lateTask=x
    }//for lstKnot
    /**
     * Навожу МАРАФЕТ с дугами.
     * Просматриваю все дуги на отсутствие предшествующих и последующих узлов
     * Если последователь или предшественник отсутствует, то соединяю связь
     * с первым или нулевым узлом соответственно
     */
    for (eEdge in lstEdge){
        if (eEdge.idDescr<0) continue//пропускаю вновь созданные
        if (eEdge.predId<0) {
//                print(" G=${eEdge.id}")
            eEdge.predId=0
        }
        if (eEdge.succId<0) {
//                print(" H=${eEdge.id}")
            eEdge.succId=1
        }
        /**
         * Подтягиваю фактические даты для дуг и
         * по фактическим датам определяю статус дуги
         */
        val tskDscr=lstTaskDscr.firstOrNull{it.idDescr==eEdge.idDescr}
        if (tskDscr==null) continue
        val dataActStr = tskDscr.dataActStr
        val dataActFin = tskDscr.dataActFin
        when{
            dataActFin>RootData -> {
                eEdge.status=StatusEnm.FINSH
                eEdge.dataFin=dataActFin
                eEdge.dataStr=dataActStr
            }
            dataActStr!=RootData  -> {
                eEdge.status=StatusEnm.PROG
                eEdge.dataStr=dataActStr
            }
            else -> eEdge.status=StatusEnm.ACTIV
        }//when
    }//for lstEdge

    return this
}

/**
 * Слияние двух графов.
 * Параметры: добавляемый граф и пары узлов стыковки,
 * где первый узел - куда пристыковать в исходном графе
 * второй из пары узел стыкуемого графа.
 */
fun ProdjectR.add(grph: ProdjectR, idKnotPairLst: IntArray): Boolean {
    if (grph == null) {
        println(" ERROR forTest.isEdgeRelation() is`Nt init lstEdge")
        return false
    }
    /**
     * Проверяю корректность пар узлов
     */
    if (idKnotPairLst.size % 2 == 1) {
        logAlw(" ERROR no Pair ")
        return false
    }
    if ((idKnotPairLst.size % 2) > grph.lstKnot.size) {
        logAlw(" ERROR size ") //превышение количества замен над самим списком
        return false
    }
    /**
     * Создал заготовку масыва подстановок
     */
    val changLstKnotQ = IntArray(grph.lstKnot.size*2+1-idKnotPairLst.size){-1}
    var j=0 //указатель на элемент changLstKnotQ
    //
    var idKnotNew=0
    /**
     * делаю прозод по узлам
     */
    for (eKnot in grph.lstKnot) {
        val idAdd = eKnot.id    //идентификатор добавляемого узла
        val idDescrAdd = eKnot.idDescr //ИД описания добавляемого узла
        val statAdd = eKnot.status //
        val isDscr = eKnot.idDescr >= 0 //описание присутствует
        //проверяю таблицу стыковки на существование в подгружаемом
        var idSource =-1 //идентификатор в исходном графе
        if (idKnotPairLst.isNotEmpty()){
            var sz = idKnotPairLst.size
            var i=0
            while (i< sz)
                if (idKnotPairLst[i++]==idAdd){
                    idSource=idKnotPairLst[i]
                    break
                } else i+=2
        }//if
        //вернулось парное значение
        //проверяю на существование в исходном массиве
        var sKnotD: Knot?=null
        var sKnotI: Knot?=null
        for (tKot in lstKnot) {
            if (tKot.id == idSource) { sKnotI = tKot; }
            if (isDscr && (idDescrAdd==tKot.idDescr) && (statAdd == tKot.status)) {
                sKnotD =tKot
            }
            if ((sKnotI!=null) && ((sKnotD!=null) or !isDscr)) break
        }//for lstKnot

        /*
        Добавляем узел или используем существующий: если совпало описание
        и/или состоит в списке стыковки, то использую существующий.
        - проверяю на присутствии в списоке;
        - проверяю на совпадение описания; Если совпало,
        то пополняю список заменой на идентификатор исходного,
        если не совпало, то создаю новый идентификатор и добавляю узел.
         */
        when{
            //в списке стыковки нет, описание совпадает - использую существующий
            (idSource<0) && (sKnotD!=null) -> {
                if (eKnot.equals(sKnotD)) {
                    changLstKnotQ[j++] = eKnot.id
                    changLstKnotQ[j++] = sKnotD.id
                }
            }
            //в списке стыковки - использую существующий
            (idSource>=0) && (sKnotI!=null) -> {
                    changLstKnotQ[j++] = eKnot.id
                    changLstKnotQ[j++] = idSource
            }
            //в списке стыковки нет, описание не совпадает - просто добавляем узел
            else -> {
//            (idSource<0) && (sKnotD==null) -> {
                idKnotNew = whatID(lstKnot, idKnotNew)//определяю идентификатор
                lstKnot.add(eKnot.clone(idKnotNew))
                changLstKnotQ[j++]=eKnot.id
                changLstKnotQ[j++]=idKnotNew
            }
        }//when
    }//for grph.lstKnot
    /**
     * Модифицирую дуги добавляемого графа таблицей
     * замен
     */
    val changLstEdge = IntArray(grph.lstEdge.size*2+1){-1}
    j=0
    var predIdNw=-1
    var succIdNw=-1
    var predIdB=-1
    var succIdB=-1
    //проверяю дуги
    var idEdgeNew: Int = 0
    for (eEdge in grph.lstEdge){
        val idAdd = eEdge.id    //идентификатор добавляемого узла
        predIdB=eEdge.predId
        succIdB=eEdge.succId
        predIdNw=-1
        succIdNw=-1
        if (idKnotPairLst.isNotEmpty()){
            val sz = changLstKnotQ.size
            var i=0
            while (i< sz) {
                if (changLstKnotQ[i] == predIdB) predIdNw = changLstKnotQ[i + 1]
                if (changLstKnotQ[i] == succIdB) succIdNw = changLstKnotQ[i + 1]
                if (predIdNw >= 0 && succIdNw >= 0) break
                i += 2
            }//while
        }//if
        idEdgeNew = whatID(lstEdge, idEdgeNew)//определяю идентификатор
        lstEdge.add(eEdge.clone(idEdgeNew,predIdNw,succIdNw))
        changLstEdge[j++] = idEdgeNew //какое стало. по нему ищем
        changLstEdge[j++] = idAdd// какое было - его меняем
    }//for lstEdge
    /**
     * Делаю замену ссылок на логическую дугу
     */
    for (eEdge in grph.lstEdge){
        val sz = changLstEdge.size
        var i=0
        if (eEdge.idEdgeRoot<0) continue
        //проверяю, что дуга из добавленных
        var iAdd=false
        while (i< sz)
            if (changLstEdge[i++]==eEdge.id){
                iAdd=true
                break
            } else i+=2
        if (iAdd) continue
        //нахожу подмену
        i=0
        while (i< sz)
            if (changLstEdge[i++]==eEdge.id){
                eEdge.idEdgeRoot=changLstEdge[i]
                break
            } else i+=2
    }//for lstEdge
    return true
}//fun ProdjectGr.add

/**
 * Выделение из расчетного графа подграфа.
 * Параметры: два списка узлов исходного графа,
 * где в первом списке перечислены узлы после которых
 * находится выделяемые в новый граф дуги.
 * Во втором списке - узды до которых находятся выделяемые дуги.
 */
fun ProdjectR.sub( begKnotLst: IntArray,endKnotLst: IntArray): Boolean {
    if (begKnotLst.isEmpty()) return false
    if (endKnotLst.isEmpty()) return false
    /**
     *
     */




    return true
}
