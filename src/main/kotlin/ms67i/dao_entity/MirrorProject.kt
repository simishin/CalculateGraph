package ms67i.dao_entity

import ms67i.dao.ParametrTable

/**
 *  Создан 111226 как сущностей зеркал проектов, сохраняемых в базе данных
 */
/*
    var id:     Long    //0 уникальный идентификатор
    var idPrj:  Int     //1 внешний согласованный идентификатор
    var idInPr: Int     //2 смещение идентификаторов работ
    var status: Int     //3 статус - показывает актовно ли данное зеркало
    var create: Int     //4 дату создания
    var modifi: Int     //5 дату ключевых изменений (включая статус)
    var author: Int     //6 крайнего автора
    var order:  Int     //7 принудительная сортировка
 */
class MirrorProject : BaseItem() {
    var urlMirror: String = ""       //7 псевдоним
    var descript: String = ""   //8 описание
    companion object val parametrDAO =
        ParametrTable("MirrorProjectSim${PARAM_BASE}urlMirror:varchar0251*n,descript:varchar0101*n")

    override fun paramDAO(): ParametrTable { return parametrDAO }
    override fun newItm(): LinkDBase { return AuthorDb() }

    override fun get(i: Int): Any {
        return if (i<BEG) super.get(i) else when (i) {
            BEG   -> urlMirror
            BEG+1 -> descript
            else  -> -3
        }
    }

    override fun set(i: Int, itm: Any) {
        if (i<BEG) super.set(i, itm) else when (i) {
            BEG   -> urlMirror = itm as String
            BEG+1 -> descript = itm as String
            else  -> return
        }
    }

    override fun toString(): String {
        return super.toString()+ "\nMirrorProject('$urlMirror' :$descript)"
    }

}//class MirrorProject