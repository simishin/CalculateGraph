package ms67i.dao_entity
/**
 * Создан 281226 как общность стан=тических объектов
 * классов для работы с базой данных.
 * Используется в:
 * class AuthorDb()
 */
import ms67i.dao.ParametrTable

interface CompanionObjects {
    val parametrDAO: ParametrTable
    val newItm: LinkDBase
    var isReadLst: Boolean
    var lastIndexGlobal: Int
    var lastIndexProject: Int
    val lst: MutableList<LinkDBase>
    val orderSql: String get() = " ORDER BY orderItm, idInPr "
    fun whereSql(idPrj: Int=0): String { return " WHERE  idPrj = $idPrj" }
}//CompanionObjects