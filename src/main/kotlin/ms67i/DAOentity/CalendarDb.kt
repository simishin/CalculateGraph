package ms67i.DAOentity


/**
 * Текстовые описания элементов проекта и критериев объектов
 * Создан 161026. Переделан 071226.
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
class CalendarDb()  : BaseItem() {//AuthorDb
    var name: String = ""       //7 псевдоним
    var parameterCalendar: String = ""   //8 описание
    constructor(idPrj: Int) : this() { this.idPrj=idPrj }
    constructor(idPrj: Int, name: String) : this() { this.idPrj=idPrj; this.name=name }

    companion object {
        val parametrDAO =
            ParametrTable("CalendarDbSim${paramBase}name:varchar064*n,parameterCalendar:varchar0254*n")
        //флаг почтения, обновления списка в памяти данными из базы
        var isReadLst: Boolean = false
//        val lst: MutableList<LinkDBase> = mutableListOf(CalendarDb())
    }
//    fun lst(): MutableList<LinkDBase> {return lstCalendar}

    override fun isEquivalent(obl: LinkDBase): Boolean {
        return name.equals((obl as CalendarDb).name, true)
    }
    override fun paramDAO(): ParametrTable { return parametrDAO }
    override fun newItm(): LinkDBase { return CalendarDb() }

    override fun get(i: Int): Any {
        return if (i<beg) super.get(i) else when (i) {
            beg   -> name
            beg+1 -> parameterCalendar
            else  -> -3
        }
    }

    override fun set(i: Int, itm: Any) {
        if (i<beg) super.set(i, itm) else when (i) {
            beg   -> name = itm as String
            beg+1 -> parameterCalendar = itm as String
            else  -> return
        }
    }

    override fun toString(): String {
        return super.toString()+ "\nCalendarDb(name='$name', tabel='$parameterCalendar')"
    }
}//class TitleDb
