package ms67i.DAOentity
/**
 * Create 231226 in place of the current
 * ms67i.utilits.IdFieldObj data class Resource
 */
import ms67i.DAO.ParametrTable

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

    companion object {
        val parametrDAO =
            ParametrTable("ResourceDbSim${paramBase}name:varchar064*n,title:varchar0254*n," +
                    "type:int*n,role:int*n,unitMeasure:int*n,defaultUnit:int*n")
        //флаг почтения, обновления списка в памяти данными из базы
        var isReadLst: Boolean = false
        //Последний использованный локальный идентификатор при добавлении в список lstResource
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
        return if (i<beg) super.get(i) else when (i) {
            beg   -> name
            beg+1 -> title
            beg+2 -> type
            beg+3 -> role
            beg+4 -> unitMeasure
            beg+5 -> defaultUnit
            else  -> -3
        }
    }

    override fun set(i: Int, itm: Any) {
        if (i<beg) super.set(i, itm) else when (i) {
            beg   -> name = itm as String
            beg+1 -> title = itm as String
            beg+2 -> type = itm as Int
            beg+3 -> role = itm as Int
            beg+4 -> unitMeasure = itm as Int
            beg+5 -> defaultUnit = itm as Int
            else  -> return
        }
    }

    override fun toString(): String {
        return super.toString()+ "\n${this::class.simpleName} ResourceDb(n'$name', t$type',r$role'," +
                "u'$unitMeasure',d$defaultUnit', t'$title')"
    }
}//ResourseDb