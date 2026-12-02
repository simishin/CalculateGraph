package ms67i.utilits

import ms67i.Graph.entityPubl.IdTree

/**
 * Создан для получения уникального идентификатора в списке
 * назначен в: WBS
 */
interface IdFieldObj {
    fun id(): Int
//    fun put(eId:IdTree):IdFieldObj
    fun isEQ(e:IdTree):Boolean
    fun new(eId:IdTree):IdFieldObj
    fun isEQandSET(other: IdTree): Boolean{return true}
}