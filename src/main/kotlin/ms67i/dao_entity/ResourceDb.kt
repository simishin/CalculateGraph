package ms67i.dao_entity
/**
 * Create 231226 in place of the current
 * ms67i.utilits.IdFieldObj data class Resource
 */
import ms67i.dao.ParametrTable
import ms67i.dao.lstResource

/*
    var id:     Long    //0 уникальный идентификатор
    var idPrj:  Int     //1 идентификатор проекта
    var idInPr: Int     //2 идентификатор внутри проекта, основной для сортировки
    var status: Int     //3 статус
    var create: Int     //4 дату создания
    var modifi: Int     //5 дату ключевых изменений (включая статус)
    var author: Int     //6 крайнего автора
    var order:  Int     //7 принудительная сортировка
 */
class ResourceDb()  : BaseItem() {
    var name:   String  = ""//7 псевдоним
    var title:  String  = ""//8 описание
    var type:   Int     =-1 //тип элемнта из списка fun resourceType(status: String): Int
    var role:   Int     =-1 //основная роль
    var unitMeasure: Int=-1 //единица измерения
    var defaultUnit: Int=-1 //количество элементов по умолчанию
    constructor(idPrj: Int) : this() { this.idPrj=idPrj }
    constructor(idPrj: Int, name: String, title: String="") : this() {
        this.idPrj=idPrj; this.name=name; this.title=title }

    companion object: CompanionObjects {
        override val parametrDAO =
            ParametrTable("ResourceDbSim${PARAM_BASE}name:varchar064*n,title:varchar0254*n," +
                    "type:int*n,role:int*n,unitMeasure:int*n,defaultUnit:int*n")
        override val newItm: LinkDBase get() = ResourceDb()
        //флаг почтения, обновления списка в памяти данными из базы
        override var isReadLst: Boolean = false
        //Последний использованный локальный идентификатор при добавлении в список lstResource
        override var lastIndexGlobal: Int = 0
        override var lastIndexProject: Int = 0
        override val lst: MutableList<LinkDBase> get() = lstResource
        var lastIndex: Int = 0
//        val lstCalendar: MutableList<LinkDBase> = mutableListOf(CalendarDb())
    }
//    fun lst(): MutableList<LinkDBase> {return lstCalendar}
    override fun isEquivalent(obj: LinkDBase): Boolean {
        if (obj !is ResourceDb) {return false}
        return  obj.name==this.name &&  obj.type==this.type && obj.role==this.role
                 && obj.unitMeasure==this.unitMeasure && obj.defaultUnit==this.defaultUnit
                &&  obj.title==this.title && obj.idPrj==this.idPrj }

    override fun paramDAO(): ParametrTable { return parametrDAO }
    override fun newItm(): LinkDBase { return ResourceDb() }

    override fun get(i: Int): Any {
        return if (i<BEG) super.get(i) else when (i) {
            BEG   -> name
            BEG+1 -> title
            BEG+2 -> type
            BEG+3 -> role
            BEG+4 -> unitMeasure
            BEG+5 -> defaultUnit
            else  -> -3
        }
    }

    override fun set(i: Int, itm: Any) {
        if (i<BEG) super.set(i, itm) else when (i) {
            BEG   -> name = itm as String
            BEG+1 -> title = itm as String
            BEG+2 -> type = itm as Int
            BEG+3 -> role = itm as Int
            BEG+4 -> unitMeasure = itm as Int
            BEG+5 -> defaultUnit = itm as Int
            else  -> return
        }
    }

    override fun toString(): String {
        return super.toString()+ "\n\t${this::class.simpleName}(n'$name', t$type',r$role'," +
                "u'$unitMeasure',d$defaultUnit', t'$title')"
    }
}//ResourseDb