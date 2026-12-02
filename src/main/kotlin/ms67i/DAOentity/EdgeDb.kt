package ms67i.DAOentity

import ms67i.DAO.LocalDateBases
import ms67i.DAO.LocalDateBases.dataBaseTableEdge
import ms67i.Graph.entityPubl.TaskDescript
import ms67i.Primavera.ConstraintTypEnm
import ms67i.Primavera.StatusEnm
import ms67i.Primavera.TskTypEnm
import ms67i.utilits.DateTim


open class EdgeDb():IntCommunication<EdgeDb>{
    var id:         Long=0  //идентификатор дуги (первичный ключ),
    var idProdj:    Int=-1  //идентификатор проекта для фильтрации
    var dataCreat:  Long=0  //унификация записи через время создания (контроль)
    var nameId:     Long=-1 //ссылка на строку текстового идентификатора работы
    var titulId:    Long=-1 //ссылка на строку наименования работы
    var oldId:      Long=-1 //ссылка на предыдушую запись данной работы
    var idWB:       Int=-1  //3 WBS Code работы внутри проекта
    var idDescr:    Int=-1  //идентификатор работы внутри проекта
    var dataChange: Long=0  //ссылка на новую запись для данной работы
    var idSubPrj:   Int=-1  //ссылка на суб проект декомпозиции данной работы
    var idSubWBS:   Int=-1  //ссылка на суб WBS декомпозиции данной работы
    var parametr:   Int=0   //свернутые значения status, type, constType, duratiType
    var predId:     Int=-1  //дентификатор узла начала внутри проекта (для восстановления связей)
    var succId:     Int=-1  //идентификатор узла окончания внутри проекта (для восстановления связей)
    var idEdgeRoot: Int=-1  //НЕ УДАЛЯТЬ ссылка для преобразования PrimConvert.initListRelationGrN() 187,188,405,*******************
    var resourceId: Int=-1  //30 (*)Resource ID
    var durationAct:Int=0   //25 (*)Actual Duration(h)
    var durationOrg:Int=0   //8 Original Duration(h)
    var durationRem:Int=0   //9 Remaining Duration(h)
    var calendar:   Int=0   //7 Calendar *****
    var dataConsPrm:Int=-1  //10 Primary Constraint Date
    var dataConsSec:Int=-1  //11 Secondary Constraint Date
    var dataActStr: Int=-1  //13  Actual Start
    var dataActFin: Int=-1  //14 Actual Finish
    var dataEarlSt: Int=0   //17 (*)Early Finish
    var dataEarlFn: Int=0   //18 (*)Early Start
    var dataLateSt: Int=0   //19 (*)Late Finish
    var dataLateFn: Int=0   //20 (*)Late Start
    var dataPlanFn: Int=0   //41 (*)Planned Finish
    var dataPlanSt: Int=0   //42 (*)Planned Start
    var freeFloat:  Int=-1  //для тестирования


    override fun localId(): Int{return idDescr}

    companion object {
        fun find(idProdj: Int, idDescr: Int): Long {
            for (x in dataBaseTableEdge)
                if (x.idProdj == idProdj && x.idDescr == idDescr) return x.id
            return -1
        }//find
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

        fun create(idNewProdject: Int, descr: TaskDescript):EdgeDb{
            val rez = EdgeDb()
            rez.id =  LocalDateBases.newIdDataBaseTableEdge()//id
            rez.idProdj = idNewProdject//idProdj
            rez.dataCreat = DateTim.nowDataLong//dataCreat
//            rez.nameId = -1//nameId
//            rez.titulId = -1//titulId
//            rez.oldId = -1//oldId
            rez.idDescr = descr.idDescr//idDescr
            rez.dataChange = DateTim.nowDataLong//dataChange
//            rez.idSubPrj = -1
//            rez.idSubWBS = -1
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
    }//companion object
}
