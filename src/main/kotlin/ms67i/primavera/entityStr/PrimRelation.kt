package ms67i.primavera.entityStr

import ms67i.primavera.PrmFildEnum

/**
 * Создан 260625 в рамках проекта CalculateGraph.
 * Описывает зависимости между работами полученные при
 * расшифровке листа TASKPRED файла XLSX, формируемым Primavera
 */
class PrimRelation( prdNm: String, susNm: String, typ: Int, lag: Int) : PrimaItrf {
    var prdId:  Int=-1
    var susId:  Int=-1
    var prdNm:  String=prdNm
    var susNm:  String=susNm
    var typReal: Int=typ
    var lag: Int=lag

    override fun prn(bgn: String, end: String): String {
        return "$bgn p$prdId  \ts$susId  \t'$prdNm'  \t'$susNm' \tt$typReal \t#$lag $end"
    }

    override fun set(e: PrmFildEnum, obj: Any) {
        when (e) {
            PrmFildEnum.pred_task_id ->prdNm = e.getStr(obj)
            PrmFildEnum.task_id-> susNm = e.getStr(obj)
            PrmFildEnum.pred_type ->typReal = e.getInt(obj)
            PrmFildEnum.lag_hr_cnt->lag = e.getInt(obj)
            else -> {}
        }
    }
}//PrimRelation