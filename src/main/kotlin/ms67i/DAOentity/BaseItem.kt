package ms67i.DAOentity
/**
 *  Создан 011226 как базовый класс для всех сущностей, сохраняемых в базе данных
 *  модифицирован 021226
 *  Статус: фильтр отключен =-1, под удаление = 00ххх (0-7), создана локально = 01ххх (8-15),
 *  создана внешней 10ххх (16-23), синхронизована 11ххх (24-31)
 *  При хранении в базе используются биты статуса   : ---х хххх (31)
 *  При хранении в памяти испотльзубтся биты статуса: АВСх хххх,
 *  где А=1 если элемент создан вновь, В=1 если элемент модифицирован с изменением дата и автора
 *  и С=1 если если изменены оперативные параметры без изменения даты и автора (параметр interface LinkDBase.begTime)
 */
import ms67i.DAO.ParametrTable

abstract class BaseItem: LinkDBase {//baseItem
    var id:     Long    //0 уникальный идентификатор
    var idPrj:  Int     //1 идентификатор проекта
    var idInPr: Int     //2 идентификатор внутри проекта, основной для сортировки
    var status: Int     //3 статус
    var create: Int     //4 дату создания
    var modifi: Int     //5 дату ключевых изменений (включая статус)
    var author: Int     //6 крайнего автора
    var orderI: Int     //7 принудительная сортировка

    init {
        id      =-1L
        idPrj   =-1     //фильтр отключен
        idInPr  =-1     //фильтр отключен
        status  =-1     //фильтр отключен
        create  =0      //в базе это ключевое слово, заменено на createData
        modifi  =0      //в базе это ключевое слово, заменено на modifiData
        author  =0
        orderI  =-1     //в базе это ключевое слово, заменено на orderItm
    }//init
    abstract override fun newItm(): LinkDBase    //Создание нового элемента с нулевым конструктором на базе имеющегося
//    override fun filterName(): String { return "idPrj" }
//    override fun idName(): String {return "id"}
    override fun id(): Long { return id }
//    override fun filter(): Int {return idPrj }
    abstract override fun paramDAO(): ParametrTable
    override fun get(i: Int): Any { //Извлечение параметров из элемента
        return when(i){
            0->id
            1->idPrj
            2->idInPr
            3->status
            4->create
            5->modifi
            6->author
            7->orderI
            else -> idInPr
        }!!
    }
    override fun set(i: Int, itm: Any) {    //Складывание параметров в элемент
        when(i){
            0->id = itm as Long
            1->idPrj = itm as Int
            2->idInPr = itm as Int
            3->status = itm as Int
            4->create = itm as Int
            5->modifi = itm as Int
            6->author = itm as Int
            7->orderI = itm as Int
            else -> {}
        }
    }

    override fun toString(): String {
        return "BaseItem(id=$id, idPrj=$idPrj, idInPr=$idInPr, status=$status, create=$create, modifi=$modifi, author=$author, order=$orderI)"
    }
    override fun orderSql(): String{return " ORDER BY orderItm, idInPr "}
    override fun whereSql(): String {
        if (id > -1) return kotlin.text.StringBuilder("WHERE id = $id").toString()
        if (idPrj <0 ) return ""
        val rez = kotlin.text.StringBuilder("WHERE idPrj = $idPrj")
        if (idInPr > -1) rez.append(" AND idInPr = $idInPr")
//        if (status > -1) rez.append(" AND status = $status")
        if (status > -1) rez.append(" AND status BETWEEN ${status and 0b11000} AND ${(status and 0b11000)+7}")
//        if (id > -1) rez.append(" AND id = $id")
        return rez.toString()
    }//sqlSelect
    companion object {
        const val paramBase = ",id:bigint*ip,idPrj:int*n,idInPr:int*n,status:int*n,createData:int*n,modifiData:int*n,author:int*n,orderItm:int*n,"
        const val beg=8   //количество занятых позиций для get и set полей объектов
        //параметры для модификации в базовом элементе
        val paramModifi = listOf("status","modifiData","author","orderItm")
    }//companion object
}//class BaseItem