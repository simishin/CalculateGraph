package ms67i.DAOentity

import ms67i.DAO.LocalDateBases
import ms67i.DAO.LocalDateBases.dataBaseTableProdject
import ms67i.Primavera.PrimStringToInt.lstTaskDscr

/**
 * описание структуры проектов и текущего их состояния
 * Создан 161026
 */
data class ProdjectDb(
    val id:         Long,   //идентификатор дуги (первичный ключ)
    val dataCreat:  Long,   //унификация записи через время создания (контроль)
    val idProdj:    Int,    //идентификатор проекта для фильтрации
    val idRootProdj:Int,    //идентификатор головного проекта (верхний уровень в дереве)
    val idDescr:    Long,   //идентификатор дуги описания проекта (глобальный)
    var dataChange: Long,   //Временная точка пересчета проекта
    var dataDat:    Int,    //Дата дат проекта
    var status:     Int     //Статус проекта, с указанием наличия условных цепочек
 ):IntCommunication<ProdjectDb>{
    override fun localId(): Int{return idProdj}

    companion object
    fun listDb(): List<IntCommunication<ProdjectDb>> {return LocalDateBases.dataBaseTableProdject}
 }//ProdjectDb
