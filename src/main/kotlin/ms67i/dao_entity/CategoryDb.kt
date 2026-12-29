package ms67i.dao_entity

/**
 * Создан 261226 вместо data class WbsCategory и как сущность
 * для любого линейного описания. Для разделения описаний предназначен type.
 * Идентификатор внутренний предполагаю сквозным.
 */
import ms67i.dao.ParametrTable
import ms67i.dao.lstCategory

class CategoryDb(): BaseItem()  {
    var type: Int = -1       //7 псевдоним
    var title: String = ""   //8 описание
    constructor(idPrj: Int) : this() { this.idPrj=idPrj }
    constructor(idPrj: Int, type: Int, title: String="") : this() {
        this.idPrj=idPrj; this.type=type; this.title=title }
    companion object: CompanionObjects {
        override val parametrDAO =
        ParametrTable("BaseItemSim${PARAM_BASE}type:int*n,title:varchar063*n")
        //флаг почтения, обновления списка в памяти данными из базы
        override val newLinkBase: LinkDBase get() = CategoryDb()
        override var isReadLst: Boolean = false
        //Последний использованный локальный идентификатор при добавлении в список lstResource
        override var lastIndexGlobal: Int = 0
        override var lastIndexProject: Int = 0
        override val lst: MutableList<LinkDBase> get() = lstCategory
        var lastIndex: Int = 0
    }
//    override fun newItm(): LinkDBase { return CategoryDb() }
    override fun paramDAO(): ParametrTable { return parametrDAO }
    override fun get(i: Int): Any {
        return if (i<BEG) super.get(i) else when (i) {
            BEG   -> type
            BEG+1 -> title
            else  -> -3
        }
    }
    override fun set(i: Int, itm: Any) {
        if (i<BEG) super.set(i, itm) else when (i) {
            BEG   -> type = itm as Int
            BEG+1 -> title = itm as String
            else  -> return
        }
    }
    override fun toString(): String {
        return super.toString()+ "\n\t${this::class.simpleName}(y$type', '$title')" }
}//Category