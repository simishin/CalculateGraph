package ms67i.Graph.entityPubl

import ms67i.utilits.IdFieldObj

data class WbsCategory(
    var title:  String="",//наименование
    var id:     Int=-1,//идентификатор
): IdFieldObj{
    //    constructor():this("",-1)
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as WbsCategory
        if ((id<0) or (other.id<0)) {
            if (title != other.title) return false
        }
        else if (id != other.id) return false
        return true
    }//equals

    override fun toString(): String { return " $id \t'$title'" }
//    override fun hashCode(): Int { return title.hashCode() }
    override fun hashCode(): Int { return id }
    //----------IdFieldObj----------
    override fun id(): Int { return id }
    override fun isEQ(e: IdTree): Boolean { return this.title==e.name }
    override fun new(eId: IdTree): IdFieldObj {
        return WbsCategory(eId.name,eId.id) }
}
