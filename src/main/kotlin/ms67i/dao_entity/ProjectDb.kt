package ms67i.dao_entity

/**
 * Описание структуры проектов и текущего их состояния
 * Создан 161026 модифицирован 081226
 * 111226 добавлено: Для зеркал данный объект хранит информацию о синхронизации в виде строки,
 * где символ соответствует статусу, а его положение (индекс) идентификатору ссылки (адресу) зеркала.
 * В отдельном пареметре хранится идентификатор заркала - создателя данного проекта.
 */
import ms67i.dao.ParametrTable
import ms67i.dao.lstProject
import ms67i.dao.mirrorCountMAX
import ms67i.utilits.RootData
/*
    var id:     Long    //0 уникальный идентификатор
    var idPrj:  Int     //1 идентификатор проекта (идентификатор головного проекта (верхний уровень в дереве))
    var idInPr: Int     //2 идентификатор внутри проекта, основной для сортировки (идентификатор проекта для фильтрации)
    var status: Int     //3 статус (Статус проекта, с указанием наличия условных цепочек)
    var create: Int     //4 дату создания
    var modifi: Int     //5 дату ключевых изменений (включая статус) (Временная точка пересчета проекта)
    var author: Int     //6 крайнего автора
    var order:  Int     //7 принудительная сортировка
 */
class ProjectDb: BaseItem(){
    var name:       String = ""   //8 псевдоним (идентификатор дуги описания проекта (глобальный))
    var descript:   String = ""   //9 описание
    var calendarPr: Int =   0       //10 глобальный календарь проекта
    var mirrorAuthor: Int   = -1    //11 зеркало заявившее проект
    var dataDat:    Int = RootData  //12 Дата дат проекта
    var mirrorStatus: String= "0".repeat(mirrorCountMAX)     //13 список статусов зеркал

    companion object: CompanionObjects  {
        override val parametrDAO =
            ParametrTable(
                "ProjectDbSim${PARAM_BASE}name:varchar032*n,descript:varchar0253*n,calendarPr:int*n," +
                        "mirrorAuthor:int*n,dataDat:int*n,mirrorStatus:char0${mirrorCountMAX + 1}*n")
        override val newLinkBase: LinkDBase get() = ProjectDb()
        override var isReadLst: Boolean = false
        override var lastIndexGlobal:Int = 0
        override var lastIndexProject: Int = 0
        override val lst: MutableList<LinkDBase> get() = lstProject
    }
    override fun paramDAO(): ParametrTable { return parametrDAO }
//    override fun newItm(): LinkDBase { return ProjectDb() }

    override fun get(i: Int): Any {
        return if (i<BEG) super.get(i) else when (i) {
            BEG   -> name
            BEG+1 -> descript
            BEG+2 -> calendarPr
            BEG+3 -> mirrorAuthor
            BEG+4 -> dataDat
            BEG+5 -> mirrorStatus
            else  -> -3
        }
    }
    override fun set(i: Int, itm: Any) {
        if (i<BEG) super.set(i, itm) else when (i) {
            BEG   -> name = itm as String
            BEG+1 -> descript = itm as String
            BEG+2 -> calendarPr = itm as Int
            BEG+3 -> mirrorAuthor = itm as Int
            BEG+4 -> dataDat = itm as Int
            BEG+5 -> mirrorStatus = itm as String
            else  -> return
        }
    }
    override fun toString(): String {
        return super.toString()+ "\nProdjectDb(name='$name', descript='$descript' DD=$dataDat)"
    }
 }//ProdjectDb
