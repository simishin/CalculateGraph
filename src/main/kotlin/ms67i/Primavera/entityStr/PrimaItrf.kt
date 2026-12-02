package ms67i.Primavera.entityStr

import ms67i.Primavera.PrmFildEnum

/**
 * Обобщенная сущность для заданий и связей
 */
interface PrimaItrf {//PrimaveraItem
//    fun set(i: Int, obj: Any) //установка полей для объекта
    fun set(e: PrmFildEnum, obj: Any)
    fun prn(bgn: String ="",end: String =""): String{return ""}
}