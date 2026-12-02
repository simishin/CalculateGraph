package ms67i.Primavera

/**
 * Список полей листов таблицы XLSX формируемой primavera
 * дополнительно определяю тип данных:
 * 0-ERROR (z)
 * 1-строка,
 * 2-дата в виде строки,
 * 3-список в виде строки (связи),
 * 4-список в виде строки (ресурсы),
 * 5-строка идентификатор работы,
 * 6-строка идентификатор ресурса,
 * 7-логическое
 * 8-стоимость (веществкнное число),***************************************
 * 9- целое число,
 * 10- activityType, 11- completeType,
 * 12- constraintType, 13-durationType,
 * 14-statusTask,
 * 15-statusPrg
 * 16-relatiType
 */
enum class PrmFildEnum(val type: Int) {
    z(0),                   // 0 ERROR
    task_code(5),           // 1 TASK Activity ID
    status_code(14),        // 2//TASK Activity Status
    wbs_id(1),              // 3//TASK WBS Code
    task_name(1),           // 4//TASK Activity Name
    cstr_type(12),          // 5//TASK Primary Constraint
    cstr_type2(12),         // 6//TASK Secondary Constraint
    clndr_id(1),            // 7//TASK Calendar Name
    target_drtn_hr_cnt(9),  // 8//TASK Original Duration(h)
    remain_drtn_hr_cnt(9),  // 9//TASK Remaining Duration(h)
    cstr_date(2),           // 10//TASK Primary Constraint Date
    cstr_date2(2),          // 11//TASK Secondary Constraint Date
    duration_type(13),      // 12//TASK (*)Duration Type
    act_start_date(2),      // 13//TASK Actual Start
    act_end_date(2),        // 14//TASK Actual Finish
    start_date(2),          // 15//TASK (*)Start
    end_date(2),            // 16//TASK (*)Finish
    early_end_date(2),      // 17//TASK (*)Early Finish
    early_start_date(2),    // 18//TASK (*)Early Start
    late_end_date(2),       // 19//TASK (*)Late Finish
    late_start_date(2),     // 20//TASK (*)Late Start
    expect_end_date(2),     // 21//TASK (*)Expected Finish
    expect_start_date(2),   // 22//TASK (*)Expected Start !!!!!!!!
    pred_details(3),        // 23//TASK (*)Predecessor Details (A1010: FS 12, A1020: FS)
    succ_details(3),        // 24//TASK (*)Successor Details
    act_drtn_hr_cnt(9),     // 25//TASK (*)Actual Duration(h)
    total_drtn_hr_cnt(9),   // 26//TASK (*)At Completion Duration(h)
    base_drtn_hr_cnt(9),    // 27//TASK (*)BL Project Duration(h)
    primary_base_drtn_hr_cnt(9),// 28//TASK (*)BL1 Duration(h)
    free_float_hr_cnt(9),   // 29//TASK (*)Free Float(h)
    rsrc_id(1),             // 30//TASK (*)Resource ID
    total_float_hr_cnt(9),  // 31//TASK (*)Total Float(h)
    task_type(10),          // 32//TASK (*)Activity Type
    critical_flag(7),       // 33//TASK (*)Critical
    project__proj_short_name(1),// 34//TASK (*)Project ID
    project__proj_nameм(1), //  35//TASK (*)Project Name
    projwbs__status_code(15),//36//TASK (*)Project Status
    projwbs__phase_id(1),   // 37//TASK (*)WBS Category
    wbs_name(1),            // 38//TASK (*)WBS Name
    wbs_path(1),            // 39//TASK (*)WBS Path
    resource_list(4),       // 40//TASK (*)Resources (Semion, vasiz-3, vasia-2, sde)
    target_end_date(2),     // 41//TASK (*)Planned Finish
    target_start_date(2),   // 42//TASK (*)Planned Start
    external_early_end_date(2), // 43//TASK (*)External Early Finish !!!!
    external_early_start_date(2),// 44//TASK (*)External Early Start
    external_late_end_date(2),  // 45//TASK (*)External Late Finish
    external_late_start_date(2),// 46//TASK (*)External Late Start !!!!
    priority_type(1),       // 47//TASK (*)Activity Leveling Priority (3 - Normal)
    projwbs__anticip_end_date(2),   // 48//TASK (*)Anticipated Finish
    projwbs__anticip_start_date(2), // 49//TASK (*)Anticipated Start
    base_end_date(2),       // 50//TASK (*)BL Project Finish
    base_start_date(2),     // 51//TASK (*)BL Project Start
    primary_base_end_date(2),   // 52//TASK (*)BL1 Finish
    primary_base_start_date(2), // 53//TASK (*)BL1 Start
    secondary_base_end_date(2), // 54//TASK (*)BL2 Finish
    secondary_base_start_date(2),// 55//TASK (*)BL2 Start
    tertiary_base_end_date(2),  // 56//TASK (*)BL3 Finish
    tertiary_base_start_date(2),// 57//TASK (*)BL3 Start
    pred_list(3),           // 58//TASK (*)Predecessors (A1000, A1010)
    succ_list(3),           // 59//TASK (*)Successors
    reend_date(2),          // 60//TASK (*)Remaining Early Finish
    restart_date(2),        // 61//TASK (*)Remaining Early Start
    rem_late_end_date(2),   // 62//TASK (*)Remaining Late Finish
    rem_late_start_date(2), // 63//TASK (*)Remaining Late Start
    resume_date(2),         // 64//TASK (*)Resume Date
    suspend_date(2),        // 65//TASK (*)Suspend Date
    remain_float_hr_cnt(9), // 66//TASK (*)Remaining Float(h)
    vac_work(9),            // 67//TASK (*)Variance At Completion - Labor Units(h)
    create_date(2),         // 68//TASK (*)Added Date
    create_user(1),         // 69//TASK (*)Added By
    float_path(0),          // 77//TASK (*)Float Path
    float_path_order(0),    // 78//TASK (*)Float Path Order
    xxx(0),                 // 79 TASK
    //----------------------------------------------
    rsrc_short_name(6),     //70//RSRC Resource ID
    active_flag(7),         //71//RSRC (*)Active
    rsrc_name(1),           //72//RSRC Resource Name
    rsrc_type(0),           //73//RSRC (*)Resource Type
    unit_id(0),             //74//RSRC Unit of Measure
    role_id(0),             //75//RSRC (*)Role ID
    def_qty_per_hr(0),      //76//RSRC Default Units / Time(h/h)
    //---------------------------------------------
    task_id(5),             //80//PROJCOST Activity ID
    cost_name(0),           //81//PROJCOST Expense Item
    TASK__status_code(1),   //82//PROJCOST (*)Activity Status
    target_cost(8),         //83//PROJCOST Budgeted Cost
    act_cost(8),            //84//PROJCOST Actual Cost
    remain_cost(8),         //85//PROJCOST Remaining Cost
    total_cost(8),          //86//PROJCOST At Completion Cost
    zqq(0),                 //87//PROJCOST
    //----------------------------------------------
        //"task_id" TASKRSRC            80 Activity ID
        //"TASK__status_code" TASKRSRC  82 (*)Activity Status
        //"rsrc_id"                     30 (*)Resource ID
        //----"rsrc_short_name"             70 Resource ID
        //"role_id"                     75 Role ID
    acct_id(8),             //88//TASKRSRC Cost Account ID
        //"rsrc_type"                   73 (*)Resource Type
        //"start_date"                  15 (*)Start
        //"end_date"                    16 (*)Finish
        //"def_qty_per_hr"              76 Default Units / Time(h/h)
    qqq(0),                 //89//TASKRSRC Delete This Row
    user_data(1),           //90//USERDATA UserSettings Do Not Edit
    //-----------------------------------------------
    pred_task_id(5),        //91//TASKPRED  Predecessor
    qqqq(0),         //92//TASKPRED  Successor
    pred_type(16),          //93//TASKPRED
    lag_hr_cnt(9),          //94//TASKPRED Lag(h)
    pred_proj_id(1),        //95//TASKPRED (*)Predecessor Project
    proj_id(1),             //96//TASKPRED (*)Successor Project
    predtask__projwbs__wbs_full_name(1),//97//TASKPRED (*)Predecessor WBS
    task__projwbs__wbs_full_name(1),    //98//TASKPRED (*)Successor WBS
    delete_record_flag(1)   //99 Delete This Row
    ;
    fun getStr(obj: Any): String{
        if ((obj is String)&& (this.type <8 )) {return obj as String}
        return ""
    }
    fun getDubl(obj: Any): Double{
        if (this.type !=8 ) {return 0.0}
        return (obj as String).toDoubleOrNull()?:0.0
    }
    fun getBool(obj: Any): Boolean{
        if (this.type ==7 ) return (obj as String).endsWith('Y')
        return false
    }
    fun getInt(obj: Any): Int{
        when(this.type){
            9 -> return (obj as String).toIntOrNull()?:0
            10-> return activityType(obj as String)
            11-> return completeType(obj as String)
            12-> return constraintType(obj as String)
            13-> return durationType(obj as String)
            14-> return activStatus(obj as String)
            15-> return statusPrg(obj as String)
            16-> return relatiType(obj as String)
            else -> return -1
        }
    }
}//class PrmFild
fun relatiType(type:String): Int{
    try {
        return RelTypEnm.valueOf(type).ordinal
    }catch (e:IllegalArgumentException){ return 0 }
}//itype
//goto Serves.kt
//fun activStatus(status: String): Int {
//    return when (status) {
//        "Not Started" -> 1
//        "In Progress" -> 2
//        "Completed" -> 3
//        else -> 0
//    }
//}//status
