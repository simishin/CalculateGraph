package ms67i.primavera.entityStr

import ms67i.primavera.PrmFildEnum

/**
 * Обобщенная сущность для преобразования записей JSON в объекты
 * class PrimUser:
 * class PrimUnit:
 * class PrimTask(idEtm: Int) :
 * class PrimRelation( prdNm: String, susNm: String, typ: Int, lag: Int) :
 */
interface PrimaItrf {//PrimaveraItem
//    fun set(i: Int, obj: Any) //установка полей для объекта
    fun set(e: PrmFildEnum, obj: Any)
    fun prn(bgn: String ="",end: String =""): String{return ""}
}