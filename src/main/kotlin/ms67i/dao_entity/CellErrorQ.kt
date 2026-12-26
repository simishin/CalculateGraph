/**
 * Создан 210925 для регистрации информации о сбоях в обработке исходного файла
 * @author simish
 */
package ms67i.dao_entity

import ms67i.dao.ParametrTable
import kotlin.text.take

/**
 * Класс модифицирован 260925 для взаимодействия с базой class CellError
 * @author mishin@CONSTELLATION.LOCAL
 */
class CellErrorQ : LinkDBase {//CellErrorQ
    //class CellError

    var id: Int? = null //идентификатор в базе
    var typeError: Int
    var objToString: String? //обрезанная строка

    @JvmOverloads
    constructor(typeError: Int = -1) {
        this.typeError = typeError
        this.objToString = ""
    }

    constructor(typeError: Int, obj: Any?) {
        this.typeError = typeError
        this.objToString = if (obj == null) "" else obj.toString().take( 101)
    }

    override fun toString(): String {
        return "CellError{ $id  $typeError :$objToString}"
    }

    fun type(): String {
        when (typeError) {
            0 -> return ""
            1 -> return ""
            else -> return ""
        }
    } //type

//    override fun getParamTable(): String{
//        return paramTable
//    }

    override fun paramDAO(): ParametrTable {
        return parametrDAO
    }

    override fun get(i: Int): Any {
       return when(i){
           1->objToString
           2->typeError
           else -> typeError
       }!!
    }

    override fun set(i: Int, itm: Any) {
        when(i){
            0->id = itm as Int
            1->objToString = itm as String
            2->typeError = itm as Int
            else -> {}
        }
    }

//    override fun idName(): String { return "id" }
//
//    override fun filterName(): String { return "typeError" }
    override fun id(): Long { return (id?:-1) as Long }

//    override fun filter(): Int { return typeError }
    override fun orderSql(): String { return " ORDER BY id " }
    override fun whereSql(one: Boolean): String {
        if (typeError <0 ) return ""
        val rez = kotlin.text.StringBuilder("WHERE typeError = $typeError")
        id?.let { if (it > -1) rez.append(" AND id = $id") }
        return rez.toString()
    }

    override fun newItm(): LinkDBase { return CellErrorQ() }

    companion object{
        private val paramTable="CellError,id:int*ip,objToString:varchar0101,typeError:int";
        var parametrDAO = ParametrTable(paramTable)
    }
}

