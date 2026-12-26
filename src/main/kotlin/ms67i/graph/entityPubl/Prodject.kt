package ms67i.graph.entityPubl

import ms67i.utilits.IdFieldObj

data class Prodject(
    var id:     Int=-1,    //внутреннний идентификатор
    var title:  String="", //инентификатор проекта примаверы
    var description: String ="",//описание проекта
    var idCalk: Int =-1   //внутреннний идентификатор календаря
): IdFieldObj{
    //----------IdFieldObj----------
    override fun id(): Int { return id }
    override fun isEQ(e: IdTree): Boolean { return this.title==e.name }
    override fun new(eId: IdTree): IdFieldObj {
        return Prodject(eId.id,eId.name) }
}//Prodject