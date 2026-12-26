package ms67i.graph.entityGr

import ms67i.graph.PrimToGraph.convertConstraintTypeToKnot
import ms67i.graph.entityPubl.TaskDescript
import ms67i.utilits.RootData
import ms67i.primavera.StatusEnm
import ms67i.primavera.StatusKnot
import ms67i.primavera.TskTypEnm
import ms67i.utilits.absolutData

/**
 * Описание проекта содержащего внутри дуги и узлы,
 * имеющего точки связи (начало и окончание) с другими проектами.
 * Характеризуется собственным началом и окончанием.
 * Описание проекта базируется на data class TaskDescript.
 * С внешней стороны проект представляется как дуга и
 * автономно рассчитываться.
 * Создан 081026. взамен ProdjectGr с последней редакцией от 290926
 */
class ProdjectR(
    val descr: TaskDescript
) {
    var lstEdge= ArrayList<EdgeTask>()//список дуг - работ
    var lstKnot= ArrayList<Knot>()//список узлов
        init {
            val id = descr.idDescr
            val (statusKnot, dataConsPrmQ, dataConsSecQ) =
                convertConstraintTypeToKnot(
                    descr.constType,
                    descr.dataConsPrm,
                    descr.dataConsSec,
                    true,
                    descr.status
                )
            val begKnot: Knot = Knot(
                0, id, -2,
                dataConsPrmQ, dataConsSecQ,
                statusKnot,
                descr.dataEarlSt, descr.dataLateSt
            )
            lstKnot.add(begKnot)
            val (statusKnotS, dataConsPrmS, dataConsSecS) =
                convertConstraintTypeToKnot(
                    descr.constType,
                    descr.dataConsPrm,
                    descr.dataConsSec,
                    true,
                    descr.status
                )
            val endKnot: Knot = Knot(
                1, id, -2,
                dataConsPrmS, dataConsSecS,
                statusKnotS,
                descr.dataEarlFn, descr.dataLateFn
            )
            lstKnot.add(endKnot)
    }//init
    /**
     * Установка зависимостей работ от гамака
     * Добавление ссылки idEdgeRoot на базовую работу в список ProdjectGr.lstEdge
     * объектов EdgeTask
     * Первым параметром является идентификатор базовой работы типа TskTypEnm.HUM,
     * вторыми параметрами является перечень идентификаторов объектов EdgeTask
     * ВНЕШНИЙ вызов
     */
    fun addTaskPrimRoot(idR: Int, vararg x: Int): Boolean{
        val tskRoot = this.lstEdge.firstOrNull{it.id==idR}
        if (tskRoot==null){
            println("identification Root ${idR} is NOT in lstEdge")
            return false
        }
        var rez: Boolean=true
        if (tskRoot.type!=TskTypEnm.HUM) println("EdgeTask Root isNOT type HUMMAK")
        for (i: Int in x) {
            val tsk = this.lstEdge.firstOrNull{it.id==i}
            if (tsk==null){
                println("identification ${i} is NOT in lstEdge")
                rez=false
                continue
            }
            tsk.idEdgeRoot=idR
        }//for
        return rez
    }//addTaskPrimRoot
    /**
     * Расчет начальной даты на основе данных из описания
     * нахожу самую поездную дату для расчета вперед
     */
    fun calculateStartData(dateDat:Int): Int{
        var rez = absolutData(dateDat)
        val plan = absolutData(this.descr.dataPlanSt)
        rez = if (rez < this.descr.dataActStr) this.descr.dataActStr else rez
        rez = if (rez < plan) plan else rez
        if (this.descr.dataConsSec<= RootData && this.descr.dataConsPrm<= RootData  ) return rez
        rez = if (rez < this.descr.dataConsSec) this.descr.dataConsSec else rez
        return rez
    }//calculateStartData
    /**
     * Расчет поздней даты на основе данных из описания
     * нахожу самую поездную дату для расчета назад
     */
    fun calculateLateDataEnd(): Int{
        var rez = this.descr.dataEarlFn
        val plan = absolutData(this.descr.dataPlanFn)
        //устанавливаю плановое окончание
        rez = if ( rez < plan) plan else rez
        rez = if (rez < this.descr.dataLateFn) this.descr.dataLateFn else rez
        if (this.descr.dataConsSec<= RootData && this.descr.dataConsPrm<= RootData  ) return rez
        println(">>> calculateLateDataEnd ++++")
        //не раньше
        rez = if (rez < this.descr.dataConsSec) this.descr.dataConsSec else rez
        //не позже
        rez = if (this.descr.dataConsPrm>RootData) this.descr.dataConsPrm else rez
        return rez
    }
    /**
     * Расчет выполняется относительно нулевого узла в относительных единицах
     * begKnot.earlyTask — внешняя дата начала проекта
     * endKnot.earlyTask — получившаяся при прямом расчете дата окончания проекта
     * begKnot.lateTask — получившаяся при обратном расчете дата начала проекта
     * endKnot.lateTask — внешняя дата окончания проекта
     * Дата ограничений задействуется если они ломают логику и устанавливают начало и окончание проекта.
     * rootEdge.dataFin — расчетная дата дат для незавершенных работ.
     * rootEdge.dataStr — фактическое начало
     * При отсутствии указанной дата дат — используется текущая дата.
     * rootEdge.restDur — получается как разница ранних дат окончания и начала
     * Результат: ИСТИНА, если расчет выполнился полностью
     * ВНЕШНИЙ вызов
     */
    fun calculate(dateDat:Int = 0): Boolean{
        println("> calculate")
        if (this.lstEdge.isEmpty()) {
            println("lstEdge is Not initialize");return false}
        if (this.lstKnot.isEmpty()) {
            println("lstKnot is Not initialize");return false}
        var countChange: Int    //количество изменений
        var countSteep: Int=0   //количество проходов
        var countChangeOLD: Int=0//количество предыдущих изменений
        var steep: Int=0
        /**
         * Определяю начало проекта
         * устанавливаю время старта через нулевой узел по данным описания
         */
        lstKnot[0].earlyTask=calculateStartData(dateDat)
        /**
         * Создание списка "гамаков" с логическими условиями
         */
        val lstEffort = kotlin.collections.HashMap<Int, Boolean>(/* initialCapacity = */ 10)
        for (itmEdge in lstEdge){
            if (itmEdge.type==TskTypEnm.HUM) lstEffort.put(itmEdge.id,true)
        }
        /**
         * Устанавливаю ранние дата по наличию ограничений
         * жесткое начало, на дату и не раньше чем.
         */
        for (itmKnot in lstKnot){
            if (itmKnot.constDataPrm>RootData) itmKnot.earlyTask=itmKnot.constDataPrm
        }
        //делаю проход вперед
        do {
            print(" $steep: $countChangeOLD (")

            countChange=0
            for (itmEdge in lstEdge){
                val prKnot=lstKnot[itmEdge.predId]
                val suKnot=lstKnot[itmEdge.succId]
                val isNormal = lstEffort[itmEdge.idEdgeRoot]?:true
                /**
                 * Вычисление вперед. Передаются ссылки на узел начал,
                 * узел окончания и ссылка дугу.
                 * Возвращает ИСТИНА, если произошли изменения
                 */
                if (calculateAhead(prKnot,suKnot,itmEdge,isNormal)) countChange++
                /**
                 * Корректирую статус гамака по результату
                 */
                if (itmEdge.type==TskTypEnm.HUM){
                    if (itmEdge.status != StatusEnm.INACT) lstEffort[itmEdge.id]=true
                    else lstEffort[itmEdge.id]=false
                }
            }//for lstEdge
            print(") $countChange; ")
            //проверяю на несходимость
            if (countChangeOLD==countChange) countSteep++
            steep++
            if (steep>3) break //for Test
            countChangeOLD=countChange
        } while ((countChange>0) and (countSteep<1))
        println("\nsteep Ahead $steep ( ${countSteep})")
        if (countSteep>6) return false
        //фиксирую окончание в описании
        this.descr.dataEarlFn=lstKnot[1].earlyTask
//        endKnot.earlyTask=lstKnot[1].earlyTask
        /**
         * Подготавливаю поздние даты к расчету назад
         */
        val endData: Int = calculateLateDataEnd()
//        println(">>>> ${this.descr.dataEarlFn} endData: ${endData}")

        for (itmKnot in lstKnot){ itmKnot.lateTask=endData }
        //расчет назад
        do {
            print(" $steep: $countChangeOLD (")
            countChange=0
            for (itmEdge in lstEdge){
                val prKnot=lstKnot[itmEdge.predId]
                val suKnot=lstKnot[itmEdge.succId]
                if (calculateBack(prKnot,suKnot,itmEdge))
                    countChange++
            }//for lstEdge
            print(") $countChange; ")
            //проверяю на несходимость
            if (countChangeOLD==countChange) countSteep++
            steep++
//            if (steep>3) break //for Test
            countChangeOLD=countChange
        } while ((countChange>0) and (countSteep<1))
        println("\nsteep Back $steep ( ${countSteep})")
        if (countSteep>6) return false
        //фиксирую расчетное начало в описании
        this.descr.dataLateSt=lstKnot[0].lateTask
        //расчет свободного резерва
        for (itmEdge in lstEdge){
            val prKn=lstKnot[itmEdge.predId]
            val suKn=lstKnot[itmEdge.succId]
            calculateFreeFloat(prKn,suKn,itmEdge)
        }//for lstEdge
        /**
         * Расчет оставшейся длительности проекта
         */
        this.descr.durationRem=lstKnot[1].earlyTask-lstKnot[0].lateTask
        /**
         * Расчет свободного резерва проекта
         */
        this.descr.freeFloat=lstKnot[0].lateTask-lstKnot[0].earlyTask
        return true
    }//calculate
}//class ProdjectGr

/**
 * Расчет вперед. Изменению подлежит следующий узел: изменяю earlyTask и
 * меняю статус, если он не Active.
 * Длительность беру в зависимости от типа. Для Str и Fin она может обнуляться,
 * в зависимости от логического значения. Логическое значение определяется по
 * типу дуги, на которую ссылается idEdgeRoot. Для HUM =ИСТИНА, TskR = ЛОЖ.
 * Для остальных типов дуг логическое значение соответствует ИСТИНА.
 * Дуги типа WB, HUM, TskR=HUM в расчете не участвуют.
 * В зависимости от статуса узла prKnot меняется типы с HUM на TskR
 * Исходные данные: предшествующий узел, последующий узел, текущая дуга.
 * Результат: ИСТИНА, если изменились данные в ячейки узла.
 * Вызывается локально fun calculate line 127
 */
fun calculateAhead(prKnot: Knot, suKnot: Knot, itmEdge: EdgeTask, isActiv: Boolean=true): Boolean{
    var isAct=itmEdge.idEdgeRoot<0
    when(itmEdge.type){
        TskTypEnm.WB -> return false
        TskTypEnm.HUM ->{//проверяю предшествующий узел (узел уже сформирован)

//            if ((prKnot.status == StatusKnot.AcMnIn)or(prKnot.status == StatusKnot.ActInf)){
            if ((prKnot.idPrimTaskGr==0)){
                print(" HUMMAR-NO ")
                if (itmEdge.status==StatusEnm.INACT) return false
                itmEdge.status=StatusEnm.INACT
                return true
            }
            print(" HUMMAR-OK ")
            if (itmEdge.status!=StatusEnm.INACT) return false
            itmEdge.status=StatusEnm.ACTIV
            return true
        }
        TskTypEnm.Task -> {
            if (!isAct) if (!isActiv) itmEdge.status = StatusEnm.INACT
                                else itmEdge.status = StatusEnm.ACTIV
            isAct = isAct or isActiv
        }
        TskTypEnm.TskR -> {
            if (!isAct) if (isActiv) itmEdge.status = StatusEnm.INACT
            else itmEdge.status = StatusEnm.ACTIV
            isAct = isAct or (!isActiv)
        }
        else -> {}
    }
    //игнорирую расчет для завершенных
    if (suKnot.status.isFinish) return false
    /**
     * Определяю приращение по логике
     * для Task длительность не ноль при isActiv=ИСТИНА либо itmEdge.idEdgeRoot<0
     * для TskR длительность не ноль при isActiv=ЛОЖ либо itmEdge.idEdgeRoot<0
     */
    val delta = if (isAct) itmEdge.restDur else 0
    //рассчитываю временную точку следующего узла
    var newData: Int = prKnot.earlyTask+ delta
    when{
        (suKnot.constDataPrm<=RootData)&&(suKnot.constDataSec<=RootData) -> {//без ограничений
        }

        ((suKnot.status==StatusKnot.AcMnSt) or (suKnot.status==StatusKnot.AcMnFn)) ->{
//            suKnot.status=if (newData<suKnot.constDataPrm) StatusKnot.AcMnWh else StatusKnot.AcMnIn
            suKnot.idPrimTaskGr=if (newData<suKnot.constDataPrm) 1 else 0
            newData = suKnot.constDataPrm //жестко на дату
            print("---Mandatory")
        }

        (suKnot.constDataSec>RootData)or(suKnot.constDataPrm==suKnot.constDataSec) -> {//не раньше, жестко, на дату
//            suKnot.status=if (newData<suKnot.constDataSec) StatusKnot.ActWth else StatusKnot.ActInf
            suKnot.idPrimTaskGr=if (newData<suKnot.constDataPrm) 1 else 0
            newData = if (newData < suKnot.constDataSec) suKnot.constDataSec else newData
            print("---After")
        }

        (suKnot.constDataPrm>RootData)&&(suKnot.constDataSec<RootData) -> {//не позже
//            suKnot.status=if (newData<suKnot.constDataPrm) StatusKnot.ActWth else StatusKnot.ActInf
            suKnot.idPrimTaskGr=if (newData<suKnot.constDataPrm) 1 else 0
            print("---Before")
        }

        (suKnot.constDataPrm > suKnot.constDataSec) ->{//В диапазоне
//            suKnot.status=if ((newData > suKnot.constDataPrm) && (newData < suKnot.constDataSec)) StatusKnot.AcMnWh else StatusKnot.AcMnIn
            suKnot.idPrimTaskGr=if ((newData > suKnot.constDataPrm) && (newData < suKnot.constDataSec)) 1 else 0
        }
        (suKnot.constDataPrm < suKnot.constDataSec) ->{//Вне диапазона
//            suKnot.status=if ((newData < suKnot.constDataPrm) or (newData > suKnot.constDataSec)) StatusKnot.AcMnWh else StatusKnot.AcMnIn
            suKnot.idPrimTaskGr=if ((newData < suKnot.constDataPrm) or (newData > suKnot.constDataSec)) 1 else 0
        }
    }//when
    //определяю изменение в дате следующего узла - результат функции, заношу раннюю дату
    if(newData>suKnot.earlyTask){
//        print(" $x")
        suKnot.earlyTask=newData
        return true } else return false
}//calculateAhead

/**
 * Расчет назад.
 * Исходные данные: предшествующий узел, последующий узел, текущая дуга.
 * Результат: ИСТИНА, если изменились данные в ячейки узла.
 */
fun calculateBack(prKnot: Knot, suKnot: Knot, itmEdge: EdgeTask, isActiv: Boolean=true): Boolean{
    if (prKnot.status.isFinish) return false //обхожу завершенные
    when(itmEdge.type){
        TskTypEnm.WB, TskTypEnm.HUM -> return false
        else -> {}//else
    }//when

    val b = (itmEdge.idEdgeRoot<0) or (isActiv && (itmEdge.type==TskTypEnm.Task)) or (!isActiv && (itmEdge.type==TskTypEnm.TskR))
    val delta = if (b) itmEdge.restDur else 0
    val newData: Int = suKnot.lateTask- delta
    if(newData<prKnot.lateTask){
//        print(" $x")
        prKnot.lateTask=newData
        return true } else return false
}//calculateBack
/**
 * Расчет свободного резерва Free Float
 * R С (i, j) = t Р (j) – t Р (i) – t (i, j)
 * Где:
 * R С (i, j) — свободный резерв работы;
 * t Р (i) — ранний срок наступления начального события работы;
 * t Р (j) — ранний срок наступления конечного события работы;
 * t (i, j) — продолжительность работы (i, j).
 */
fun calculateFreeFloat(prKnot: Knot, suKnot: Knot, itmEdge: EdgeTask){
    when(itmEdge.type) {
        TskTypEnm.WB, TskTypEnm.HUM ->{
            itmEdge.restDur= suKnot.earlyTask - prKnot.earlyTask
            itmEdge.rsrvTk = suKnot.lateTask -suKnot.earlyTask
        }
        else-> itmEdge.rsrvTk = suKnot.earlyTask - prKnot.earlyTask - itmEdge.restDur
    }//when
}//calculateFreeFloat
//Total Float