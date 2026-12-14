package ms67i.Graph.entityGr

import ms67i.Graph.entityPubl.IdTree
import ms67i.Primavera.StatusKnot
import ms67i.utilits.IdFieldObj

/**
 * Описание узла
 * id используется для совместимости с базой данных.
 * Во время генерации связей earlyTask временно используется для
 * связи с объектами PrimTaskGr из списков lstTaskGr и lstReltGr.
 * !!! В earlyTask временно записывается идентификатор PrimTaskGr
 * для проведения преобразований в fun convertPrimaveraFormatToGraph.
 * 140926: вместо earlyTask применяю idEdgeRoot с дальнейшим его приведением
 * к данным из параметра запуска функции
 *
 * При сохранении в базе первичный ключ собирается из id, idEdgeRoot, status
 * Варианты состояния узла с учетом действия ограничения:
 * Mandatory Обязательный, на дату= constDataPrm=constDataSec;
 * On or Before в или ранее= constDataPrm= x constDataSec= -1;
 * On or After	в или после= constDataPrm=-1 constDataSec= x;
 * в диапазоне=	constDataPrm > constDataSec;
 * вне диапазона= constDataPrm < constDataSec.
 * idPrimTaskGr после создания графа имеет следующие значения:
 * -1 для не имеющих ограничения, 0 ограничение нарушено, 1 ограничение соблюдено
 */
open class Knot(
    var id: Int, //дублирует порядковый номер в списке
    val idDescr: Int,//Идентификатор базовой работы (только для ВЕХ)
    var idPrimTaskGr: Int,//PrimTaskGr-ссылка на базовую работу при преобразовании,
    //в дальнейшем как логический параметр соблюдения условия (0, -1, 1)
    var constDataPrm:Int,//абсолютная дата ограничения (ранняя)
    var constDataSec:Int,//абсолютная дата ограничения (поздняя)
    var status: StatusKnot = StatusKnot.Active,// тип узла и ограничения
    var earlyTask: Int=-1,//временная ссылка, раннею временную метку (для расчета вперед)
    var lateTask: Int=-1,//позднею временную метку (для расчета назад)
): IdFieldObj {
    fun clone(idn: Int): Knot {
        return Knot(
            idn,
            idDescr,
            idPrimTaskGr,
            constDataPrm,
            constDataSec,
            status,
            earlyTask,
            lateTask
        )
    }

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

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Knot

        if (idDescr != other.idDescr) return false
        if (status != other.status) return false

        return true
    }

    override fun hashCode(): Int {
        var result = idDescr
        result = 31 * result + status.hashCode()
        return result
    }
}
