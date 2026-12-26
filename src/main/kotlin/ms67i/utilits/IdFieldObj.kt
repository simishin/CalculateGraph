package ms67i.utilits

import ms67i.graph.entityPubl.IdTree

/**
 * Создан для получения уникального идентификатора в списке
 * назначен в: WBS
 * вызывается из:
 * data class Calendar
 * data class EdgeTask
 * class PrimTask(idEtm: Int) : PrimaItrf, IdFieldObj
 * data class Prodject
 * data class Resourse
 * data class WBS
 * data class WbsCategory
 */
interface IdFieldObj {
    fun id(): Int
//    fun put(eId:IdTree):IdFieldObj
    fun isEQ(e:IdTree):Boolean
    fun new(eId:IdTree):IdFieldObj
    fun isEQandSET(other: IdTree): Boolean{return true}
}