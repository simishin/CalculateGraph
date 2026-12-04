package ms67i.DAOentity

import ms67i.DAO.ParametrTable

interface LinkDBase {
//    fun getParamTable(): String
    fun paramDAO(): ParametrTable
    fun get(i: Int): Any
    fun set(i: Int, itm: Any)
//    fun idName(): String    //имя столбца идентификатора
//    fun filterName(): String//имя столбца по которому можно отбирать строки, например проект
    fun id(): Long  //используется при UPDATE
    fun filter(): Int
    fun orderSql(): String {return "id"}
    fun whereSql(): String
    /**
     * Создание нового элемента с нулевым конструктором на базе имеющегося
     */
    fun newItm(): LinkDBase
}//LinkDBase
/*
Любой объект имеет уникальный идентификатор, идентификатор внутри проекта
номер проекта, статус, дату создания, крайнего автора, дату ключевых изменений (включая статус).
= все данные критерии целочисленные

Фильтрация осуществляется по статусу, номеру проекта, внутреннему идентификатору.
Выбор элемента осуществляется по уникальному идентификатору.

 */