package ms67i.dao_entity

/**
 * Описание параметров дуги для взаимодействия с базой данных
 * Создан xx1026 модифицирован 081226
 */
import ms67i.graph.entityPubl.TaskDescript
import ms67i.primavera.ConstraintTypEnm
import ms67i.primavera.StatusEnm
import ms67i.primavera.TskTypEnm
import ms67i.dao.ParametrTable
import ms67i.utilits.RootData
import kotlin.Int
/*
    var id:     Long    //0 уникальный идентификатор
    var idPrj:  Int     //1 идентификатор проекта (idProdj)
    var idInPr: Int     //2 идентификатор внутри проекта (id class EdgeTask идентификатор работы внутри проекта)
    var status: Int     //3 статус (Статус проекта, с указанием наличия условных цепочек)
    var create: Int     //4 дату создания
    var modifi: Int     //5 дату ключевых изменений (включая статус) (Временная точка пересчета проекта)
    var author: Int     //6 крайнего автора
    var order:  Int     //7 принудительная сортировка (idDescr ссылка на базовый Task r=порядковый номер в списке)
 */
class EdgeDb: BaseItem(){
    var name:       String = ""   //8 псевдоним (идентификатор дуги описания проекта (глобальный))
    var descript:   String = ""   //9 описание
    var idWB:       Int=-1  //10 3 WBS Code работы внутри проекта
    var idSubPrj:   Int=-1  //11 ссылка на суб проект декомпозиции данной работы
    var idSubWBS:   Int=-1  //12 ссылка на суб WBS декомпозиции данной работы
    var parametr:   Int=0   //13 свернутые значения status, type, constType, duratiType
    var predId:     Int=-1  //14 идентификатор узла начала внутри проекта (для восстановления связей)
    var succId:     Int=-1  //15 идентификатор узла окончания внутри проекта (для восстановления связей)
    var idEdgeRoot: Int=-1  //16 ссылка логическую - дугу, которая декомпозирована
    //16 НЕ УДАЛЯТЬ ссылка для преобразования PrimConvert.initListRelationGrN() 187,188,405,***
    var resourceId: Int=-1  //17 30 (*)Resource ID
    var durationAct:Int=0   //18 25 (*)Actual Duration(h)
    var durationOrg:Int=0   //19 8 Original Duration(h)
    var durationRem:Int=0   //20 9 Remaining Duration(h)
    var calendar:   Int=0   //21 7 Calendar *****
    var dataConsPrm:Int=RootData  //22 10 Primary Constraint Date
    var dataConsSec:Int=RootData  //23 11 Secondary Constraint Date
    var dataActStr: Int=RootData  //24 13  Actual Start
    var dataActFin: Int=RootData  //25 14 Actual Finish
    var dataEarlSt: Int=RootData  //26 17 (*)Early Finish
    var dataEarlFn: Int=RootData  //27 18 (*)Early Start
    var dataLateSt: Int=RootData  //28 19 (*)Late Finish
    var dataLateFn: Int=RootData  //29 20 (*)Late Start
    var dataPlanFn: Int=RootData  //30 41 (*)Planned Finish
    var dataPlanSt: Int=RootData  //31 42 (*)Planned Start
    var freeFloat:  Int=-1  //32 для тестирования


    companion object {
//        fun find(idProdj: Int, idDescr: Int): Long {
//            for (x in dataBaseTableEdge)
//                if (x.idProdj == idProdj && x.idDescr == idDescr) return x.id
//            return -1
//        }//find
        fun parametrFrom(status:StatusEnm, type:TskTypEnm, constType:ConstraintTypEnm, duratiType: Int): Int{
            return (status.ordinal shl 24)+(type.ordinal shl 16)+(constType.ordinal shl 8)+duratiType
        }//parametrFrom

        fun parametrToStatus(parametr: Int): Triple<StatusEnm, TskTypEnm, ConstraintTypEnm> {
            val x= StatusEnm.entries[((parametr ushr 24) and 7)]
            val y= TskTypEnm.entries[((parametr ushr 16) and 7)]
            val constType= ((parametr ushr 8) and 32)
            val z= ConstraintTypEnm.entries[if (constType >  19) 0 else constType]
            return Triple(x,y,z)
        }

        fun parametrToDuratiType(parametr: Int): Int{
            return parametr and 3
        }

        fun create(idNewProdject: Int, edgeTaskId: Int, descr: TaskDescript):EdgeDb{
            val rez = EdgeDb()
            rez.id=-1
            rez.idPrj=idNewProdject
            rez.idInPr=edgeTaskId
            rez.status=descr.status.ordinal
            rez.orderI=descr.idDescr // ---------------
            rez.name=descr.actId
            rez.descript=descr.taskName
            rez.idWB=descr.wbsId
            rez.idSubPrj = -1
            rez.idSubWBS = -1
            rez.parametr= parametrFrom(descr.status, descr.type, descr.constType, descr.duratiType)
            rez.predId = descr.predId
            rez.succId = descr.succId
            rez.idEdgeRoot = descr.idEdgeRoot
            rez.resourceId = descr.resourceId
            rez.durationAct = descr.durationAct
            rez.durationOrg = descr.durationOrg
            rez.calendar = descr.calendar
            rez.dataConsPrm = descr.dataConsPrm
            rez.dataConsSec = descr.dataConsSec
            rez.dataActStr = descr.dataActStr
            rez.dataActFin = descr.dataActFin
            rez.dataEarlSt = descr.dataEarlSt
            rez.dataEarlFn = descr.dataEarlFn
            rez.dataLateSt = descr.dataLateSt
            rez.dataLateFn = descr.dataLateFn
            rez.dataPlanFn = descr.dataPlanFn
            rez.dataPlanSt = descr.dataPlanSt
            rez.freeFloat = descr.freeFloat
            return rez
        }//creat

     val parametrDAO =
        ParametrTable("EdgeDbSim${PARAM_BASE}name:varchar032*n,descript:varchar0253*n," +
                "idWB:int*n,idSubPrj:int*n,idSubWBS:int*n,parametr:int*n,predId:int*n,succId:int*n," +
                "idEdgeRoot:int*n,resourceId:int*n,durationAct:int*n,durationOrg:int*n,durationRem:int*n," +
                "calendar:int*n,dataConsPrm:int*n,dataConsSec:int*n,dataActStr:int*n,dataActFin:int*n," +
                "dataEarlSt:int*n,dataEarlFn:int*n,dataLateSt:int*n,dataLateFn:int*n," +
                "dataPlanFn:int*n,dataPlanSt:int*n,freeFloat:int*n")
}//companion object
    override fun paramDAO(): ParametrTable { return parametrDAO }
    override fun newItm(): LinkDBase { return EdgeDb() }

    override fun get(i: Int): Any {
        return if (i<BEG) super.get(i) else when (i) {
            BEG   -> name        //8
            BEG+1 -> descript    //9
            BEG+2 -> idWB        //10 3 WBS Code работы внутри проекта
            BEG+3 -> idSubPrj    //11 ссылка на суб проект декомпозиции данной работы
            BEG+4 -> idSubWBS    //12 ссылка на суб WBS декомпозиции данной работы
            BEG+5 -> parametr    //13 свернутые значения status, type, constType, duratiType
            BEG+6 -> predId      //14 идентификатор узла начала внутри проекта (для восстановления связей)
            BEG+7 -> succId      //15 идентификатор узла окончания внутри проекта (для восстановления связей)
            BEG+8 -> idEdgeRoot  //16 НЕ УДАЛЯТЬ ссылка для преобразования PrimConvert.initListRelationGrN() 187,188,405,*******************
            BEG+9 -> resourceId  //17 30 (*)Resource ID
            BEG+10-> durationAct //18 25 (*)Actual Duration(h)
            BEG+11-> durationOrg //19 8 Original Duration(h)
            BEG+12-> durationRem //20 9 Remaining Duration(h)
            BEG+13-> calendar    //21 7 Calendar *****
            BEG+14-> dataConsPrm //22 10 Primary Constraint Date
            BEG+15-> dataConsSec //23 11 Secondary Constraint Date
            BEG+16-> dataActStr  //24 13  Actual Start
            BEG+17-> dataActFin  //25 14 Actual Finish
            BEG+18-> dataEarlSt  //26 17 (*)Early Finish
            BEG+19-> dataEarlFn  //27 18 (*)Early Start
            BEG+20-> dataLateSt  //28 19 (*)Late Finish
            BEG+21-> dataLateFn  //29 20 (*)Late Start
            BEG+22-> dataPlanFn  //30 41 (*)Planned Finish
            BEG+23-> dataPlanSt  //31 42 (*)Planned Start
            BEG+24-> freeFloat   //32 для тестирования
            else  -> -3
        }
    }
    override fun set(i: Int, itm: Any) {
        if (i<BEG) super.set(i, itm) else when (i) {
            BEG   -> name       = itm as String//8
            BEG+1 -> descript   = itm as String//9
            BEG+2 -> idWB       = itm as Int   //10 3 WBS Code работы внутри проекта
            BEG+3 -> idSubPrj   = itm as Int   //11  ссылка на суб проект декомпозиции данной работы
            BEG+4 -> idSubWBS   = itm as Int   //12  ссылка на суб WBS декомпозиции данной работы
            BEG+5 -> parametr   = itm as Int   //13  свернутые значения status, type, constType, duratiType
            BEG+6 -> predId     = itm as Int   //14  дентификатор узла начала внутри проекта (для восстановления связей)
            BEG+7 -> succId     = itm as Int   //15  идентификатор узла окончания внутри проекта (для восстановления связей)
            BEG+8 -> idEdgeRoot = itm as Int   //16 НЕ УДАЛЯТЬ ссылка для преобразования PrimConvert.initListRelationGrN() 187,188,405,*******************
            BEG+9 -> resourceId = itm as Int   //17 30 (*)Resource ID
            BEG+10-> durationAct= itm as Int   //18 25 (*)Actual Duration(h)
            BEG+11-> durationOrg= itm as Int   //19 8 Original Duration(h)
            BEG+12-> durationRem= itm as Int   //20 9 Remaining Duration(h)
            BEG+13-> calendar   = itm as Int   //21 7 Calendar *****
            BEG+14-> dataConsPrm= itm as Int   //22 10 Primary Constraint Date
            BEG+15-> dataConsSec= itm as Int   //23 11 Secondary Constraint Date
            BEG+16-> dataActStr = itm as Int   //24 13  Actual Start
            BEG+17-> dataActFin = itm as Int   //25 14 Actual Finish
            BEG+18-> dataEarlSt = itm as Int   //26 17 (*)Early Finish
            BEG+19-> dataEarlFn = itm as Int   //27 18 (*)Early Start
            BEG+20-> dataLateSt = itm as Int   //28 19 (*)Late Finish
            BEG+21-> dataLateFn = itm as Int   //29 20 (*)Late Start
            BEG+22-> dataPlanFn = itm as Int   //30 41 (*)Planned Finish
            BEG+23-> dataPlanSt = itm as Int   //31 42 (*)Planned Start
            BEG+24-> freeFloat  = itm as Int   //32 для тестирования
            else  -> return
        }
    }
    override fun toString(): String {
        return super.toString()+ "\n" +
//                "EdgeDb(name='$name', descript='$descript' DD=$dataDat)" +
                ""
    }
    override val begTime=18 //порядковый номер первого динамического параметра
}//class EdgeDb
