package ms67i.DAO

import ms67i.DAOentity.EdgeDb
import ms67i.DAOentity.KnotDb
import ms67i.DAOentity.ProdjectDb
import ms67i.DAOentity.TitleDb

/**
 * эммитация структуры базы данных для отладки
 * Создан 161026
 */
object LocalDateBases {
    /**
     * Списки как иммитатор базы данных
     */
    val dataBaseTableEdge = ArrayList<EdgeDb>(59)
    val dataBaseTableKnot = ArrayList<KnotDb>(59)
    val dataBaseTableTitle = ArrayList<TitleDb>(59)
    val dataBaseTableProdject = ArrayList<ms67i.DAOentity.IntCommunication<ProdjectDb>>()

    /**
     * Имиитатор генерации идентификатора базы данных
     */
    fun newIdDataBaseTableProdject(): Long{ return dataBaseTableProdject.size.toLong()}
    fun newIdDataBaseTableEdge(): Long{ return dataBaseTableEdge.size.toLong()}
    fun newIdDataBaseTableKnot(): Long{ return dataBaseTableKnot.size.toLong()}
    fun newIdDataBaseTableTitle(): Long{ return dataBaseTableTitle.size.toLong()}


}//LocalDateBases