package ms67i.dao_entity

/**
 * Создан 161026 модифицирован 081226
 * Описание параметров дуги для взаимодействия с базой данных
 */
import ms67i.dao.ParametrTable
import ms67i.utilits.RootData
/*
    var id:     Long    //0 уникальный идентификатор дуги (первичный ключ),
    var idPrj:  Int     //1 идентификатор проекта
    var idInPr: Int     //2 Идентификатор базовой работы - описания (idDescr: Int - только для ВЕХ)
    var status: Int     //3 статус (StatusKnot.Active)
    var create: Int     //4 дату создания
    var modifi: Int     //5 дату ключевых изменений (включая статус)
    var author: Int     //6 крайнего автора
    var order:  Int     //7 принудительная сортировка (порядковый номер узла в списке))
    параметры: 1) idPrimTaskGr-повторно расчитываю при восстановлении (параметр соблюдения условия (0, -1, 1))
    2) constDataPrm и constDataSec нахожу из базовой работы-описания по идентификатору idInPr
 */
class KnotDb :BaseItem(){

    var earlyTask:  Int=RootData    //8 временная ссылка, раннею временную метку (для расчета вперед)
    var lateTask:   Int=RootData    //9 позднею временную метку (для расчета назад)
    companion object : CompanionObjects{
        override val parametrDAO =
            ParametrTable("KnotDbSim${PARAM_BASE}earlyTask:int*n,lateTask:int*n")
        override var isReadLst: Boolean = false
        override val newLinkBase: LinkDBase get() = KnotDb()
        override var lastIndexGlobal: Int = 0
        override var lastIndexProject: Int = 0
        override var lst: MutableList<LinkDBase> = mutableListOf()
    }
    override fun paramDAO(): ParametrTable { return parametrDAO }

    override fun get(i: Int): Any {
        return if (i<BEG) super.get(i) else when (i) {
            BEG   -> earlyTask
            BEG+1 -> lateTask
//            beg+2 -> dataDat
            else  -> -3
        }
    }
    override fun set(i: Int, itm: Any) {
        if (i<BEG) super.set(i, itm) else when (i) {
            BEG   -> earlyTask = itm as Int
            BEG+1 -> lateTask = itm as Int
//            beg+2 -> dataDat = itm as Int
            else  -> return
        }
    }
    override fun toString(): String {
        return super.toString()+"" +
                "\nKnotDb(earlyTask=$earlyTask, lateTask=$lateTask )"
    }
    override val begTime=8 //порядковый номер первого динамического параметра
}//class KnotDb
