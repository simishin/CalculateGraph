package ms67i.dao_entity
/**
 * Создан 271226 вместо data class Wbs и как сущность
 * для любого линейного описания. Для разделения описаний предназначен type.
 * Идентификатор внутренний предполагаю НЕ сквозным. Для каждого проекта свой
 */
import ms67i.dao.ParametrTable
import ms67i.dao.lstTreeWbs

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
class TreeWbsDb(): BaseItem() {
    var type: Int = -1      // 7 псевдоним
    var level:  Int=-1      // 8 уровень вложенности
    var root:   Int=-1      // 9 ссылка не верхний уровень
    var category: Int=-1    //10 категория (НЕ учавствует в сравнении элементов)
    var name:  String=""    //11 наименование (зазделенное точками)
    var title: String = ""  //12 описание (НЕ учавствует в сравнении элементов)

    constructor(type:Int, idPrj:Int, name:String="", level:Int=-1,root:Int=-1,idInPr:Int=-1, title:String=""):this() {
        this.idPrj=idPrj; this.idInPr=idInPr; this.type=type; this.level=level; this.root=root;this.name=name; this.title=title }

    companion object: CompanionObjects {
        override val parametrDAO =
            ParametrTable("${this::class.simpleName}Sim${PARAM_BASE}type:int*n," +
                    "level:int*n,root:int*n,category:int*n,name:varchar063*n,title:varchar063*n")
        override val newLinkBase: LinkDBase get() = TreeWbsDb()
        //флаг почтения, обновления списка в памяти данными из базы
        override var isReadLst: Boolean = false
        //Последний использованный локальный идентификатор при добавлении в список lstResource
        override var lastIndexGlobal: Int = 0
        override var lastIndexProject: Int = 0
        override val lst: MutableList<LinkDBase> get() = lstTreeWbs
    }

    override fun isEquivalent(obj: LinkDBase): Boolean {
        if (this === obj) return true
        if (javaClass != obj.javaClass) return false
        obj as TreeWbsDb
        val b = (this.idInPr==obj.idInPr)or(this.idInPr<0)or(obj.idInPr<0)
        return this.type==obj.type && this.idPrj==obj.idPrj &&
                this.name==obj.name &&
                this.level==obj.level &&this.root==obj.root && b
//        return super.isEquivalent(obj)
    }

    override fun paramDAO(): ParametrTable { return parametrDAO }
    override fun get(i: Int): Any {
        return if (i<BEG) super.get(i) else when (i) {
            BEG   -> type
            BEG+1 -> level
            BEG+2 -> root
            BEG+3 -> category
            BEG+4 -> name
            BEG+5 -> title
            else  -> ErrorPrnt.BEYOND_THE_RANGE.prn("class TreeWBS.get()")
        }
    }
    override fun set(i: Int, itm: Any) {
        if (i<BEG) super.set(i, itm) else when (i) {
            BEG   -> type = itm as Int
            BEG+1 -> level= itm as Int
            BEG+2 -> root= itm as Int
            BEG+3 -> category= itm as Int
            BEG+4 -> name = itm as String
            BEG+5 -> title = itm as String
            else  -> ErrorPrnt.BEYOND_THE_RANGE.prn("class TreeWBS.set()")
        }
    }
    override fun toString(): String {
        return super.toString()+ "\n\t${this::class.simpleName}(tp$type Lv$level Rt$root `$name` '$title')" }
}