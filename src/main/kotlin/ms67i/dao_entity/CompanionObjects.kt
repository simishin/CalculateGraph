package ms67i.dao_entity
/**
 * Создан 281226 как общность статических объектов
 * классов для работы с базой данных.
 * Используется в:
 * class AuthorDb()
 */
import ms67i.dao.ParametrTable

interface CompanionObjects {
    val parametrDAO: ParametrTable
    val newLinkBase: LinkDBase
    var isReadLst: Boolean
    var lastIndexGlobal: Int
    var lastIndexProject: Int
    val lst: MutableList<LinkDBase>
    val orderSql: String get() = " ORDER BY orderItm, idInPr "
    fun whereSqlPrj(idPrj: Int=0): String { return " WHERE  idPrj = $idPrj" }
    fun whereSqlId(id: Long =0): String { return " WHERE  id = $id" }
    fun whereSql(idPrj: Int, idInPr: Int=-1): String {
        return when{
            idPrj<0 -> " WHERE  idInPr = $idInPr"
            idPrj>=0 && idInPr<0 -> " WHERE  idPrj = $idPrj"
            else -> " WHERE  idInPr = $idInPr  AND idInPr = $idPrj"
        }
    }
}//CompanionObjects