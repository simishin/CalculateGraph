package ms67i.Graph.entityPubl

import ms67i.utilits.IdFieldObj

data class WBS(
    var idt: IdTree= IdTree("",-1,-1,"",-1),
    var descript: String="",//описание
    var category: Int=-1//категория
): IdFieldObj {//WBS
    override fun id(): Int { return idt.id }
//    override fun put(eId: IdTree): IdFieldObj {
//        idt = eId
//        return this
////        return this.copy()
//    }

    override fun isEQ(e: IdTree): Boolean { return this.idt==e }
    override fun new(eId: IdTree): IdFieldObj { return WBS(eId) }
}
