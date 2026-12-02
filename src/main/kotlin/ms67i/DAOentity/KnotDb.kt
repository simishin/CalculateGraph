package ms67i.DAOentity

/**
 * Создан 161026
 */
open class KnotDb(
//    var idPrimTaskGr: Int,//PrimTaskGr-ссылка на базовую работу при преобразовании,
    //в дальнейшем как логический параметр соблюдения условия (0, -1, 1)
):IntCommunication<KnotDb>{
    var id:         Long=0   //идентификатор дуги (первичный ключ),
    var idProdj:    Int=-1    //идентификатор проекта для фильтрации
    var dataCreat:  Long=-1L    //унификация записи через время создания (контроль)
    var dataChange: Long=-1L   //ссылка на предыдушую запись данной работы
    var newId:      Long=-1   //ссылка на новую запись для данной работы
    var idDescr:    Int=-1    //идентификатор работы внутри проекта
    var parametr:   Int=-1    //свернутые значения status, idPrimTaskGr
    var idKnot:     Int=-1    //Идентификатор узла, тип узла и ограничения [-/+xxxbb]
    var earlyTask: Int=-1  //временная ссылка, раннею временную метку (для расчета вперед)
    var lateTask: Int=-1   //позднею временную метку (для расчета назад)
    override fun localId(): Int{return idKnot}
}
