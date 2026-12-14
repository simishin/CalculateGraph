package ms67i.DAOentity
/**
 *  Создан 021226 как сущностей Авторов записей, сохраняемых в базе данных
 */
import ms67i.DAO.MAXidLength
import ms67i.DAO.ParametrTable
/*
    var id:     Long    //0 уникальный идентификатор
    var idPrj:  Int     //1 идентификатор проекта
    var idInPr: Int     //2 идентификатор внутри проекта, основной для сортировки
    var status: Int     //3 статус
    var create: Int     //4 дату создания
    var modifi: Int     //5 дату ключевых изменений (включая статус)
    var author: Int     //6 крайнего автора
    var order:  Int     //7 принудительная сортировка
 */
class AuthorDb() : BaseItem() {//AuthorDb
    var name: String = ""       //7 псевдоним
    var descript: String = ""   //8 описание
    companion object val parametrDAO =
        ParametrTable("AuthorDbSim${paramBase}name:varchar0${MAXidLength}*n,descript:varchar0101*n")

    override fun paramDAO(): ParametrTable { return parametrDAO }
    override fun newItm(): LinkDBase { return AuthorDb() }

    override fun get(i: Int): Any {
        return if (i<beg) super.get(i) else when (i) {
            beg   -> name
            beg+1 -> descript
            else  -> -3
        }
    }

    override fun set(i: Int, itm: Any) {
        if (i<beg) super.set(i, itm) else when (i) {
            beg   -> name = itm as String
            beg+1 -> descript = itm as String
            else  -> return
        }
    }

    override fun toString(): String {
        return super.toString()+ "\nAuthorDb(name='$name', descript='$descript')"
    }

}