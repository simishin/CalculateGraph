package ms67i.Graph

import ms67i.Graph.entityGr.EdgeTask
import ms67i.Graph.entityGr.Knot
import ms67i.Graph.entityGr.ProdjectR
import ms67i.Graph.entityPubl.TaskDescript
import ms67i.Primavera.ConstraintTypEnm
import ms67i.Primavera.PrimConvert.lstReltGr
import ms67i.Primavera.PrimConvert.lstTaskGr
import ms67i.Primavera.PrimConvert.prdId
import ms67i.Primavera.PrimConvert.susId
import ms67i.Primavera.PrimStringToInt.lstTaskDscr
import ms67i.utilits.RootData
import ms67i.Primavera.StatusEnm
import ms67i.Primavera.StatusKnot
import ms67i.Primavera.TskTypEnm
import ms67i.Primavera.whatID
import ms67i.utilits.LoggerMs67i.logAlw
import ms67i.utilits.prnLog

/**
 * Преобразование графика формата примаверы в классический вид
 * Создан 170726
 * 100926) преобразован с учетом class ProdjectGr
 */
object PrimToGraph {
    /**
     * Преобразование lstTaskGr и lstReltGr объектов PrimTaskGr
     * и связей и виде Long в списки lstEdge(дуг) и lstKnot(узлов)
     * объектов EdgeTask и Knot.
     * На первом проходе создаю объекты.
     * На втором фиксирую связи и разбиваю связь между PrimTaskGr
     * один к одному.
     * Делаю попытку отказаться от идентификаторов перейдя
     * на порядковый номер в списке.
     * ВНЕШНИЙ вызов
     */
    fun convertPrimaveraFormatToGraphD(dsr: TaskDescript):ProdjectR{
        /**
         * Определяю статус декомпозируемой дуги (выполняется или нет)
         */
//        val isBegin: Boolean=(itmPrj.begKnot.status.ordinal>4) or (itmPrj.rootEdge.status.ordinal>1)
        /**
         * Создаю первый и последний узел на основе узлов начала и окончания декомпозируемой дуги
         */
        var idKnotNew = 2 //новый идентификатор узла
//        itmPrj.lstKnot.add( Knot(
//            idKnotNew++,        //Идентификатор узла
//            0,     //Не изменять. Участвует в фильтре создания концевых связей
//            itmPrj.rootEdge.id,//Идентификатор базовой работы
//            itmPrj.begKnot.constDataPrm,    //абсолютная дата ограничения (ранняя)
//            itmPrj.begKnot.constDataSec,    //абсолютная дата ограничения (поздняя)
//            itmPrj.begKnot.status,          //status: StatusKnot
//            RootData,            //earlyTask: Int
//            itmPrj.begKnot.lateTask         //lateTask: Int
//        ) )
//
//        itmPrj.lstKnot.add( Knot(
//            idKnotNew++, //Идентификатор узла
//            0, //Не изменять. Участвует в фильтре создания концевых связей
//            itmPrj.rootEdge.id,//Идентификатор базовой работы
//            itmPrj.endKnot.constDataPrm,    //абсолютная дата ограничения (ранняя)
//            itmPrj.endKnot.constDataSec,    //абсолютная дата ограничения (поздняя)
//            itmPrj.endKnot.status,          //status: StatusKnot
//            RootData,            //earlyTask: Int
//            itmPrj.endKnot.lateTask         //lateTask: Int
//        ) )
//        idKnotNew+=30 //использовался для отладки

        val itmPrj = ProdjectR(dsr)

        prnLog("\n> convertPrimaveraFormatToGraph: idKnotMax=$idKnotNew ")

        var idEdgeNew = 0       //новый идентификатор дуги-работы
        var dataStrLateFakt=-1  //для поиска поздней даты фактического начала
        var isProgress=false    //работа начата (флаг для вехи=узла)
        /**
         * В цикл по работам определяю являться она вехой или заданием.
         * Если веха, то создаю узел, если задание, то создаю дугу.
         * Если работа имеет ограничение и является заданием, то дополнительно
         * создаю узлы и накладываю на них ограничения.
         * Если работа имеет ограничение и является вехой, то накладываю на нее ограничение.
         * Object PrimConvert: lstTaskGr = ArrayList<PrimTaskGr>()
         * Ограничения в виде вех сформированы в object PrimConvert.addTaskGr(e: TaskDescript)
         * которая вызывается из object PrimConvert fun initListTaskGr(p: PrimUser?)
         */
        for (eTsk in lstTaskGr) {//цикл по работам
//print("\n?> ${eTsk.id} ${eTsk.idDescr}")
            val tskDscr=lstTaskDscr.firstOrNull{it.idDescr==eTsk.idDescr}
            /**
             * Определяю статус конвертируемой работы (в процессе выполнения или нет)
             * Не помню зачем!!!
             * Нахожу поездную дату фактического начала dataStrLateFakt
             */
            isProgress=false //работа начата
            if (tskDscr!=null)
            if(tskDscr.status != StatusEnm.WAIT){//определяю статус работы
                if (tskDscr.dataActStr>dataStrLateFakt) dataStrLateFakt = tskDscr.dataActStr
//                if (tskDscr.dataStart>dataStrLateFakt) dataStrLateFakt = tskDscr.dataStart
                isProgress=true //работа начата
            }
            /**
             * Определяю являться работа заданием или вехой и соответственно создаю либо дугу или узел
             */
            if (eTsk.type.eg){//создаю дугу
                idEdgeNew = whatID(itmPrj.lstEdge, idEdgeNew)//определяю идентификатор

                val newEdge:EdgeTask = when(eTsk.type){
                    TskTypEnm.LINK, TskTypEnm.LAG->EdgeTask(
                        idEdgeNew,      //id: Int,//идентификатор дуги,
                        -1,   //idDescr: Int,//ссылка на базовый Task
                        -1, //резерв на будущее 100826 //idEdgeRoot: Int,
                        eTsk.type,     //type: TskTypEnm, // тип дуги
                        StatusEnm.ACTIV, //status: StatusEnm
                        -1, //заполняются на следующем шаге predId: Int=-1,//идентификатор узла начала
                        -1, //заполняются на следующем шаге succId: Int=-1,//идентификатор узла окончания
                        eTsk.restDur,  //restDur:Int= 0,//оставшаяся длительность
                        -1,//actDur: Int= 0,//Фактическая длительность
                        eTsk.id, //временная ссылка на идентификатор PrimTaskGr НЕ УДАЛЯТЬ !!!!!
                        RootData,  //dataStr:Int= 0,//ранняя или фактическая дата начала
                        RootData  //dataFin:Int=-1,//Поздняя или фактическая дата окончания.
                    )
                    TskTypEnm.HUM, TskTypEnm.WB->EdgeTask(
                        idEdgeNew,      //id: Int,//идентификатор дуги,
                        eTsk.idDescr,   //idDescr: Int,//ссылка на базовый Task
                        -1, //резерв на будущее 100826 //idEdgeRoot: Int,
                        eTsk.type,     //type: TskTypEnm, // тип дуги
                        tskDscr?.status ?: StatusEnm.ACTIV, //status: StatusEnm
                        -1, //заполняются на следующем шаге predId: Int=-1,//идентификатор узла начала
                        -1, //заполняются на следующем шаге succId: Int=-1,//идентификатор узла окончания
                        tskDscr?.durationRem ?: 0,  //restDur:Int= 0,//оставшаяся длительность
                        -1,//actDur: Int= 0,//Фактическая длительность
                        eTsk.id, //временная ссылка на идентификатор PrimTaskGr НЕ УДАЛЯТЬ !!!!!
                        RootData,  //dataStr:Int= 0,//ранняя или фактическая дата начала
                        RootData  //dataFin:Int=-1,//Поздняя или фактическая дата окончания.
                    )
                    else -> EdgeTask(
                        idEdgeNew,      //id: Int,//идентификатор дуги,
                        eTsk.idDescr,   //idDescr: Int,//ссылка на базовый Task
                        -1, //резерв на будущее 100826 //idEdgeRoot: Int,
                        eTsk.type,     //type: TskTypEnm, // тип дуги
                        tskDscr?.status ?: StatusEnm.ACTIV, //status: StatusEnm
                        -1, //заполняются на следующем шаге predId: Int=-1,//идентификатор узла начала
                        -1, //заполняются на следующем шаге succId: Int=-1,//идентификатор узла окончания
                        tskDscr?.durationRem ?: 0,  //restDur:Int= 0,//оставшаяся длительность
                        -1,//actDur: Int= 0,//Фактическая длительность
                        eTsk.id, //временная ссылка на идентификатор PrimTaskGr НЕ УДАЛЯТЬ !!!!!
                        tskDscr?.dataActStr ?:RootData,  //dataStr:Int= 0,//ранняя или фактическая дата начала
                        tskDscr?.dataActFin ?:RootData  //dataFin:Int=-1,//Поздняя или фактическая дата окончания.
                    )
                }//when
                itmPrj.lstEdge.add(newEdge)
                eTsk.idPrdRl=idEdgeNew
                eTsk.idSucRl=-1
//                print(" (=${idEdgeNew}) ${eTsk.type.name}")
                idEdgeNew++
            }else{//иначе создаю узел,
                /**
                 * Создаю узел на основе вехи с сохранением ссылки на идентификатор PrimTaskGr
                 */
                //определяю идентификатор
                idKnotNew = whatID(itmPrj.lstKnot, idKnotNew)
                //конвертирую ограничение
                var eKnot: Knot
                if (tskDscr==null){
                    eKnot=(Knot(
                        idKnotNew,  //Идентификатор узла
                        eTsk.idDescr,//Идентификатор базовой работы ??????????????????
                        eTsk.id,    //ссылка на идентификатор PrimTaskGr
                        -1,         //абсолютная дата ограничения (ранняя)
                        -1,         //абсолютная дата ограничения (поздняя)
                        StatusKnot.Active,
                        eTsk.id,    //временная ссылка на идентификатор PrimTaskGr
                        RootData
                    ))
                }else{
                    val (statusKnot, dataConsPrmQ, dataConsSecQ) =
                        convertConstraintTypeToKnot(
                            tskDscr.constType,
                            tskDscr.dataConsPrm,
                            tskDscr.dataConsSec,
                            (eTsk.type == TskTypEnm.Str),
                            tskDscr.status
                        )
                    eKnot=(Knot(
                        idKnotNew,
                        eTsk.idDescr,
                        eTsk.id, //ссылка на идентификатор PrimTaskGr
                        dataConsPrmQ,
                        dataConsSecQ,
                        statusKnot,
                        RootData, //временная ссылка на идентификатор PrimTaskGr
                        RootData
                    ))
                }//else
                itmPrj.lstKnot.add(eKnot)
                eTsk.idPrdRl=-1
                eTsk.idSucRl=idKnotNew
//                print(" (*${idKnotNew}) ${eKnot.status.name}")
                idKnotNew++
            }//else Knot
        }//цикл по работам for lstTaskId
//        println("")
//        for (x in itmPrj.lstEdge) x.prn()
        //--------------------------------------------------------------
        /**
         * В цикле по зависимостям определяю количество связей к работе
         * и если их больше одной добавляю узел.
         * Определю являться ли зависимая работа вехой или заданием
         * Если соседние работы являются заданиями, то между ними вставляю узел
         */
        prnLog("\nlstReltGr\n ")
        val lstEdgeDp = ArrayList<EdgeTask>() //временный список для подгруздки к основному

        for (eRel in lstReltGr) {//цикл по зависимостям
            /**
             * Выделяю из Long идентификаторы PrimTaskGr предшественника и последователя
             */
            val pridTs=prdId(eRel)// идентификатор PrimTaskGr
            val suidTs=susId(eRel)// идентификатор PrimTaskGr
            /**
             * Нахожу объекты дуг соответствующих предшественнику и последователю
             */
            var prEdgt: EdgeTask?=null
            var suEdgt: EdgeTask?=null
            for (eEdge in itmPrj.lstEdge){
                if (eEdge.rsrvTk==pridTs) prEdgt=eEdge
                if (eEdge.rsrvTk==suidTs) suEdgt=eEdge
                if (prEdgt!=null && suEdgt!=null) break
            }
            //анализ по типам объектов предшественника и последователя
//            print(prnRelat(eRel)+" ${prEdgt?.rsrvTk}: ${prEdgt?.type?.ordinal}  ${suEdgt?.rsrvTk}: ${suEdgt?.type?.name} \t")
            when {
                ((prEdgt!=null) and (suEdgt!=null)) ->{
                    //предшественник и последователь являются дугами - создаю узел
                    idKnotNew = whatID(itmPrj.lstKnot, idKnotNew)
                    val newKN = Knot(
                        idKnotNew,
                        -1,
                        -1,
//                        ConstraintTypEnm.NOT,
                        -1,
                        -1,
//                        StatusEnm.ACTIV,
                        StatusKnot.Active,
                        RootData,
                        RootData
                    )//predId succId
                    itmPrj.lstKnot.add(newKN)
                    prEdgt!!.succId = idKnotNew
                    suEdgt!!.predId = idKnotNew
//            print(" ==A* $idKnotNew [${prEdgt!!.id}, ${suEdgt!!.id}]")
                    idKnotNew++
                }
                //предшественник является узлом, а последователь дугой
                ((prEdgt==null) and (suEdgt!=null)) ->{
                    val predId=itmPrj.lstKnot.firstOrNull { it.idPrimTaskGr== pridTs}?.id?:-2
                    suEdgt!!.predId=predId
//            print(" *=B [${pridTs}]= ${predId}* ${suEdgt!!.id}=")
                }
                //предшественник является дугой, а последователь узлом
                ((prEdgt!=null) and (suEdgt==null)) ->{
                    val succId=itmPrj.lstKnot.firstOrNull { it.idPrimTaskGr== suidTs}?.id?:-2
                    prEdgt!!.succId= succId
//            print(" =*C [${suidTs}]= ${ prEdgt!!.id}= ${succId}*")
                }
                //предшественник и последователь являются узлами - создаю дугу
                ((prEdgt==null) and (suEdgt==null)) ->{
                    idEdgeNew = whatID(itmPrj.lstEdge, idEdgeNew)
                    val predId =itmPrj.lstKnot.firstOrNull { it.idPrimTaskGr== pridTs}?.id?:-2
                    val succId = itmPrj.lstKnot.firstOrNull { it.idPrimTaskGr== suidTs}?.id?:-2
                    val newEdge = EdgeTask(
                        idEdgeNew,  //id: Int
                        -1,         //idDescr: Int
                        -1,         //idEdgeRoot: Int,//ссылка логическую - дугу
                        TskTypEnm.LINK, //type: TskTypEnm
                        StatusEnm.ACTIV,// status: StatusEnm
                        itmPrj.lstKnot.firstOrNull { it.idPrimTaskGr== pridTs}?.id?:-2, //заполняются
                        itmPrj.lstKnot.firstOrNull { it.idPrimTaskGr== suidTs}?.id?:-2, //заполняются
                        0,          //restDur:Int= 0,//оставшаяся длительность
                        0,          //actDur: Int= 0,//Фактическая длительность.
                        0,          //rsrvTk: Int= 0,//свободный резерв
                        RootData,   //dataStr:Int
                        RootData    //dataFin:Int
                    )
//                    print(" **D=${idEdgeNew} (${predId}:${succId})")
                    lstEdgeDp.add(newEdge)//добавляю во временный, чтоб не сбивать основной
                    idEdgeNew++
                }
            }//when
//    println("  ~")
        }//for lstRelatId
        //добавляю временный в основной
        itmPrj.lstEdge.addAll(lstEdgeDp)
        //--------------------------------------------------------------------------
//        itmPrj.normalize() //замена всего последующего куска кода от 061026

        /**
         * Навожу МАРАФЕТ с узлами.
         * Просматриваю все узлы на отсутствие предшествующих и последующих дуг-работ
         * Если последователь или предшественник отсутствует, то соединяю х дугой с
         * первым или нулевым узлом соответственно
         */
        var isPr: Boolean
        var isSu: Boolean
        for (i in itmPrj.lstKnot.indices) {
            if (i<2) continue //пропускаю стандартные
            val  eKnot = itmPrj.lstKnot[i]

            //подготавливаю логическую переменную
            if (eKnot.constDataPrm<0 && eKnot.constDataSec<0 ) eKnot.idPrimTaskGr=-1
            else eKnot.idPrimTaskGr=1
            if (eKnot.idDescr<0) continue//Пропускаю вновь созданные.
            //Проверяю на существование предшествующей и последующей работы
            isPr=false //проверка существования предшественника
            isSu=false //проверка существования последователя
            for (eEdge in itmPrj.lstEdge){
                if (eEdge.succId==eKnot.id) isSu=true
                if (eEdge.predId==eKnot.id) isPr=true
                if (isPr and isSu) break
            }//for lstEdge
            if (!isPr){ //проверка существования предшественника
                //создаю связку - последователя с первым узлом
                idEdgeNew = whatID(itmPrj.lstEdge, idEdgeNew)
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
                itmPrj.lstEdge.add(newEdge)
                idEdgeNew++
            }
            if (!isSu){ //проверка существования последователя
                //создаю связку - предшественника с нулевым узлом

                idEdgeNew = whatID(itmPrj.lstEdge, idEdgeNew)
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
                itmPrj.lstEdge.add(newEdge)
                idEdgeNew++
            }
//            println("%")
            //удираю временные ссылки на PrimTaskGr из поля earlyTask и обнулю его для расчетов
            eKnot.earlyTask=RootData
//            eKnot.idPrimTaskGr=-1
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
        for (eEdge in itmPrj.lstEdge){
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
//        println("$")
        return itmPrj
    }//convertPrimaveraFormatToGraph =========================================

    /**
     * Варианты состояния узла с учетом действия ограничения:
     * Mandatory Обязательный, на дату= constDataPrm=constDataSec;
     * On or Before в или ранее= constDataPrm= x constDataSec= -1;
     * On or After	в или после= constDataPrm=-1 constDataSec= x;
     * в диапазоне=	constDataPrm > constDataSec;
     * вне диапазона= constDataPrm < constDataSec.
     * Вызывается локально fun convertPrimaveraFormatToGraph line 185
     */
    fun convertConstraintTypeToKnot(
        type:ConstraintTypEnm,
        dataConsPrm: Int,
        dataConsSec: Int,
        isStart: Boolean,
        status:StatusEnm=StatusEnm.ACTIV):Triple<StatusKnot,Int,Int> {
        //для вехи начала
        if (isStart) when(type){
            //1 Mandatory
            ConstraintTypEnm.SMAN-> return Triple(if (status!=StatusEnm.FINSH) StatusKnot.AcMnSt else StatusKnot.FinStr,dataConsPrm,dataConsPrm)
            //2 On
            ConstraintTypEnm.SALL-> return Triple(if (status!=StatusEnm.FINSH) StatusKnot.ActStr else StatusKnot.FinStr,dataConsPrm,dataConsPrm)
            //3 On or Before
            ConstraintTypEnm.SBEF-> return Triple(if (status!=StatusEnm.FINSH) StatusKnot.ActStr else StatusKnot.FinStr,dataConsPrm,-1)
            //4 On or After
            ConstraintTypEnm.SAFT-> return Triple(if (status!=StatusEnm.FINSH) StatusKnot.ActStr else StatusKnot.FinStr, -1,dataConsPrm)
            //5 Mandatory Обязательная

            //10 As Late As Possible + Start On or Before Начните с или до
            ConstraintTypEnm.LTSB-> return Triple(if (status!=StatusEnm.FINSH) StatusKnot.ActStr else StatusKnot.FinStr,dataConsPrm,-1)

            //12 Start On or Before + Start On or After
            ConstraintTypEnm.SBSA-> return Triple(if (status!=StatusEnm.FINSH) StatusKnot.ActStr else StatusKnot.FinStr,dataConsPrm,dataConsSec)
            //13 Start On or Before + Finish On or After
            ConstraintTypEnm.SBFA-> return Triple(if (status!=StatusEnm.FINSH) StatusKnot.ActStr else StatusKnot.FinStr,dataConsPrm,-1)
            //14 Start On or After + Start On or Before
            ConstraintTypEnm.SASB-> return Triple(if (status!=StatusEnm.FINSH) StatusKnot.ActStr else StatusKnot.FinStr,dataConsPrm,dataConsSec)
            //15 Start On or After + Finish On or Before
            ConstraintTypEnm.SAFB-> return Triple(if (status!=StatusEnm.FINSH) StatusKnot.ActStr else StatusKnot.FinStr,-1, dataConsPrm)
            //16 Finish On or Before + Start On or After
            ConstraintTypEnm.FBSA-> return Triple(if (status!=StatusEnm.FINSH) StatusKnot.ActStr else StatusKnot.FinStr,-1,dataConsSec)

            //18 Finish On or After + Start On or Before
            ConstraintTypEnm.FASB-> return Triple(if (status!=StatusEnm.FINSH) StatusKnot.ActStr else StatusKnot.FinStr,dataConsSec,-1)

            else -> return Triple(if (status!=StatusEnm.FINSH) StatusKnot.ActStr else StatusKnot.FinStr,-1,-1)
        }//when
        //для вехи конца
        else when(type){

            //5 Mandatory Обязательная
            ConstraintTypEnm.FMAN-> return Triple(if (status==StatusEnm.FINSH) StatusKnot.FinFin else StatusKnot.AcMnFn,dataConsPrm,dataConsSec)
            //6 On Закончите на
            ConstraintTypEnm.FALL-> return Triple(if (status==StatusEnm.FINSH) StatusKnot.FinFin else StatusKnot.ActFin,dataConsPrm,dataConsPrm)
            //7 On or Before Закончите прямо сейчас или раньше
            ConstraintTypEnm.FBEF-> return Triple(if (status==StatusEnm.FINSH) StatusKnot.FinFin else StatusKnot.ActFin,dataConsPrm,-1)
            //8 On or After Закончить до или после
            ConstraintTypEnm.FAFT-> return Triple(if (status==StatusEnm.FINSH) StatusKnot.FinFin else StatusKnot.ActFin,-1,dataConsPrm)

            //11 As Late As Possible + Finish On or Before Закончите прямо сейчас или раньше
            ConstraintTypEnm.LTFB-> return Triple(if (status==StatusEnm.FINSH) StatusKnot.FinFin else StatusKnot.ActFin,dataConsPrm,-1)
            //12 Start On or Before + Start On or After
            ConstraintTypEnm.SBSA-> return Triple(if (status==StatusEnm.FINSH) StatusKnot.FinFin else StatusKnot.ActFin,-1,dataConsPrm)
            //13 Start On or Before + Finish On or After
            ConstraintTypEnm.SBFA-> return Triple(if (status==StatusEnm.FINSH) StatusKnot.FinFin else StatusKnot.ActFin,-1,dataConsSec)

            //15 Start On or After + Finish On or Before
            ConstraintTypEnm.SAFB-> return Triple(if (status==StatusEnm.FINSH) StatusKnot.FinFin else StatusKnot.ActFin,dataConsSec, -1)
            //16 Finish On or Before + Start On or After
            ConstraintTypEnm.FBSA-> return Triple(if (status==StatusEnm.FINSH) StatusKnot.FinFin else StatusKnot.ActFin,dataConsPrm,-1)
            //17 Finish On or Before + Finish On or After
            ConstraintTypEnm.FBFA-> return Triple(if (status==StatusEnm.FINSH) StatusKnot.FinFin else StatusKnot.ActFin,dataConsPrm,dataConsSec)
            //18 Finish On or After + Start On or Before
            ConstraintTypEnm.FASB-> return Triple(if (status==StatusEnm.FINSH) StatusKnot.FinFin else StatusKnot.ActFin,-1, dataConsPrm)
            //19 Finish On or After + Finish On or Before
            ConstraintTypEnm.FAFB-> return Triple(if (status==StatusEnm.FINSH) StatusKnot.FinFin else StatusKnot.ActFin,dataConsPrm,dataConsSec)
            else -> return Triple(if (status==StatusEnm.FINSH) StatusKnot.FinFin else StatusKnot.ActFin,-1,-1)
        }//when
    }//convertConstraintTypeToKnot
}//object PrimToGraph