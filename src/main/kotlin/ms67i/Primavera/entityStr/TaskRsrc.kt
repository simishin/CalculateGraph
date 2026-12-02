package ms67i.Primavera.entityStr

import ms67i.Primavera.PrmFildEnum

data class TaskRsrc(
    val id: Int = -1,     //внутренний идентификатор
    var idTask: String = "",  //80 Activity ID
//    var idShResurs:      String="",  //70 Resource ID
    var idRole: String = "",  //75 Role ID
    var costAct: Double = 0.0, //88 Cost Account ID
    var unitTime: Double = 0.0, //76 Default Units / Time(h/h)
    var taskStat: Int = 0,      //82 (*)Activity Status
    var idResurs: String = "",  //30 (*)Resource ID
    var resrsType: String = "",  //73 (*)Resource Type
    var dataStr: String = "",  //15 (*)Start
    var dataFin: String = "",  //16 (*)Finish
) : PrimaItrf {
    //class TaskRsrc
    override fun prn(bgn: String, end: String): String {
        return "$bgn $id  \t$idTask  \t$idRole  \t$costAct \t$unitTime  $end"
    }

//    override fun set(i: Int, obj: Any) {
//        when (i) {
//            80 -> idTask = obj as String
//            75 -> idRole = obj as String
//            88 -> costAct = (obj as String).toDoubleOrNull() ?: 0.0
//            76 -> unitTime = (obj as String).toDoubleOrNull() ?: 0.0
//            82 -> taskStat = statusTask(obj as String)
//            30 -> idResurs = obj as String
//            73 -> resrsType = obj as String
//            15 -> dataStr = obj as String
//            16 -> dataFin = obj as String
//            else -> {}
//        }
//    }//set

    override fun set(e: PrmFildEnum, obj: Any) {
        when (e) {
            PrmFildEnum.task_id -> idTask = e.getStr(obj)//80
            PrmFildEnum.role_id -> idRole = e.getStr(obj)//75
            PrmFildEnum.acct_id -> costAct = e.getDubl(obj)//88
            PrmFildEnum.def_qty_per_hr -> unitTime = e.getDubl(obj)//76
            PrmFildEnum.TASK__status_code -> taskStat = e.getInt(obj)//82
            PrmFildEnum.rsrc_id -> idResurs = e.getStr(obj)//30
            PrmFildEnum.rsrc_type -> resrsType = e.getStr(obj)//73
            PrmFildEnum.start_date -> dataStr = e.getStr(obj)//15
            PrmFildEnum.end_date -> dataFin = e.getStr(obj)//16
            else -> {}
        }//when
    }//set
}//class TaskRsrc
