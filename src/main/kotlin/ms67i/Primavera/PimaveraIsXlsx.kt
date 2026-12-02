package ms67i.Primavera

import ms67i.JsonXlsx.entityJSON.SerializMs67i
import ms67i.JsonXlsx.entityJSON.SheetXlsxJson
import ms67i.Primavera.entityStr.PrimRelation
import ms67i.Primavera.entityStr.PrimTask
import ms67i.Primavera.entityStr.PrimUnit
import ms67i.Primavera.entityStr.PrimUser
import ms67i.Primavera.entityStr.PrimaItrf
import ms67i.Primavera.entityStr.ProjCost
import ms67i.Primavera.entityStr.Rsrc
import ms67i.Primavera.entityStr.TaskRsrc

/**
 * Создан 250626 для преобразованияданныхсформированный примарерой в виде XLSX
 * файла, предварительно преобразованного в JSON во внутреннюю структуру типа
 * "примавера" и выполнения обратного преобразования
 */
object PimaveraIsXlsx {
    val lstTask = ArrayList<PrimTask>() //список работ
    var lstRelation = ArrayList<PrimRelation>()//список зависимостей
    val lstProjCost = ArrayList<ProjCost>()//затраты
    val lstRsrc = ArrayList<Rsrc>()//список ресурсов
    val lstTaskRsrc = ArrayList<TaskRsrc>()//назначение ресурсов
    var itmUser: PrimUser? = null //служебная информация для расшифровки
    /**
     * Преобразование таблицы представленных в формате JSON в массивы заданий
     */
//    fun detectE(arr: ArrayList<SerializMs67i>) {
//        lstTask.clear()
//        lstRelation.clear()
//        lstProjCost.clear()
//        lstRsrc.clear()
//        lstTaskRsrc.clear()
//        println("=> ${arr.size}")
//        var itmPrim: PrimaItrf =initItm(1)
//        for (jSheet in arr) {
//            if (jSheet !is SheetXlsxJson) { continue }
//
//            val etmSheet = jSheet as SheetXlsxJson
//            var typeSheet = testType(etmSheet.name)
//            if (typeSheet <= 0) continue
//            if (etmSheet.lstCell.isEmpty()) continue
//            val dsf = etmSheet.lstCell
//            println("size lstCell "+dsf.size+"  \t$typeSheet \t:${etmSheet.name}")
//
//            var arx = IntArray(sizeType)
//            //проход по всем записям ячеек
//            var jRow: Int
//            var kRow = 0
//            var jCol: Int
//            for (itmCell in etmSheet.lstCell) {
//                jRow = itmCell.getiRow()
//                jCol = itmCell.getiCol()
//                if (jRow<2){//анализ шапки
//                    if (jRow==1 )continue //пропускаю вторую строку
//
//                    val  x = jCol - arx.size
//                    if (x >= 0)
//                        arx = arx.plus(IntArray(x+1))
//
//                    val ss = if (itmCell.obj is String) itmCell.obj as String else ""
//                    if (ss.isEmpty()) continue
//                    arx[jCol] = decType(ss) //PrmFild
//                    continue
//                }
//                //Это новая строка
////                if ((jRow != kRow) && ( jRow>2 )){ нельзя т.к. Последняя таблица не распознается
//                if ((jRow != kRow) ){
//                    kRow=jRow
//                    itmPrim = initItm(typeSheet)//определяем тип объекта
//                }
//                itmPrim.set(arx[jCol],itmCell.obj)
//            }//for cell
//        }//for sheet
//        return
//    }//fun detect-------------------------------------
    fun detect(arr: ArrayList<SerializMs67i>) {
        lstTask.clear()
        lstRelation.clear()
        lstProjCost.clear()
        lstRsrc.clear()
        lstTaskRsrc.clear()
        println("=> ${arr.size}")
        var itmPrim: PrimaItrf =initItm(1)
        for (jSheet in arr) {
            if (jSheet !is SheetXlsxJson) { continue }

            val etmSheet = jSheet as SheetXlsxJson
            var typeSheet = testType(etmSheet.name)
            if (typeSheet <= 0) continue
            if (etmSheet.lstCell.isEmpty()) continue
            val dsf = etmSheet.lstCell
            println("size lstCell "+dsf.size+"  \t$typeSheet \t:${etmSheet.name}")

//            var arx = IntArray(sizeType)
            var arx = Array<PrmFildEnum>(sizeType, { PrmFildEnum.z })
            //проход по всем записям ячеек
            var jRow: Int
            var kRow = 0
            var jCol: Int
            for (itmCell in etmSheet.lstCell) {
                jRow = itmCell.getiRow()
                jCol = itmCell.getiCol()
                if (jRow<2){//анализ шапки
                    if (jRow==1 )continue //пропускаю вторую строку

                    val  x = jCol - arx.size
                    if (x >= 0)
                        arx = arx.plus(Array<PrmFildEnum>(x+1, { PrmFildEnum.z }))

                    val ss = if (itmCell.obj is String) itmCell.obj as String else ""
                    if (ss.isEmpty()) continue
//                    arx[jCol] = decType(ss) //PrmFild
                    try {
                        arx[jCol] = PrmFildEnum.valueOf(ss)
                    }catch (e:IllegalArgumentException){}
                    continue
                }
                //Это новая строка
//                if ((jRow != kRow) && ( jRow>2 )){ нельзя т.к. Последняя таблица не распознается
                if ((jRow != kRow) ){
                    kRow=jRow
                    itmPrim = initItm(typeSheet)//определяем тип объекта
                }
                itmPrim.set(arx[jCol],itmCell.obj)
            }//for cell
        }//for sheet
        return
    }//fun detect-------------------------------------
    /**
     * Функция разукрупнения алгоритма расшифровки object PimaveraIsXlsx fun detect
     * создание пустого элемента для включения в список и заполнения данными
     * вызывается из L:27,69
     */
    fun initItm(type: Int): PrimaItrf {
        var rez: PrimaItrf
        when(type){
            1 -> {
                rez = PrimTask(lstTask.size)
                lstTask.add(rez)
//                val a = rez.id
//                val x= TaskDescript(a)
//                lstTaskDsc.add(x)
            }
            2 -> {
                rez = PrimRelation( "", "", 0, 0)
                lstRelation.add(rez)
            }
            3 -> {
                rez = ProjCost()
                lstProjCost.add(rez)
            }
            4 -> {
                rez = Rsrc(lstRsrc.size)
                lstRsrc.add(rez)
            }
            5 -> {
                rez = TaskRsrc()
                lstTaskRsrc.add(rez)
            }
            6 -> {
                rez = PrimUser()
                itmUser = rez
            }
            else -> rez = PrimUnit()
        }
        return rez
    }//initItm

    /**
     * Заполнение полей по таблице работ
     * просматриваем таблицу работ и по текстовому идентификатору работы
     * устанавливает присвоенный ей числовой идентификатор в поля связей
     */
    fun setingsIdTask(){
        for (itm in lstRelation){
            if (itm.prdId==-1 && itm.prdNm.isNotEmpty())
                for (itmq in lstTask)
                    if (itmq.actId==itm.prdNm){
                        itm.prdId = itmq.id
                        break
                }
            if (itm.susId==-1 && itm.susNm.isNotEmpty())
                for (itmq in lstTask)
                    if (itmq.actId==itm.susNm){
                        itm.susId = itmq.id
                        break
                    }
        }//for lstRelation
    }

    /**
     * Полный список листов, которые формирует Primavera в XLSX
     * Сопоставление имени листа с номером для дальнейшей обработки
     */
    fun testType(name: String ): Int {
        if (name.isEmpty()) return -1
        return when (name) {
            "TASK"      ->1//Задание
            "TASKPRED"  ->2//Связи между работами
            "PROJCOST"  ->3//Затраты назначенные работе
            "RSRC"      ->4//список ресурсов
            "TASKRSRC"  ->5//назначение ресурсов работе
            "USERDATA"  ->6//описание уставок
            else -> 0
        }
    }//testType
    /**
     * Начальное количество элементов массива для обработки
     * листов таблиц.
     * Используется в Object PimaveraIsXlsx fun detect()
     */
    val sizeType= 5
    /**
     *  Сопоставление имени поля на листе с номером.
     *  Используется в Object PimaveraIsXlsx fun detect()
     */
    fun decType(str:String):Int{
        //0 = заполнение массива definishen
        if (str.isEmpty()) return -2
        return when (str) {
            "delete_record_flag"-> 0// Delete This Row
            "task_code"         -> 1//TASK Activity ID
            "status_code"       -> 2//TASK Activity Status
            "wbs_id"            -> 3//TASK WBS Code
            "task_name"         -> 4//TASK Activity Name
            "cstr_type"         -> 5//TASK Primary Constraint
            "cstr_type2"        -> 6//TASK Secondary Constraint
            "clndr_id"          -> 7//TASK Calendar Name
            "target_drtn_hr_cnt"-> 8//TASK Original Duration(h)
            "remain_drtn_hr_cnt"-> 9//TASK Remaining Duration(h)
            "cstr_date"         -> 10//TASK Primary Constraint Date
            "cstr_date2"        -> 11//TASK Secondary Constraint Date
            "duration_type"     -> 12//TASK (*)Duration Type
            "act_start_date"    -> 13//TASK Actual Start
            "act_end_date"      -> 14//TASK Actual Finish
            "start_date"        -> 15//TASK (*)Start
            "end_date"          -> 16//TASK (*)Finish
            "early_end_date"    -> 17//TASK (*)Early Finish
            "early_start_date"  -> 18//TASK (*)Early Start
            "late_end_date"     -> 19//TASK (*)Late Finish
            "late_start_date"   -> 20//TASK (*)Late Start
            "expect_end_date"   -> 21//TASK (*)Expected Finish
            "expect_???_date"   -> 22//TASK (*)Expected Start !!!!!!!!
            "pred_details"      -> 23//TASK (*)Predecessor Details (A1010: FS 12, A1020: FS)
            "succ_details"      -> 24//TASK (*)Successor Details
            "act_drtn_hr_cnt"   -> 25//TASK (*)Actual Duration(h)
            "total_drtn_hr_cnt" -> 26//TASK (*)At Completion Duration(h)
            "base_drtn_hr_cnt"  -> 27//TASK (*)BL Project Duration(h)
            "primary_base_drtn_hr_cnt"  -> 28//TASK (*)BL1 Duration(h)
            "free_float_hr_cnt" -> 29//TASK (*)Free Float(h)
            "rsrc_id"           -> 30//TASK (*)Resource ID
            "total_float_hr_cnt"-> 31//TASK (*)Total Float(h)
            "task_type"         -> 32//TASK (*)Activity Type
            "critical_flag"     -> 33//TASK (*)Critical
            "project__proj_short_name"  -> 34//TASK (*)Project ID
            "project__proj_name"-> 35//TASK (*)Project Name
            "projwbs__status_code"      ->36//TASK (*)Project Status
            "projwbs__phase_id" -> 37//TASK (*)WBS Category
            "wbs_name"          -> 38//TASK (*)WBS Name
            "wbs_path"          -> 39//TASK (*)WBS Path
            "resource_list"     -> 40//TASK (*)Resources (Semion, vasiz-3, vasia-2, sde)
            "target_end_date"   -> 41//TASK (*)Planned Finish
            "target_start_date" -> 42//TASK (*)Planned Start
            "external_early_end_date"   -> 43//TASK (*)External Early Finish !!!!
            "external_early_start_date" -> 44//TASK (*)External Early Start
            "external_late_end_date"    -> 45//TASK (*)External Late Finish
            "external_late_start_date"  -> 46//TASK (*)External Late Start !!!!
            "priority_type"     -> 47//TASK (*)Activity Leveling Priority (3 - Normal)
            "projwbs__anticip_end_date"  -> 48//TASK (*)Anticipated Finish
            "projwbs__anticip_start_date"-> 49//TASK (*)Anticipated Start
            "base_end_date"     -> 50//TASK (*)BL Project Finish
            "base_start_date"   -> 51//TASK (*)BL Project Start
            "primary_base_end_date"     -> 52//TASK (*)BL1 Finish
            "primary_base_start_date"   -> 53//TASK (*)BL1 Start
            "secondary_base_end_date"   -> 54//TASK (*)BL2 Finish
            "secondary_base_start_date" -> 55//TASK (*)BL2 Start
            "tertiary_base_end_date"    -> 56//TASK (*)BL3 Finish
            "tertiary_base_start_date"  -> 57//TASK (*)BL3 Start
            "pred_list"         -> 58//TASK (*)Predecessors (A1000, A1010)
            "succ_list"         -> 59//TASK (*)Successors
            "reend_date"        -> 60//TASK (*)Remaining Early Finish
            "restart_date"      -> 61//TASK (*)Remaining Early Start
            "rem_late_end_date" -> 62//TASK (*)Remaining Late Finish
            "rem_late_start_date"-> 63//TASK (*)Remaining Late Start
            "resume_date"       -> 64//TASK (*)Resume Date
            "suspend_date"      -> 65//TASK (*)Suspend Date
            "remain_float_hr_cnt"-> 66//TASK (*)Remaining Float(h)
            "vac_work"-> 67//TASK (*)Variance At Completion - Labor Units(h)
            "create_date"-> 68//TASK (*)Added Date
            "create_user"-> 69//TASK (*)Added By
            "float_path"-> 77//TASK (*)Float Path
            "float_path_order"-> 78//TASK (*)Float Path Order
            ""-> 79//TASK
            //----------------------------------------------

            "rsrc_short_name"   ->70//RSRC Resource ID
            "active_flag"       ->71//RSRC (*)Active
            "rsrc_name"         ->72//RSRC Resource Name
            "rsrc_type"         ->73//RSRC (*)Resource Type
            "unit_id"           ->74//RSRC Unit of Measure
            "role_id"           ->75//RSRC (*)Role ID
            "def_qty_per_hr"    ->76//RSRC Default Units / Time(h/h)

            //---------------------------------------------
            "task_id"           ->80//PROJCOST Activity ID
            "cost_name"         ->81//PROJCOST Expense Item
            "TASK__status_code" ->82//PROJCOST (*)Activity Status
            "target_cost"       ->83//PROJCOST Budgeted Cost
            "act_cost"          ->84//PROJCOST Actual Cost
            "remain_cost"       ->85//PROJCOST Remaining Cost
            "total_cost"        ->86//PROJCOST At Completion Cost
            "z"        ->87//PROJCOST
            //----------------------------------------------
            //"task_id" TASKRSRC            80 Activity ID
            //"TASK__status_code" TASKRSRC  82 (*)Activity Status
            //"rsrc_id"                     30 (*)Resource ID
            //----"rsrc_short_name"             70 Resource ID
            //"role_id"                     75 Role ID
            "acct_id"           ->88//TASKRSRC Cost Account ID
            //"rsrc_type"                   73 (*)Resource Type
            //"start_date"                  15 (*)Start
            //"end_date"                    16 (*)Finish
            //"def_qty_per_hr"              76 Default Units / Time(h/h)
//            "delete_record_flag"->89//TASKRSRC Delete This Row
            "user_data"         ->90//USERDATA UserSettings Do Not Edit
            //-----------------------------------------------

            "pred_task_id"      ->91//TASKPRED  Predecessor
//            "task_id"           ->92//TASKPRED  Successor
            "pred_type"         ->93//TASKPRED
            "lag_hr_cnt"        ->94//TASKPRED Lag(h)
            "pred_proj_id"      ->95//TASKPRED (*)Predecessor Project
            "proj_id"           ->96//TASKPRED (*)Successor Project
            "predtask__projwbs__wbs_full_name"  ->97//TASKPRED (*)Predecessor WBS
            "task__projwbs__wbs_full_name"  ->98//TASKPRED (*)Successor WBS
            else -> -1
        }
    }//decType
}//Object PimaveraIsXlsx