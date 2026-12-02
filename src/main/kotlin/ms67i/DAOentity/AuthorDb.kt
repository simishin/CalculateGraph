package ms67i.DAOentity
/**
 *  Создан 021226 как сущностей Авторов записей, сохраняемых в базе данных
 */
import ms67i.DAO.ParametrTable

class AuthorDb() : BaseItem() {//AuthorDb
    var name: String = ""       //7 псевдоним
    var descript: String = ""   //8 описание
    companion object val parametrDAO = ParametrTable("AuthorDbSim${paramBase}name:varchar032*n,descript:varchar0101*n")

    override fun paramDAO(): ParametrTable { return parametrDAO }
    override fun newItm(): LinkDBase { return AuthorDb() }

    override fun get(i: Int): Any {
        return if (i<7) super.get(i) else when (i) {
            7 -> name
            8 -> descript
            else -> -3
        }
    }

    override fun set(i: Int, itm: Any) {
        if (i<7) super.set(i, itm) else when (i) {
            7 -> name = itm as String
            8 -> descript = itm as String
            else -> return
        }
    }

    override fun toString(): String {
//        parametrDAO.print()
        return super.toString()+ "\nAuthorDb(name='$name', descript='$descript')"
    }

}