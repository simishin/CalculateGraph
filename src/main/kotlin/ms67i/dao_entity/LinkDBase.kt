package ms67i.dao_entity

import ms67i.dao.ParametrTable
/**
 *  Используется в вызове классов:
 *  abstract class BaseItem
 *  class AuthorDb() : BaseItem()
 *  class ProjectDb: BaseItem()
 *  class CalendarDb()
 *  class ResourceDb()  : BaseItem()
 *  class EdgeDb: BaseItem()
 *  class KnotDb :BaseItem()
 *  class CellErrorQ : LinkDBase
 *  class TitleDb()  : BaseItem()
 */
interface LinkDBase {
    var id: Long
    var idPrj:  Int
    var idInPr: Int
    var orderI: Int
    var status: Int
    fun paramDAO(): ParametrTable
    fun get(i: Int): Any
    fun set(i: Int, itm: Any)
//    fun id(): Long  //используется при UPDATE
    fun orderSql(): String {return "id"}
//    fun whereSql(one: Boolean): String
    fun isEquivalent(obj: LinkDBase):Boolean  {return false }
//    fun lst(): MutableList<LinkDBase>
    /**
     * Создание нового элемента с нулевым конструктором на базе имеющегося
     */
//    fun newItm(): LinkDBase
    /**
     * Позиция с которой начинаются параметры изменяемые при расчете и не влияющие на "modifiData"
     * Если значение меньше BaseItem.beg, то динамических параметров нет у конкретного класса.
     * Предназначено для формирования SQL запроса на обновление данных
     */
    val begTime: Int //
        get() = BaseItem.BEG-1
}//LinkDBase
/*
Любой объект имеет уникальный идентификатор, идентификатор внутри проекта
номер проекта, статус, дату создания, крайнего автора, дату ключевых изменений (включая статус).
= все данные критерии целочисленные

Фильтрация осуществляется по статусу, номеру проекта, внутреннему идентификатору.
Выбор элемента осуществляется по уникальному идентификатору.

 */