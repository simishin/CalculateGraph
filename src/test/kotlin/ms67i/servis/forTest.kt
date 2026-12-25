package ms67i.servis

import ms67i.DAO.ConnectSecDBase
import ms67i.DAO.lstCalendar
import ms67i.DAO.lstResource
import ms67i.DAOentity.ResourceDb
import ms67i.Graph.PrimToGraph.convertPrimaveraFormatToGraphD
import ms67i.Graph.entityGr.EdgeTask
import ms67i.Graph.entityGr.Knot
import ms67i.Graph.entityGr.ProdjectR
import ms67i.Graph.entityPubl.TaskDescript
import ms67i.Primavera.ConstraintTypEnm
import ms67i.Primavera.PimaveraIsXlsx
import ms67i.Primavera.PimaveraIsXlsx.lstRelation
import ms67i.Primavera.PimaveraIsXlsx.lstTask
import ms67i.Primavera.PrimConvert.longRlGr
import ms67i.Primavera.PrimConvert.lstReltGr
import ms67i.Primavera.PrimConvert.lstTaskGr
import ms67i.Primavera.PrimConvert.prdId
import ms67i.Primavera.PrimConvert.susId
import ms67i.Primavera.PrimConvert.typRelat
import ms67i.Primavera.PrimStringToInt.lstTaskDscr
import ms67i.Primavera.RelTypEnm
import ms67i.utilits.RootData
import ms67i.Primavera.StatusEnm
import ms67i.Primavera.StatusKnot
import ms67i.Primavera.TskTypEnm
import ms67i.Primavera.entityStr.PrimRelation
import ms67i.Primavera.entityStr.PrimTask
import ms67i.Primavera.whatID
import ms67i.utilits.nowData
import ms67i.utilits.translData

fun clear( pr: ProdjectR){
    clear()
    pr.lstEdge.clear()
    pr.lstKnot.clear()
    println("--Clear--")
}
fun clear(){
    lstTask.clear()
    lstRelation.clear()
    lstTaskDscr.clear()
    lstTaskGr.clear()
    lstReltGr.clear()
    println("--Clear--")
}


//под редактирование object PrimToGraph fun convertPrimaveraFormatToGraph
fun convertPrimaveraFormatToGraph():ProdjectR{
    val descript= TaskDescript(7,//id
        9,//idTask
        StatusEnm.ACTIV,
        12,//wbsId
        TskTypEnm.Task,
        ConstraintTypEnm.NOT,
        "a0001",//actId
        "test-first")//taskName
    return convertPrimaveraFormatToGraphD(descript)
}

/**
 * Добавление дуги с анализом и при необходимости добавления узлов
 */
fun ProdjectR.addEdge(predKnot: Int,
                       sucKnot: Int,
                       dur: Int,
                       ststus: StatusEnm= StatusEnm.ACTIV,
                       type: TskTypEnm=TskTypEnm.Task,
                       dataStr:Int= 0,
                       dataFin:Int=-1) {
    val actId: String="_%2d_%2d_".format(predKnot,sucKnot)
    val taskName: String="%2d %2d (%2d) %5s %5s %5d %5d".format(predKnot,
        sucKnot,dur,ststus.name,type.name,dataStr,dataFin)
    val id= whatID()
    val descr= TaskDescript(id,-1, ststus, -1, type, ConstraintTypEnm.NOT,actId,taskName)
    lstTaskDscr.add(descr)
    val edge = EdgeTask(lstEdge.size,id,-1, type, ststus, predKnot,sucKnot, dur)
    lstEdge.add(edge)   //добавление дуги
    //добавление узлов
    println("AddEdge $predKnot $sucKnot (${lstKnot.size}):")

    if ((predKnot > lstKnot.size) or (sucKnot > lstKnot.size)) {
        val k = (if (predKnot < sucKnot) sucKnot else predKnot) - lstKnot.size+1
        repeat(k){lstKnot.add(Knot(-1, -1, -1, -1, -1, StatusKnot.Reserv))}
        println("= $k (${lstKnot.size})")
    }
    if (lstKnot[predKnot].status==StatusKnot.Reserv)  lstKnot[predKnot]=Knot(predKnot as Long,-1,-1,-1,-1)
    if (lstKnot[sucKnot].status==StatusKnot.Reserv) lstKnot[sucKnot]=Knot(sucKnot as Long,-1,-1,-1,-1)

//    var isPr=false
//    var isSu=false
//    for (x in lstKnot){
//        if (x.id == predKnot){isPr=true}
//        if (x.id == sucKnot ){isSu=true}
//        if (isSu && isPr) break
//    }
//    if (!isPr) {lstKnot.add(Knot(predKnot,-1,-1,-1,-1))}
//    if (!isSu) {lstKnot.add(Knot(sucKnot,-1,-1,-1,-1))}
}//addEdge
/**
 * Добавление или корректировка параметров существующего узла
 */
fun ProdjectR.addKnot(id: Int,
       constDataPrm:Int,
       constDataSec:Int,
       status: StatusKnot = StatusKnot.ActStr){
    println("AddKnot $id (${lstKnot.size}):")

    if ((id > lstKnot.size)) {
        val k = id - lstKnot.size+1
        repeat(k){lstKnot.add(Knot(-1, -1, -1, -1, -1, StatusKnot.Reserv))}
        println("= $k (${lstKnot.size})")
    }
//    if (lstKnot[id].status==StatusKnot.Reserv)
        lstKnot[id] = Knot(id as Long,-1, -1, constDataPrm,constDataSec,status)

//    var isKnot: Knot?=null
//    for (x in lstKnot) if (x.id == id) {
//            isKnot = x
//            break
//        }
//    if (isKnot==null) {
//        lstKnot.add(Knot(id,-1, -1, constDataPrm,constDataSec,status))
//        return
//    }
//    isKnot.constDataPrm=constDataPrm
//    isKnot.status=status
//    isKnot.constDataSec=constDataSec
}//addKnot
/**
 * Расширение функционала класса Knot в части печати параметров объекта класса
 */
fun Knot.printG(d: Int=0){
    println( "%2d (%2d) %6s [%2d] %5d %5d  %5d %5d #%3d".format(
        id,idDescr,status.name,earlyTask,constDataPrm-d,constDataSec-d,earlyTask-d,lateTask-d,idPrimTaskGr))
}
fun ProdjectR.prnEdge(): Int {
    val lst= lstEdge
    println("Edge-R- " +
            "= ${lst.size}* \ni: id (idDescr) predId succId type restDur status [rsrvTk]  " +
            "\ndataStr dataFin # idEdgeRoot")
    for (i: Int in lst.indices) {
        val e = lst[i]
        println("%2d: %2d (%2d) %2d=%2d %4s %2d %5s [%3d] %s %s #%3d".format(
            i,e.id,e.idDescr, e.predId,
            e.succId,e.type.name, e.restDur,e.status.name,e.rsrvTk,
            e.dataStr,e.dataFin,e.idEdgeRoot
        ))
    }
    return lst.size
}//prnEdge

fun ProdjectR.prnKnot(): Int {
    val lst= lstKnot
    val nowData= nowData()
    println("---Knot-R- ($nowData) " +
            "= ${lst.size}*\n" +
            "id:(idDescr) status [earlyTask] constDataPrm constDataSec \n" +
            "earlyTask lateTask # idPrimTaskGr (now: ${nowData()})")
    for (i: Int in lst.indices){
        val e = lst[i]
        print("$i:\t ")
        e.printG()
    }
    return lst.size
}//prnKnot


//---------------------------------------------------------------
fun prnRelationStr(){
    println("RelationPr = ${lstRelation.size}")
    for (q in lstRelation) println("" +
            "p${q.prdId}  \ts${q.susId}  \t'${q.prdNm}'  \t'${q.susNm}' " +
            "\t${RelTypEnm.entries[q.typReal]} \t#${q.lag}")
}
fun prnTaskDscript() {
    println("\nTaskDscript = ${lstTaskDscr.size}\n" +
            "i id (idTaskGr) actId `taskName` [dataActStr dataActFin]\n" +
            " dataEarlSt dataLateSt dataEarlFn dataLateFn dataPlanSt dataPlanFn" +
            "\n(now: ${nowData()})")
    for (i: Int in lstTaskDscr.indices) {
        val q = lstTaskDscr[i]
        println( ("%2d: %2d (%2d) %5s `%s` [ %5d %5d ]  %5d %5d  %5d %5d  %5d %5d" +
        "").format( i,q.idDescr,q.idEdgeRoot,q.actId,
            q.taskName,q.dataActStr, q.dataActFin,
            q.dataEarlSt,q.dataLateSt,q.dataEarlFn,q.dataLateFn,
            q.dataPlanSt,q.dataPlanFn)) } }

/**
 * Печать промежуточного списка работ data class PrimTaskGr
 */
fun prnTaskGr() {
    println("\nPrimTaskGr = ${lstTaskGr.size} \n" +
            "i: idDescr [descript.actId] type.name restDur \nconstType.name " +
            "idPrdTask idSucTask idPrdRl idSucRl")
    for (i: Int in lstTaskGr.indices) {
        val q =lstTaskGr[i]
        val s=lstTaskDscr.firstOrNull { it.idDescr==q.idDescr }?.actId?: "-----"
        println(" %2d:%2d [%2d] %5s %6s %3d  %4s %4s %4s %4s %4s".format(
            i,q.id,q.idDescr,s,q.type.name,q.restDur,q.constType.name,
            q.idPrdTask,q.idSucTask,q.idPrdRl,q.idSucRl))
    }//for
}//prnTaskGr
/**
 * Печать первичной таблицы связей полученной от примаверы
 */
fun prnRelationPrim(){
    println("RelationPrim = ${lstRelation.size}")
    for (q in lstRelation) println("" +
            "${q.prdNm} ${q.susNm} '${RelTypEnm.entries[q.typReal]}' ${q.lag}")}

fun prnTaskCon(){
    println("Task = ${lstTask.size}")
    for (q in lstTask) println(
        "${q.id}  ${q.actId} " +
                "${StatusEnm.entries[q.activStatus]} " +
                "${TskTypEnm.entries[q.activType]} '${q.taskName}' " +
                "\t${q.constPrm} \t${q.constSec} "+
                "")}

//lstReltGr
/**
 * Печать промежуточной таблицы связей типа FS сохраненной в виде LONG
 */
fun prnRelationGr(){
    println("RelationGr = ${lstReltGr.size}")
    for (i: Int in lstReltGr.indices) {
        val q=lstReltGr[i]
        println("%2d: %2s  %2d->%2d  ".format(i,
            typRelat(q), prdId(q), susId(q)))
    }}
//------------------------------------------------
fun prnCalendarLst(s: String=""): Int{
    println(">>> prnCalendarLst:")
    for ( x in lstCalendar) println(x)
    println("--- lstCalendar.size=${lstCalendar.size} $s")
    return lstCalendar.size
}
fun prnResourceLst(s: String=""): Int{
    println("*** prnResourceLst:")
    for ( x in lstResource) println(x)
    println("--- lstResource.size=${lstResource.size} $s")
    return lstResource.size
}
//-------------------------------------------------------------------------
fun addTaskPrim(id: Int)
    {addTaskPrim(id,7,TskTypEnm.Task,
    StatusEnm.WAIT,ConstraintTypEnm.NOT,17,
    ConstraintTypEnm.NOT)}
fun addTaskPrim(id: Int,activType:TskTypEnm,constPrm:ConstraintTypEnm)
    {addTaskPrim(id,7,activType,
    StatusEnm.WAIT,constPrm,12,ConstraintTypEnm.NOT)}
fun addTaskPrim(id: Int,constPrm:ConstraintTypEnm){
    addTaskPrim(id,7,TskTypEnm.Task,
    StatusEnm.WAIT,constPrm,12,ConstraintTypEnm.NOT)}

fun addTaskPrim(id: Int,
    durationRem: Int,
    constPrm:   ConstraintTypEnm=ConstraintTypEnm.NOT,//5 Primary Constraint
    dataConstPrm: Int=0,
    constSec:   ConstraintTypEnm=ConstraintTypEnm.NOT,//6 Secondary Constraint
    dataConstSec: Int=0
    ){
    addTaskPrim(id,durationRem,TskTypEnm.Task,
        StatusEnm.WAIT,constPrm,dataConstPrm,constSec,dataConstSec)
}
fun addTaskPrim(id: Int,
                durationRem: Int,
                dataActStr:     Int=RootData,     //13 Actual Start
                dataActFin:     Int=RootData,
                activType:TskTypEnm=TskTypEnm.Task){
    val ststus = when{
        dataActFin != RootData -> StatusEnm.FINSH
        dataActStr != RootData -> StatusEnm.PROG
        else -> StatusEnm.WAIT
    }
    addTaskPrim(id,durationRem,activType,
        ststus,ConstraintTypEnm.NOT,
        0,ConstraintTypEnm.NOT,0,dataActStr,dataActFin)}
/**
 * Создание объекта PrimTask
 */
fun addTaskPrim(id: Int,
        durationRem: Int,
        activType:      TskTypEnm,  //32 (*)Activity Type
        activStatus:    StatusEnm=StatusEnm.WAIT,//2 Activity Status
        constPrm:       ConstraintTypEnm=ConstraintTypEnm.NOT,//5 Primary Constraint
        dataConstPrm:   Int=0,      //10 Primary Constraint Date
        constSec:       ConstraintTypEnm=ConstraintTypEnm.NOT,//6 Secondary Constraint
        dataConstSec:   Int=0,      //11 Secondary Constraint Date
        dataActStr:     Int=RootData,     //13 Actual Start
        dataActFin:     Int=RootData      //14 Actual Finish
        ){//23 (*)Successor Details
    val i = PimaveraIsXlsx.lstTask.size
    val idx = if (id<0) i else id
    val x = PrimTask(i)
    x.actId= "A${(1000+idx*10)}"
    x.dataConsPrm= translData(dataConstPrm)
    x.dataConsSec= translData(dataConstSec)
    x.taskName="[%2d] %5s %5s %4s %4s%4dd (%s %s)"
        .format(idx,activType.name,activStatus.name,
            constPrm.name,constSec.name,durationRem,dataConstPrm,dataConstSec)
    x.activType=activType.ordinal
    x.activStatus=activStatus.ordinal
    x.constPrm=constPrm.ordinal
    x.constSec=constSec.ordinal
    x.freeFloat=idx
    x.durationRem=durationRem
    x.dataActStr= translData(dataActStr)
    x.dataActFin= translData(dataActFin)
    PimaveraIsXlsx.lstTask.add(x)
}//addTaskPrim


fun addRelationPrim(pr: Int, su: Int,  lag: Int=0){
    addRelationPrim(pr, su,RelTypEnm.FS, lag) }
fun addRelationPrim(pr: Int, su: Int, typ:RelTypEnm= RelTypEnm.FS, lag: Int=0){
    PimaveraIsXlsx.lstRelation.add(PrimRelation(
        "A${(1000+pr*10)}",
        "A${(1000+su*10)}",
        typ.ordinal,
        lag
    ))
}//addRelationPrim
//-------------------------------------------------------
fun isRelationGr(p: Int, s: Int): Boolean{
    if (lstTaskDscr.isEmpty()){
        println("ERROR forTest.isRelationGr() is`Nt init lstTaskDscr")
        return false
    }
    if (lstReltGr.isEmpty()){
        println("ERROR forTest.isRelationGr() is`Nt init lstReltGr")
        return false
    }
    val pi= lstTaskDscr.firstOrNull{ it.freeFloat == p }
    val si= lstTaskDscr.firstOrNull{ it.freeFloat == s }
    if (pi == null || si == null){
        println("ERROR forTest.isRelationGr() is`Nt identification $p or $s")
        return false
    }
    val pia= lstTaskGr.firstOrNull{it.idDescr==pi.idDescr}?.id?:-1
    val sia= lstTaskGr.firstOrNull{it.idDescr==si.idDescr}?.id?:-1

    if (pi.idDescr == -1 || si.idDescr == -1){return false}
    val x: Long = longRlGr(pia,sia)
    print("?-${pi.actId} [$p] ${pi.idDescr} $pia -> ${si.actId} [$s] ${si.idDescr} $sia \t$x ")
    return lstReltGr.count { (it>=x)and(it<=(x+31))  }>0//было +17
}//isRelationGr

fun isRelationGrId(pr: Int, sr: Int): Boolean{
    if (lstTaskDscr.isEmpty()){
        println("ERROR forTest.isRelationGr() is`Nt init lstTaskDscr")
        return false }
    if (lstReltGr.isEmpty()){
        println("ERROR forTest.isRelationGr() is`Nt init lstReltGr")
        return false }
    val pia= lstTaskGr.firstOrNull{it.id==pr}
    val sia= lstTaskGr.firstOrNull{it.id==sr}
    if (pia == null || sia == null){
        println("is NOT: $pr or $sr")
        return false }
    val pi= lstTaskDscr.firstOrNull{ it.idDescr == pia.idDescr }
    val si= lstTaskDscr.firstOrNull{ it.idDescr == sia.idDescr }
    val x: Long =longRlGr(pr,sr)
    val rez = lstReltGr.firstOrNull { ((it or 7)==x+7)}
//    val a= RelTypEnm.entries[((rez?.and(7))?:0).toInt()]
//    print("? $pr -> $sr  $a ")
//    print("? ${pi?.actId} $pr -> $sr ${si?.actId} $a ")
    return rez!=null
}//isRelationGr

/**
 *
 */
fun isRelationGrId(vararg x: Int): Boolean{
    var f:Boolean=false
    var z:Int=-1
    var rez=true
    var j=0
    for (i: Int in x){
        if (f){
            rez = rez and isRelationGrId(z, i)
            if (!rez){
                f=false
                print("error: $z~$i ")
                break
            }
//            println()
            j++
        } else z=i
        f=!f
    }
    if (f) println("No pair")
    if ((lstReltGr.size-j) !=0) {
        println("isRelationGrId: delta ${lstReltGr.size - j} $rez")
        rez = false
    }
    if (!rez) {
        prnTaskGr()
        prnRelationGr()
    }
    return rez
}//isRelationGrId

/**
 * Контроля полноты дуг
 */
fun ProdjectR.isEdgeRelation(vararg x: Int): Boolean {
    println("---isEdgeRelation---")
    var f: Boolean = false
    var b: Boolean
    var z: Int = -1
    var rez = true
    var j = 0
    for (i: Int in x) {
        if (f) {
            b=false
            for (e in lstEdge) //100926 change
                if ((e.predId==z)and(e.succId==i)){
                    b=true
                    break
                }
            rez = rez and b
            if (!rez) println(" $z~$i   $rez")
            j++
        } else z = i
        f = !f
    }
    if (f) println("No pair")
    if((lstEdge.size - j)!=0) {
        println("rez=$rez  Delta ${lstEdge.size - j} (${lstEdge.size})")
        rez = false
    }
    if (! rez){
        prnEdge()
        prnKnot()
    }
    return rez
}//isEdgeRelation

fun ConnectSecDBase.printConecn(){
    if(connect.isClosed) println("connect Closed")
    else println("connect Normal")
}

