package ms67i.Primavera

import ms67i.Primavera.PrimStringToInt.lstTaskDscr
import ms67i.utilits.IdFieldObj
import ms67i.utilits.RootData

object Serves {
}//object Serves

enum class RelTypEnm{
    FS,//1 не измененная
    SS,//2
    FF,//3
    SF //4
}//RelTypEnm

enum class StatusEnm{
    DELETE, //0 флаг для удаления!!!!!
    WAIT, //1 "Not Started"
    PROG, //2 в процессе выполнения (только для дуг)=2 "In Progress"
    FINSH,//3 завершена (все предшествующие работы выполнены)=3 "Completed"
    ACTIV,//4 "Active" for Prodject ( рассчитывается совместно с другими проектами и работами)
    INACT,//5 "Inactive" for Prodject (не учитываются в расчетах)
    PLAN, //6 "Planned" for Prodject (факт не учитывается)
    WHAT, //7 "What-if" for Prodject (только локальный расчет)
}//StatusEnm

/**
 * Корректировка статуса дуги в зависимости от значений фактического начала и окончания работы
 * с учетом предыдущего значения статуса
 */
fun statusEdgeTask(dataActStr: Int,dataActFin: Int, status: StatusEnm=StatusEnm.WAIT):StatusEnm{
    return when{
        status == StatusEnm.INACT -> StatusEnm.INACT
        dataActStr== RootData && dataActFin== RootData -> StatusEnm.ACTIV
        dataActStr!= RootData && dataActFin== RootData -> StatusEnm.PROG
        dataActStr!= RootData && dataActFin!= RootData -> StatusEnm.FINSH
        else -> status
    }
}//statusEdgeTask

fun statusPrg(status: String): Int {
    return when (status) {
        "Active"    -> StatusEnm.ACTIV.ordinal   // ACT
        "Inactive"  -> StatusEnm.INACT.ordinal //INA
        "Planned"   -> StatusEnm.PLAN.ordinal  //PLN
        "What-if"   -> StatusEnm.WHAT.ordinal  //WHT
        else        -> StatusEnm.WHAT.ordinal
    }
}
//from PrimFieldEnum.kt
fun activStatus(status: String): Int {
    return when (status) {
        "Not Started"   -> StatusEnm.WAIT.ordinal
        "In Progress"   -> StatusEnm.PROG.ordinal
        "Completed"     -> StatusEnm.FINSH.ordinal
        else            -> StatusEnm.WHAT.ordinal
    }
}//status

/**
 * Типы работ соответствуют Примавере вплоть до промежуточных
 * объектов PrimTaskGr. После этого частично наследуются
 * объектами EdgeTask графа. (за исключением Str и Fin)
 */
enum class TskTypEnm(val eg: Boolean){
    LAG(true),  //0 task-задержка
    Str(false), //1 Start Milestone" -> 1 //Веха начала
    Task(true), //2 основная работа (только для дуг)
    TskR(true), //3 работа определяемая ресурсом (только для дуг)
    Fin(false), //4 "Finish Milestone" -> 4 //веха конца
    HUM(true),  //5 гамак (только для дуг) либо композиция
    WB(true),   //6 суммарная WBS (только для дуг)
    LINK(true), //7  дуга-связка
}

/**
 * Дополнительно: 7-созданная веха начала до работы
 * 8- созданная работа, 9-созданная веха окончания после работы
 * 0-созданная работа-задержка во времени
 */
fun activityType(status: String): Int {
    return when (status) {
        "Start Milestone"   -> TskTypEnm.Str.ordinal //1 Веха начала
        "Task Dependent"    -> TskTypEnm.Task.ordinal //2 основная работа
        "Resource Dependent"-> TskTypEnm.TskR.ordinal //3 работа определяемая ресурсом
        "Finish Milestone"  -> TskTypEnm.Fin.ordinal //4 веха конца
        "Level of Effort"   -> TskTypEnm.HUM.ordinal //5 наверное гамак - развернутая в суб-проект работа
        "WBS Summary"       -> TskTypEnm.WB.ordinal //6 суммарная WBS
        else -> 7
    }
}//activityType

fun completeType(status: String): Int {
    return when (status) {
        "Duration"  -> 1
        "Physical"  -> 2
        "Units"     -> 3
        else        ->-1
    }
}//

fun constraintType(constPrm: String): Int {
    return when (constPrm) {
        "Mandatory Start"   -> ConstraintTypEnm.SMAN.ordinal
        "Start On"          -> ConstraintTypEnm.SALL.ordinal
        "Start On or Before"-> ConstraintTypEnm.SBEF.ordinal
        "Start On or After" -> ConstraintTypEnm.SAFT.ordinal
        "Mandatory Finish"  -> ConstraintTypEnm.FMAN.ordinal
        "Finish On"         -> ConstraintTypEnm.FALL.ordinal
        "Finish On or Before"->ConstraintTypEnm.FBEF.ordinal
        "Finish On or After"-> ConstraintTypEnm.FAFT.ordinal
        "As Late As Possible"->ConstraintTypEnm.LATE.ordinal
        else                -> ConstraintTypEnm.NOT.ordinal
    }
}//constraintType

/**
 * Вызывается из  fun initListTaskGr(p: PrimUser?) line 396
 */
fun constraintTypeConvert(constPrm: Int, constSec: Int):ConstraintTypEnm{
    if (constPrm==ConstraintTypEnm.NOT.ordinal) return ConstraintTypEnm.NOT
    if (constSec==ConstraintTypEnm.NOT.ordinal)
        return ConstraintTypEnm.entries[(constPrm)]
    val b = constSec==ConstraintTypEnm.SBEF.ordinal
    when (constPrm) {
        ConstraintTypEnm.LATE.ordinal ->{
            if (b) return ConstraintTypEnm.LTSB
            else return ConstraintTypEnm.LTFB
        }
        ConstraintTypEnm.SBEF.ordinal->{
            if (b) return ConstraintTypEnm.SBSA
            else return ConstraintTypEnm.SBFA
        }
        ConstraintTypEnm.SAFT.ordinal->{
            if (b) return ConstraintTypEnm.SASB
            else return ConstraintTypEnm.SAFB
        }
        ConstraintTypEnm.FBEF.ordinal->{
            if (b) return ConstraintTypEnm.FBSA
            else return ConstraintTypEnm.FBFA
        }
        ConstraintTypEnm.FAFT.ordinal->{
            if (b) return ConstraintTypEnm.FASB
            else return ConstraintTypEnm.FAFB
        }
        else -> return ConstraintTypEnm.NOT
    }//when
}//constraintTypeConvert

/**
 * Перечень типов ограничений.
 * 0-нет
 * 1-нужно создать предшественника
 * 2-нужно создать последователя
 * 3-нужно создать предшественника и последователя
 * 4-как можно позже
 * 5-как можно позже и нужно создать предшественника
 * 6-как можно позже и нужно создать последователя
 * val w: Int - используется при конвертации в
 * fun PrimConvert.addTaskGr для создания пред и пост работ
 */
enum class ConstraintTypEnm(val w: Int){
    NOT(0), //0
    SMAN(1),//1 Mandatory
    SALL(1),//2 On
    SBEF(1),//3 On or Before
    SAFT(1),//4 On or After
    FMAN(2),//5 Mandatory Обязательная отделка
    FALL(2),//6 On Закончите на
    FBEF(2),//7 On or Before Закончите прямо сейчас или раньше
    FAFT(2),//8 On or After Закончить до или после
    LATE(4),//9 As Late As Possible
    LTSB(5),//10 As Late As Possible + Start On or Before Начните с или до
    LTFB(6),//11 As Late As Possible + Finish On or Before Закончите прямо сейчас или раньше
    SBSA(1),//12 Start On or Before + Start On or After
    SBFA(3),//13 Start On or Before + Finish On or After
    SASB(1),//14 Start On or After + Start On or Before
    SAFB(3),//15 Start On or After + Finish On or Before
    FBSA(3),//16 Finish On or Before + Start On or After
    FBFA(2),//17 Finish On or Before + Finish On or After
    FASB(3),//18 Finish On or After + Start On or Before
    FAFB(2) //19 Finish On or After + Finish On or Before
    //остальные значения отводятся под изменяемость логики графа !!!
}

/**
 * Варианты состояния узла с учетом действия ограничения:
 * Mandatory Обязательный, на дату= constDataPrm=constDataSec;
 * On or Before в или ранее= constDataPrm= x constDataSec= -1;
 * On or After	в или после= constDataPrm=-1 constDataSec= x;
 * в диапазоне=	constDataPrm > constDataSec;
 * вне диапазона= constDataPrm < constDataSec.
 * 280926: Добавляю различие между созданными работами из
 * вехи старта и вехи финиша. И убираю в параметр idPrimTaskGr
 * объекта Knot результат соблюдения ограничения.
 */
enum class StatusKnot(val isFinish: Boolean){
    Active(false),//0 не выполнен, ограничений нет
    ActStr(false),//1 не выполнен, ограничение начала
    ActFin(false),//2 не выполнен, ограничение конца
    AcMnSt(false),//3 не выполнен, жесткое ограничение начала
    AcMnFn(false),//2 не выполнен, жесткое ограничение конца
    Finish(true), //5 выполнен без ограничений
    FinStr(true), //6 выполнен с ограничением начала
    FinFin(true), //7 выполнен с ограничением конца
    Reserv(true)  //8 резервный элемент в списке
}

fun durationType(status: String): Int {
    return when (status) {
        "Fixed Duration & Units"-> 1
        "Fixed Duration and Units/Time" -> 2
        "Fixed Units"           -> 3
        "Fixed Units/Time"      -> 4
        else                    ->0
    }
}//durationType

fun resourceType(status: String): Int {
    return when (status) {
        "Labor"     -> 1
        "Nonlabor"  -> 2
        "Material"  -> 3
        else        ->-1
    }
}

/**
 * Универсальная функция определения первого свободного идентификатора объекта в списке
 * использует интерфейс IdFieldObj
 */
fun whatID(lst: List<IdFieldObj>, id: Int = lst.size): Int {
    var i = id - 1
    var b = false
    do {
        i++
        b = false
        for (e in lst) if (e.id() == i) {
            b = true; break
        }
    } while (b)
    return i
}//isID

fun whatID( id: Int = lstTaskDscr.size): Int {
    var i = id - 1
    var b = false
    do {
        i++
        b = false
        for (e in lstTaskDscr) if (e.idDescr == i) {
            b = true; break
        }
    } while (b)
    return i
}//isID

