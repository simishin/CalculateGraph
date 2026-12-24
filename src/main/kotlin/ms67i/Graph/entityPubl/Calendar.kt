package ms67i.Graph.entityPubl

/**
 * 231226 выведен из работы и замещен class CalendarDb(): BaseItem()
 */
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

