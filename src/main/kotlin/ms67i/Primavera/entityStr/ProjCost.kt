package ms67i.Primavera.entityStr

import ms67i.Primavera.PrmFildEnum

data class ProjCost(
    val id:     Int=-1,      //внутренний идентификатор
    var idName: String="",   //80 Activity ID
    var title:  String="",   //81 Expense Item
    var status: String="",   //82 (*)Activity Status
    var costBud: Double=0.0, //83 Budgeted Cost
    var costAct: Double=0.0, //84 Actual Cost
    var costRem: Double=0.0, //85 Remaining Cost
    var costCmp: Double=0.0, //86 At Completion Cost
):PrimaItrf{//class ProjCost
    override fun prn(bgn: String, end: String): String {
        return "$bgn $id  \t$idName  \t$title  \t$status \t$costRem  $end"
    }
//    override fun set(i: Int, obj: Any) {
//        when (i) {
//            80-> idName = obj as String
//            81-> title  = obj as String
//            82-> status = obj as String
//            83->costBud =(obj as String).toDoubleOrNull()?:0.0
//            84->costAct =(obj as String).toDoubleOrNull()?:0.0
//            85->costRem =(obj as String).toDoubleOrNull()?:0.0
//            86->costCmp =(obj as String).toDoubleOrNull()?:0.0
//            else -> {}
//        }
//    }//set

    override fun set(e: PrmFildEnum, obj: Any) {
        when (e) {
            PrmFildEnum.task_id-> idName =e.getStr(obj)//80
            PrmFildEnum.cost_name-> title  =e.getStr(obj)//81
            PrmFildEnum.TASK__status_code-> status =e.getStr(obj)//82
            PrmFildEnum.target_cost->costBud =e.getDubl(obj)//83
            PrmFildEnum.act_cost->costAct =e.getDubl(obj)//84
            PrmFildEnum.remain_cost->costRem =e.getDubl(obj)//85
            PrmFildEnum.total_cost->costCmp =e.getDubl(obj)//86
            else -> {}
        }//when
    }

}