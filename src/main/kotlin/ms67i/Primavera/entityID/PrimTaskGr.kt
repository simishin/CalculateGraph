package ms67i.Primavera.entityID

import ms67i.Graph.entityPubl.IdTree
import ms67i.Primavera.ConstraintTypEnm
import ms67i.Primavera.StatusEnm
import ms67i.Primavera.TskTypEnm
import ms67i.utilits.IdFieldObj

/**
 * Класс создан 310726 взамен class PrimTaskId
 * 110826 кардинально изменен. Стал вторичным по отношению к TaskDscript.
 * Класс инициализируется объектами TaskDscript.
 * Класс является временной сущностью в процессе создания графа, без сохранения в базе.
 * idPrdTask, idSusTask - работают при раскрытии ограничений и ссылаются
 * на фактический идентификатор созданной работы
 * idPrdRl, idSucRl - работают при создании зависимостей как ссылка
 * на первую из них созданную (порядковый номер) для исключения множественности.
 * В случае множественности в работу вступают idPrdTask, idSusTask
 * В дальнейшем при построении графа idPrdRl использую для ссылок на EdgeTask,
 * а idSucRl использую для ссылок на Knot
 * constType- используется при генерации работ для создания вех
 * status - не используется. Заложен для будущего с целью возможного
 * сокращения объема записей. Если работа завершена, то интересна
 * только дата окончания. У начатой работы можно аннулировать связи
 * на предшественников
 */
data class PrimTaskGr(
    val id:         Int,  //=PrimTask.id or NEW  (IdTree.id)
    val idDescr:    Int,  //=PrimTask.id         (IdTree.root)
    val type:       TskTypEnm,   //32 (*)Activity Type  (IdTree.level)
    var constType:  ConstraintTypEnm,//5 Primary Constraint-обобщенное ограничение
    val restDur:    Int,//оставшаяся длительность (удалять нельзя-используется при создании задержек)
    var idPrdTask:  Int=-1, //ссылка на предшественника
    var idSucTask:  Int=-1,  //ссылка на последователя
    var idPrdRl:    Int=-1, //ссылка на предшествующую зависимость
    var idSucRl:    Int=-1, //ссылка на последующую зависимость
): IdFieldObj {
    override fun id(): Int { return id }

    override fun isEQ(e: IdTree): Boolean { return this.id == e.id }

    override fun new(eId: IdTree): IdFieldObj {
        TODO("Not yet implemented")
    }
}//class PrimTaskGr
