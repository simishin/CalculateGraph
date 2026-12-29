package ms67i.dao_entity


/**
 * Текстовые описания элементов проекта и критериев объектов
 * Создан 161026. Переделан 071226.
 */
import ms67i.dao.ParametrTable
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
class TitleDb()  : BaseItem() {//AuthorDb
var name: String = ""       //7 псевдоним
    var descript: String = ""   //8 описание
    companion object val parametrDAO =
        ParametrTable("TitleDbSim${PARAM_BASE}name:varchar032*n,descript:varchar0101*n")

    override fun paramDAO(): ParametrTable { return parametrDAO }
//    override fun newItm(): LinkDBase { return TitleDb() }

    override fun get(i: Int): Any {
        return if (i<BEG) super.get(i) else when (i) {
            BEG   -> name
            BEG+1 -> descript
            else  -> -3
        }
    }

    override fun set(i: Int, itm: Any) {
        if (i<BEG) super.set(i, itm) else when (i) {
            BEG   -> name = itm as String
            BEG+1 -> descript = itm as String
            else  -> return
        }
    }

    override fun toString(): String {
        return super.toString()+ "\nTitleDb(name='$name', descript='$descript')"
    }
}//class TitleDb
