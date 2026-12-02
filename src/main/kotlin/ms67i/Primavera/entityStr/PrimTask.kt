package ms67i.Primavera.entityStr

import ms67i.Graph.entityPubl.IdTree
import ms67i.Primavera.PrmFildEnum
import ms67i.utilits.IdFieldObj

/**
 * Создан 260625 в рамках проекта CalculateGraph.
 * Описывает зависимости между работами полученные при
 * расшифровке листа TASK файла XLSX, формируемым Primavera
 */
class PrimTask(idEtm: Int) : PrimaItrf, IdFieldObj {//class PrimTask
    //PrimTask
    var id:         Int = idEtm //внутренний идентификатор
        get()   = field
    var actId:      String=""   //1 Activity ID
    var activStatus:Int=0       //2 Activity Status
    var wbsId:      String=""   //3 WBS Code
    var taskName:   String=""   //4 Activity Name
    var constPrm:   Int=0       //5 Primary Constraint
    var constSec:   Int=0       //6 Secondary Constraint
    var calendar:   String=""   //7 Calendar
    var durationOrg:Int=0       //8 Original Duration(h)
    var durationRem:Int=0       //9 Remaining Duration(h)
    var dataConsPrm:String=""   //10 Primary Constraint Date
    var dataConsSec:String=""   //11 Secondary Constraint Date
    var duratType:  Int=0       //12 (*)Duration Type
    var dataActStr: String=""   //13  Actual Start
    var dataActFin: String=""   //14 Actual Finish
    var dataStart:  String=""   //15 (*)Start
    var dataFinish: String=""   //16 (*)Finish
    var dataEarlSt: String=""   //17 (*)Early Finish
    var dataEarlFn: String=""   //18 (*)Early Start
    var dataLateSt: String=""   //19 (*)Late Finish
    var dataLateFn: String=""   //20 (*)Late Start
    var dataExpcFn: String=""   //21 (*)Expected Finish
    var dataExpcSt: String=""   //22 ((*)Expected Start
    var succDefais: String=""   //23 (*)Successor Details
    var predDefais: String=""   //24 (*)Predecessor Details (A1010: FS 12, A1020: FS)
    var durationAct:Int=0       //25 (*)Actual Duration(h)
    var durationCom:Int=0       //26 (*)At Completion Duration(h)
    var durationBL0:Int=0       //27 (*)BL Project Duration(h)
    var durationBL1:Int=0       //28 (*)BL1 Duration(h)
    var freeFloat:  Int=0       //29 (*)Free Float(h)
    var resourceId: String=""   //30 (*)Resource ID
    var totalFloat: Int=0       //31 (*)Total Float(h)
    var activType:  Int=0       //32 (*)Activity Type
    var critical:   Boolean=false//33 (*)Critical
    var prjId:      String=""   //34 (*)Project ID
    var prjName:    String=""   //35 Project Name
    var prjStatus:  Int=0       //36 Project Status
    var wbsCategory:String=""   //37 (*)WBS Category
    var wbsName:    String=""   //38 (*)WBS Name
    var wbsPath:    String=""   //39 (*)WBS Path
    var resourcList:String=""   //40 (*)Resources
    var dataPlanFn: String=""   //41 (*)Planned Finish
    var dataPlanSt: String=""   //42 (*)Planned Start
    var dataExtEaFn:String=""   //43 (*)External Early Finish
    var dataExtEaSt:String=""   //44 (*)External Early Start
    var dataExtLtFn:String=""   //45 (*)External Late Finish
    var dataExtLtSt:String=""   //46 (*)External Late Start
    //57
    var predList:String=""      //58 (*)Predecessors (A1000, A1010)
    var succList:String=""      //59 (*)Successors
    //------------------------------------------------------
    override fun id(): Int{return id}//interface IdFieldObj
//    override fun put(eId: IdTree): IdFieldObj {
//        TODO("Not yet implemented")
//    }

    override fun isEQ(e: IdTree): Boolean {
        TODO("Not yet implemented")
    }

    override fun new(eId: IdTree): IdFieldObj {
        TODO("Not yet implemented")
    }

    override fun prn(bgn: String, end: String): String {
        return "$bgn $id: \t'$actId' $activStatus $durationOrg '$taskName' \t$wbsId \t'$resourcList' \t#$prjId $end"
    }

//    override fun set(i: Int, obj: Any) {
//        when (i) {
//            1-> actId       = obj as String
//            2-> activStatus     = activStatus(obj as String)
//            3-> wbsId       = obj as String
//            4-> taskName    = obj as String
//            5-> constPrm    = constraintType(obj as String)
//            6-> constSec    = constraintType(obj as String)
//            7-> calendar    = obj as String
//            8-> durationOrg = (obj as String).toIntOrNull()?:-1
//            9-> durationRem = (obj as String).toIntOrNull()?:-1
//            10->dataConsPrm = obj as String
//            11->dataConsSec = obj as String
//            12->duratType   = durationType(obj as String)
//            13->dataActStr  = obj as String
//            14->dataActFin  = obj as String
//            15->dataStart   = obj as String
//            16->dataFinish  = obj as String
//            17->dataEarlSt  = obj as String
//            18->dataEarlFn  = obj as String
//            19->dataLateSt  = obj as String
//            20->dataLateFn  = obj as String
//            21->dataLateFn  = obj as String
//            22->dataExpcFn  = obj as String
//            23->dataExpcSt  = obj as String
//
//            25->durationAct = (obj as String).toIntOrNull()?:-1
//            29->freeFloat   = (obj as String).toIntOrNull()?:-1
//            30->resourceId  = obj as String
//            31->totalFloat  = (obj as String).toIntOrNull()?:-1
//            32->activType   = activityType(obj as String)
//            33->critical    = (obj as String).endsWith('Y')
//            34->prjId       = obj as String
//            35->prjName     = obj as String
//            36->prjStatus   = statusPrg(obj as String)
//            37->wbsCategory = obj as String
//            38->wbsName     = obj as String
//            39->wbsPath     = obj as String
//            40->resour      = obj as String
//            41->dataPlanFn  = obj as String
//            42->dataPlanSt  = obj as String
//            43->dataExtEaFn = obj as String
//            44->dataExtEaSt = obj as String
//            45->dataExtLtFn = obj as String
//            46->dataExtLtSt = obj as String
//            else -> {}
//        }
//    }
    override fun set(e: PrmFildEnum, obj: Any) {
        when (e) {
            PrmFildEnum.task_code->         actId       = e.getStr(obj)
            PrmFildEnum.status_code->       activStatus = e.getInt(obj)
            PrmFildEnum.wbs_id->            wbsId       = e.getStr(obj)
            PrmFildEnum.task_name->         taskName    = e.getStr(obj)
            PrmFildEnum.cstr_type->         constPrm    = e.getInt(obj)
            PrmFildEnum.cstr_type2->        constSec    = e.getInt(obj)
            PrmFildEnum.clndr_id->          calendar    = e.getStr(obj)
            PrmFildEnum.target_drtn_hr_cnt->durationOrg = e.getInt(obj)
            PrmFildEnum.remain_drtn_hr_cnt->durationRem = e.getInt(obj)
            PrmFildEnum.cstr_date->         dataConsPrm = e.getStr(obj)
            PrmFildEnum.cstr_date2->        dataConsSec = e.getStr(obj)
            PrmFildEnum.duration_type->     duratType   = e.getInt(obj)
            PrmFildEnum.act_start_date->    dataActStr  = e.getStr(obj)
            PrmFildEnum.act_end_date->      dataActFin  = e.getStr(obj)
            PrmFildEnum.start_date->        dataFinish = e.getStr(obj)
            PrmFildEnum.end_date->          dataStart = e.getStr(obj)//
            PrmFildEnum.early_start_date->  dataEarlSt  = e.getStr(obj)
            PrmFildEnum.early_end_date->    dataEarlFn  = e.getStr(obj)//
            PrmFildEnum.late_start_date->   dataLateSt  = e.getStr(obj)
            PrmFildEnum.late_end_date->     dataLateFn  = e.getStr(obj)//
            PrmFildEnum.expect_start_date-> dataExpcSt  = e.getStr(obj)
            PrmFildEnum.succ_details->      succDefais  = e.getStr(obj)//
            PrmFildEnum.pred_details->      predDefais  = e.getStr(obj)

            PrmFildEnum.act_drtn_hr_cnt->       durationAct = e.getInt(obj)//25
            PrmFildEnum.total_drtn_hr_cnt->     durationCom = e.getInt(obj) //26
            PrmFildEnum.base_drtn_hr_cnt->      durationBL0 = e.getInt(obj)//27
            PrmFildEnum.primary_base_drtn_hr_cnt-> durationBL1 = e.getInt(obj)//28
            PrmFildEnum.free_float_hr_cnt->     freeFloat   = e.getInt(obj)//29
            PrmFildEnum.rsrc_id->               resourceId  = e.getStr(obj)//30
            PrmFildEnum.total_float_hr_cnt->    totalFloat  = e.getInt(obj)//31
            PrmFildEnum.task_type->             activType        = e.getInt(obj)//32
            PrmFildEnum.critical_flag->         critical    = e.getBool(obj)//33
            PrmFildEnum.project__proj_short_name->  prjId       = e.getStr(obj)//34
            PrmFildEnum.project__proj_nameм->       prjName     = e.getStr(obj)//35
            PrmFildEnum.projwbs__status_code->      prjStatus   = e.getInt(obj)//36
            PrmFildEnum.projwbs__phase_id->     wbsCategory = e.getStr(obj)//37
            PrmFildEnum.wbs_name->              wbsName     = e.getStr(obj)//38
            PrmFildEnum.wbs_path->              wbsPath     = e.getStr(obj)//39
            PrmFildEnum.resource_list->         resourcList      = e.getStr(obj)//40
            PrmFildEnum.target_end_date->       dataPlanFn  = e.getStr(obj)//41
            PrmFildEnum.target_start_date->     dataPlanSt  = e.getStr(obj)//42
            PrmFildEnum.external_early_end_date->   dataExtEaFn = e.getStr(obj)//43
            PrmFildEnum.external_early_start_date-> dataExtEaSt = e.getStr(obj)//44
            PrmFildEnum.external_late_end_date->    dataExtLtFn = e.getStr(obj)//45
            PrmFildEnum.external_late_start_date->  dataExtLtSt = e.getStr(obj)//46
            //47
            PrmFildEnum.pred_list->             predList = e.getStr(obj)//58
            PrmFildEnum.succ_list->             succList = e.getStr(obj)//59
            //78
            else -> {}
        }//when
    }//set
}