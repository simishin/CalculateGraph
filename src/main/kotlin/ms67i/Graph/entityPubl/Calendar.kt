package ms67i.Graph.entityPubl

import ms67i.utilits.IdFieldObj
import kotlin.math.ceil

data class Calendar(
    var idt: IdTree= IdTree("",-1,-1,"",-1),
    var descript: String="",//описание
    var category: Int=-1//категория
): IdFieldObj {//WBS
    override fun id(): Int { return idt.id }
    override fun isEQ(e: IdTree): Boolean { return this.idt==e }
    override fun new(eId: IdTree): IdFieldObj { return Calendar(eId) }
    fun countDay(h: Int): Int{return ceil((h/8.0).toFloat()).toInt()}
}//Calendar

//    val idTree: IdTree
//):TreeObjects {//Calendar
//    constructor():this(IdTree())
//    override fun new(): TreeObjects {
//       return Calendar(IdTree(this.getID().title,this.getID().level,this.getID().root)) }
//
//    override fun setID(id: Int) { idTree.id=id }
//    override fun getID(): IdTree { return idTree }
//
//    override fun setID(root: Int, level: Int, name: String): TreeObjects {
//        idTree.root=root
//        idTree.level=level
//        idTree.title=name
//        return this
//    }
//}
