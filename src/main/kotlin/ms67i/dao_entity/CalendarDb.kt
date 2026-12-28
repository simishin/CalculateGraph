package ms67i.dao_entity


/**
 * Текстовые описания элементов проекта и критериев объектов
 * Создан 161026. Переделан 071226.
 */
import ms67i.dao.ParametrTable
import ms67i.dao.lstCalendar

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

    companion object : CompanionObjects{
        override val parametrDAO =
            ParametrTable("CalendarDbSim${PARAM_BASE}name:varchar064*n,parameterCalendar:varchar0254*n")
        //флаг почтения, обновления списка в памяти данными из базы
        override var isReadLst: Boolean = false
        override val newItm: LinkDBase get() = CalendarDb()
        override var lastIndexGlobal: Int = 0
        override var lastIndexProject: Int = 0
        override val lst: MutableList<LinkDBase> get() = lstCalendar
    }
//    fun lst(): MutableList<LinkDBase> {return lstCalendar}

    override fun isEquivalent(obj: LinkDBase): Boolean {
        return name.equals((obj as CalendarDb).name, true)
    }
    override fun paramDAO(): ParametrTable { return parametrDAO }
    override fun newItm(): LinkDBase { return CalendarDb() }

    override fun get(i: Int): Any {
        return if (i<BEG) super.get(i) else when (i) {
            BEG   -> name
            BEG+1 -> parameterCalendar
            else  -> -3
        }
    }

    override fun set(i: Int, itm: Any) {
        if (i<BEG) super.set(i, itm) else when (i) {
            BEG   -> name = itm as String
            BEG+1 -> parameterCalendar = itm as String
            else  -> return
        }
    }

    override fun toString(): String {
        return super.toString()+ "\nCalendarDb(name='$name', tabel='$parameterCalendar')"
    }
}//class TitleDb
