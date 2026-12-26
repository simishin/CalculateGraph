package ms67i.graph.entityGr

import ms67i.graph.entityPubl.IdTree
import ms67i.primavera.StatusEnm
import ms67i.primavera.TskTypEnm
import ms67i.utilits.IdFieldObj

/**
 * Описание работы в виде дуги.
 * rsrvTk временно используется для хранения идентификатора
 *  PrimTaskGr при преобразовании
 *  При сохранении в базе первичный ключ собирается из id, idEdgeRoot, status
 *  dataStr, dataFin абсолютные даты раннего или фактического
 *  начала и позднего или фактического окончания в зависимости от
 *  статуса. Применяются для декомпозиции проекта как даты старта и окончания.
 */
data class EdgeTask(
    val id: Int,//идентификатор дуги,
    val idDescr: Int,//ссылка на базовый Task
    var idEdgeRoot: Int,//ссылка логическую - дугу, которая декомпозирована
    var type: TskTypEnm, // тип дуги (меняется при декомпозиции)
    var status: StatusEnm= StatusEnm.PLAN,//статус
    var predId: Int=-1,//идентификатор узла начала (idKt)
    var succId: Int=-1,//идентификатор узла окончания (idKt)
    var restDur:Int= 0,//оставшаяся длительность
    var actDur: Int= 0,//Фактическая длительность. Отрицательное значение означает аннулированную работу.
    var rsrvTk: Int= -1,//свободный резерв, временная ссылка
    var dataStr:Int= 0,//ранняя или фактическая дата начала
    var dataFin:Int=-1,//Поздняя или фактическая дата окончания. Временная ссылка
): IdFieldObj {
    override fun id(): Int { return id }

    override fun isEQ(e: IdTree): Boolean {
        TODO("Not yet implemented")
    }

    override fun new(eId: IdTree): IdFieldObj {
        TODO("Not yet implemented")
    }

    override fun isEQandSET(other: IdTree): Boolean {
        return super.isEQandSET(other)
    }

    fun prn(){println(": %2d (%2d) %2d=%2d %4s %2d %5s [%3d] %s %s #%3d".format(
        id,idDescr, predId,
        succId,type.name, restDur,status.name,rsrvTk,
        dataStr,dataFin,idEdgeRoot
    ))}

    fun clone(idEdgeNew: Int, predIdNw: Int, succIdNw: Int): EdgeTask {
        return EdgeTask(
            idEdgeNew,
            idDescr,
            idEdgeRoot,
            type,
            status,
            predIdNw,
            succIdNw,
            dataStr,
            dataFin,
        )
    }//fun clone
}//class EdgeTask
