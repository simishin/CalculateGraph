package ms67i.Graph.entityPubl

import ms67i.utilits.IdFieldObj

data class Resourse(
    var idt: IdTree = IdTree("", -1, -1, "", -1),
    var descript: String = "",//описание
    var category: Int = -1//категория
) : IdFieldObj {
    //WBS
    override fun id(): Int { return idt.id }
    override fun isEQ(e: IdTree): Boolean { return this.idt == e }
    override fun new(eId: IdTree): IdFieldObj { return Resourse(eId) }

    /**
     * compare(it==elm): id,name,titl==id,name,titl
     * -1,xxx,xxxxx== x,xxx,xxxx FALSE
     *  2,xxx,xxxxx== 2,xxx,xxxx  TRUE
     *  2,aNm,aTitl==-1,aNm,aTitl TRUE
     *  2,aNm,xxxxx==-1,aNm,xxxxx TRUE
     *  2,xxx,aTitl==-1,xxx,aTitl TRUE!!!!
     *  2,___,aTitl==-1,aNm,aTitl TRUE+SET
     *  2,aNm,_____==-1,aNm,aTitl TRUE+SET
     *  2,bNm,xxxxx==-1,aNm,xxxxx FALSE=>ADD
     *  2,bNm,aTitl==-1,aNm,aTitl FALSE=>ADD
     *  2,bNm,bTitl==-1,aNm,aTitl FALSE=>ADD
     *  2,aNm,bTitl==-1,aNm,aTitl TRUE
     */
    override fun isEQandSET(other: IdTree): Boolean {
        if (this.id() < 0) return false
        if (this.id() == other.id) return true
        return this.idt.isEQandSET(other)
    }//isEQandSET
}//Resourse
