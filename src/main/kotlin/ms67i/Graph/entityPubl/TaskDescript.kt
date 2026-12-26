package ms67i.Graph.entityPubl

import ms67i.primavera.ConstraintTypEnm
import ms67i.primavera.StatusEnm
import ms67i.primavera.TskTypEnm

/**
 * Класс является базовым в описании сущностей.
 * id -является порядковым номером создания и служит
 * для совместимости с базами данных.
 * Класс инициализируется объектами PimaveraIsXlsx.lstTask
 * с заменой строковых параметров на числовые
 * и содержит описательную часть (описание, wbs, обязательные критерии,
 * основой ресурс). Остальные параметры (затраты,
 * назначения ресурсов, пользовательские поля) реализуются массив объектов.
 * idTask - ссылается на id из PrimTask и обеспечивает связь.
 */
data class TaskDescript(
    val idDescr:    Int,   //idDescr in PrimTaskGr=порядковый номер в списке
    val idTask:     Int,   //ссылка на элемент PrimTask.id из PimaveraIsXlsx.lstTask
    val status:     StatusEnm,//2 Activity Status "Not Started"-1,"In Progress"-2,"Completed"-3
    val wbsId:      Int,   //3 WBS Code
    val type:       TskTypEnm,   //32 (*)Activity Type - дублируется в PrimTaskId
    val constType:  ConstraintTypEnm,//5 Primary Constraint, 6 Secondary Constraint
    val actId:      String, //1 Activity ID
    var taskName:   String,  //4 Activity Name
    var idEdgeRoot: Int=-1,  //НЕ УДАЛЯТЬ ссылка для преобразования PrimConvert.initListRelationGrN() 187,188,405,*******************
    var resourceId: Int=-1,  //30 (*)Resource ID
    var durationAct:Int=0,  //25 (*)Actual Duration(h)
    var durationOrg:Int=0,  //8 Original Duration(h)
    var durationRem:Int=0,   //9 Remaining Duration(h)
    var duratiType: Int=0,   //12 (*)Duration Type
    var calendar:   Int=0,   //7 Calendar *****
    var dataConsPrm:Int=-1,  //10 Primary Constraint Date
    var dataConsSec:Int=-1,  //11 Secondary Constraint Date
    var dataActStr: Int=-1,  //13  Actual Start
    var dataActFin: Int=-1,  //14 Actual Finish
//    var dataStart:  Int=0,   //15 (*)Start ---была использована в  PrimToGraph.convertPrimaveraFormatToGraph() 96
//    var dataFinish: Int=0,   //16 (*)Finish ---
    var dataEarlSt: Int=0,   //17 (*)Early Finish
    var dataEarlFn: Int=0,   //18 (*)Early Start
    var dataLateSt: Int=0,   //19 (*)Late Finish
    var dataLateFn: Int=0,   //20 (*)Late Start
//    var dataExpcFn: Int=0,   //21 (*)Expected Finish --
//    var dataExpcSt: Int=0,   //22 ((*)Expected Start --
    var dataPlanFn: Int=0,   //41 (*)Planned Finish
    var dataPlanSt: Int=0,   //42 (*)Planned Start
//    var dataExtEaFn:Int=0,   //43 (*)External Early Finish ---
//    var dataExtEaSt:Int=0,   //44 (*)External Early Start ---
//    var dataExtLtFn:Int=0,   //45 (*)External Late Finish ---
//    var dataExtLtSt:Int=0,   //46 (*)External Late Start ---
    var freeFloat: Int=-1,    //для тестирования
//    val lstParam: List<ParametrTask> = ArrayList<ParametrTask>(),//список работ
    var predId: Int=-1,//идентификатор узла начала внутри проекта (для восстановления связей)
    var succId: Int=-1,//идентификатор узла окончания внутри проекта (для восстановления связей)
)//TaskDscript
