package ms67i.dao_entity
/**
 *  Создан 011226 как базовый класс для всех сущностей, сохраняемых в базе данных
 *  модифицирован 021226
 *  Статус: фильтр отключен =-1, под удаление = 00ххх (0-7), создана локально = 01ххх (8-15),
 *  создана внешней 10ххх (16-23), синхронизована 11ххх (24-31)
 *  При хранении в базе используются биты статуса: ---х хххх (31)
 *  При хранении в памяти используются биты статуса: АВСх хххх,
 *  где А=1 если элемент создан вновь (128), В=1 если элемент модифицирован с изменением дата и автора (64)
 *  и С=1 если изменены оперативные параметры без изменения даты и автора (параметр interface LinkDBase.begTime) (32)
 *  Младшие биты статуса определяются по enum StatusEnm из файла Serves.kt
 */
import ms67i.dao.ParametrTable

abstract class  BaseItem: LinkDBase {//baseItem
    override var id:    Long= -1L//0 уникальный идентификатор
    override var idPrj: Int =-1  //1 идентификатор проекта
    override var idInPr:Int =-1  //2 идентификатор внутри проекта, основной для сортировки
    override var status:Int =-1  //3 статус
    var create:         Int =0   //4 дату создания
    var modifi:         Int =0   //5 дату ключевых изменений (включая статус)
    var author:         Int =0   //6 крайнего автора
    override var orderI:Int =-1  //7 принудительная сортировка

//    init {
//        id      =-1L
//        idPrj   =-1     //фильтр отключен
//        idInPr  =-1     //фильтр отключен
//        status  =-1     //фильтр отключен
//        create  =0      //в базе это ключевое слово, заменено на createData
//        modifi  =0      //в базе это ключевое слово, заменено на modifiData
//        author  =0
//        orderI  =-1     //в базе это ключевое слово, заменено на orderItm
//    }//init
    abstract override fun newItm(): LinkDBase    //Создание нового элемента с нулевым конструктором на базе имеющегося
    override fun id(): Long { return id }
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
        }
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
        return "BaseItem( $id: $idPrj`$idInPr =${status.and(SYNCHRON-1)} " +
                (if(status.and(DELETE)==0) "_" else "D") +
                (if(status.and(UPDATE)==0) "_" else "U") +
                (if(status.and(MODIFIED)==0) "_" else "M") +
                (if(status.and(FREEOBJ)==0) "-" else "F") +
                (if(status.and(LOCALCREATE)==0) "-" else "L") +
                (if(status.and(REZERV)==0) "-" else "R") +
                (if(status.and(SYNCHRON)==0) "-" else "S") +
                " ($create / $modifi) $author #$orderI )"
    }
    override fun orderSql(): String{return " ORDER BY orderItm, idInPr "}
    override fun whereSql(one: Boolean): String {
        if (id > -1) return kotlin.text.StringBuilder("WHERE id = $id").toString()
        if (idPrj <0 ) return ""
        val rez = kotlin.text.StringBuilder("WHERE idPrj = $idPrj")
        if (idInPr > -1 && one) rez.append(" AND idInPr = $idInPr")
//        if (status > -1) rez.append(" AND status = $status")
//        if (status > -1) rez.append(" AND status BETWEEN ${status and 0b11000} AND ${(status and 0b11000)+7}")
//        if (id > -1) rez.append(" AND id = $id")
        return rez.toString()
    }//sqlSelect
    companion object {
        const val PARAM_BASE = ",id:bigint*ip,idPrj:int*n,idInPr:int*n,status:int*n,createData:int*n,modifiData:int*n,author:int*n,orderItm:int*n,"
        const val BEG=8   //количество занятых позиций для get и set полей объектов
        //параметры для модификации в базовом элементе
        val paramModifi = listOf("status","modifiData","author","orderItm")
//        const val DELETE= 16384 //удалить из базы(1)
//        const val INSERT= 8192  //создать в базе(1)
        const val DELETE= 8192 //удалить из базы(1)
        const val UPDATE= 4096  //12 обновит в базе
        const val MODIFIED= 2048//11 обновит в базе ЧАСТИЧНО
        const val FREEOBJ=1024  //10 идентификатор свободен
        const val LOCALCREATE=512//9 создан локального
        const val REZERV=256    //08 зарерервирован
        const val SYNCHRON=128  //07 объект синхронизован
    }//companion object
}//class BaseItem
/*
1	0-статус объекта ( enum StatusEnm)
2	1-статус объекта ( enum StatusEnm)
4	2-статус объекта ( enum StatusEnm)
8	3-статус объекта ( enum StatusEnm)
16	- резерв
32	- резерв
64	- резерв
128	-объект не синхронизована/объект синхронизован (0/1)

256	- зарерервирован/используется (0/1)
512	-объект создан локального/внешнее создание объекта(0/1)
1024 	- идентификатор занять/свободен (0/1)

2048 	-модифицировать в базе (1)
4096	-обновит в базе вместе с полями модификации(1)
8192	-создать в базе(1)
16384	-удалить из базы(1)
32768
 */