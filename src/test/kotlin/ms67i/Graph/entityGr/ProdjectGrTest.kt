package ms67i.Graph.entityGr


import ms67i.Primavera.ConstraintTypEnm
import ms67i.Primavera.PrimConvert.initListRelationGrN
import ms67i.Primavera.PrimConvert.initListTaskGr
import ms67i.utilits.RootData
import ms67i.Primavera.StatusEnm
import ms67i.Primavera.TskTypEnm
import ms67i.Primavera.entityStr.PrimUser
import ms67i.utilits.absolutData
import ms67i.servis.addRelationPrim
import ms67i.servis.addTaskPrim
import ms67i.servis.clear
import ms67i.servis.convertPrimaveraFormatToGraph
import ms67i.servis.isEdgeRelation
import ms67i.servis.isRelationGrId
import ms67i.servis.prnEdge
import ms67i.servis.prnKnot
import ms67i.servis.prnTaskDscript
import ms67i.servis.prnTaskGr
import ms67i.utilits.nowData
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * Третий тест.
 * Второй тест в class PrimConvertTest (проверка преобразования в граф)
 * Прервый тест в class PrimConvertToFSTest - аналогичен второму
 * Проверка логического расчета и расчета с ограничениями.
 * Исходные данные в формате пост-примавера.
 * В процессе создания теста было:
 * -Изменены типы узлов. Добавлены узлы начала и узлы окончания,
 * как узлы имеющие ограничения. И сохранен тип узла, как не имеющего ограничение.
 * Состояние соблюдения ограничения вынесено в отдельную переменную.
 * !!!! Расчет свободного резерва не доделан !!!!
 */
class ProdjectGrTest {
    @Test
    fun calculateTest_D() {//
        addTaskPrim(50,7, -12,-17,TskTypEnm.Str)
        addTaskPrim(51,6, -12,-17,TskTypEnm.Fin)
        addTaskPrim(52,9, -12,-10,TskTypEnm.HUM)
        addTaskPrim(53,8, -1,7,TskTypEnm.Task)
        addTaskPrim(54,5, -2,1,TskTypEnm.TskR)
        addTaskPrim(53,11, -4,RootData,TskTypEnm.Task)
        val primUser=initPrim()
        val prdt1=primUser.translData(12)
        prnTaskDscript()
        prnTaskGr()
        val y = convertPrimaveraFormatToGraph()
        println("-----------")
        assertTrue(y.calculate(0))
        y.prnEdge()
        y.prnKnot()
        assertEquals(11,y.descr.durationRem)
        assertEquals(11,(y.descr.dataEarlFn-absolutData(y.descr.dataEarlSt)))
        assertEquals(0,y.descr.freeFloat)
        clear(y)
//        println("+++++++++++++++")
//        y.prnEdge()
//        y.prnKnot()
//        prnTaskDscript()
//        prnTaskGr()
//        prnRelationGr()
//        prnRelationPrim()
//        prnTaskCon()
    }//calculateTest_D

    @Test
    fun calculateTest_C() {//
        addTaskPrim(50,0,TskTypEnm.Str,StatusEnm.WAIT,ConstraintTypEnm.SAFT,2)
        addTaskPrim(51,90,TskTypEnm.HUM)
        addTaskPrim(52,5)
        addTaskPrim(53,3)
        addTaskPrim(54,7,TskTypEnm.TskR)
        addTaskPrim(55,4,TskTypEnm.TskR)
        addTaskPrim(56,0,TskTypEnm.Fin)
        addTaskPrim(57,6)
        addRelationPrim(50, 51)
        addRelationPrim(50, 52)
        addRelationPrim(50, 54)
        addRelationPrim(52, 53)
        addRelationPrim(54, 55)
        addRelationPrim(51, 56)
        addRelationPrim(53, 56)
        addRelationPrim(55, 56)
        addRelationPrim(57, 50)
        val primUser=initPrim()
        val prdt1=primUser.translData(12)
        prnTaskDscript()
        assertTrue(isRelationGrId(0,1,0,2,0,4,2,3,4,5,1,6,3,6,5,6,7,0))
        val y = convertPrimaveraFormatToGraph()
        assertTrue(y.isEdgeRelation(2,3,2,4,4,3,2,5,5,3,0,2,3,1))
        assertTrue(y.addTaskPrimRoot(0,1,3))
        y.prnEdge()
        assertTrue(y.calculate(0))
        println("-----------")
        y.prnEdge()
        y.prnKnot()
        assertEquals(14,y.descr.durationRem)
        assertEquals(17,(y.descr.dataEarlFn-absolutData(y.descr.dataEarlSt)))
        assertEquals(3,y.descr.freeFloat)
//        println("end:${y.endKnot.earlyTask} ${y.endKnot.lateTask} beg:${y.begKnot.lateTask} " +
//                "dur:${y.rootEdge.restDur} /${(y.endKnot.earlyTask-y.begKnot.earlyTask)}")
//        assertEquals(14,y.rootEdge.restDur)
//        assertEquals(17,(y.endKnot.earlyTask-y.begKnot.earlyTask))
        clear(y)
    }

    @Test
    fun calculateTest_B() {//

        addTaskPrim(0,4)
        addTaskPrim(1,5,ConstraintTypEnm.SAFT,12)
        addTaskPrim(2,3)
        addTaskPrim(3,7)

        addRelationPrim(0, 1)
        addRelationPrim(1, 2)
        addRelationPrim(3, 2)
        val primUser=initPrim()

        val prdt1=primUser.translData(12)
        prnTaskDscript()
//        prnRelationGr()
        assertTrue(isRelationGrId(2,1,0,2,1,5,5,3,4,5))
        val y = convertPrimaveraFormatToGraph()
        assertTrue(y.isEdgeRelation(0,2,2,3,3,1,0,3))
//        println()
//        prnEdge()
//        prnKnot()
        println("now: ${nowData()}")
        y.calculate(0)
        println("-----------")
        y.prnEdge()
        y.prnKnot()
        assertEquals(12,y.descr.durationRem)
        println("${y.descr.dataEarlSt} ${y.descr.dataEarlFn} ${y.descr.dataLateSt} ${y.descr.dataLateFn}")
        assertEquals(20,(y.descr.dataEarlFn-absolutData(y.descr.dataEarlSt)))
        assertEquals(8,y.descr.freeFloat)
//        val rez = y.endKnot.earlyTask
//        println("end:${y.endKnot.earlyTask} ${y.endKnot.lateTask} beg:${y.begKnot.lateTask} " +
//                "dur:${y.rootEdge.restDur} /${(y.endKnot.earlyTask-y.begKnot.earlyTask)}")
//        assertEquals(12,y.rootEdge.restDur)
//        assertEquals(20,(y.endKnot.earlyTask-y.begKnot.earlyTask))
        clear(y)
    }

    @Test
    fun calculateTest_A() {// base PrimConvertTest_FN
        addTaskPrim(0,4)
        addTaskPrim(1,5)
        addTaskPrim(2,3)
        addTaskPrim(3,7)
        addTaskPrim(4,2)
        addTaskPrim(5,8)
        addRelationPrim(0, 1)
        addRelationPrim(1, 2)
        addRelationPrim(3, 1)
        addRelationPrim(3, 4)
        addRelationPrim(1, 5)
        addRelationPrim(4, 5)
        val primUser=initPrim()
//        prnRelationGr()
        prnTaskDscript()
        prnTaskGr()
        assertTrue(isRelationGrId(0,6,8,2,
            6,1,7,6,
            3,7,7,4,
            1,8,8,9,
            9,5,4,9))

        val y = convertPrimaveraFormatToGraph()
        println()
        y.prnEdge()
//
        assertTrue(y.isEdgeRelation(0,2,
            2,4,4,1,0,3,3,5,5,1,3,2,4,5))
        y.prnKnot()
//        val begKnot: Knot = Knot(67,69,-1,-1,-1)
//        val endKnot: Knot = Knot(68,69,-1,-1,-1)
//        val x = EdgeTask(97,-1,-1,TskTypEnm.HUM)
//        val y = ProdjectGr(x,begKnot,endKnot)
//        val lE=y.lstEdge
//        val lK=y.lstKnot
//        y.init()
//        x.dataStr=10
//        prnEdge(y)
//        prnKnot(y)
        y.calculate(0)
        println("-----------")
        y.prnEdge()
        y.prnKnot()
//        val rez = y.endKnot.earlyTask
        println(y.descr.dataEarlFn)
        assertEquals(y.descr.dataEarlFn, nowData() +20)//20
        assertEquals(20,y.descr.durationRem)
        assertEquals(0,y.descr.freeFloat)
        clear(y)
    }
    }//calculateTest_A
    //****************************************
    fun initPrim():PrimUser {
//        prnRelationPrim()
        val primUser = PrimUser()
        primUser.formatData()
        val b1 = initListTaskGr(primUser) //Инициализация stTaskId,  lstTaskDscr
//        prnTaskDscript()
        val b2 = initListRelationGrN()
//        prnTaskGr()
//        prnRelationGr()
        return primUser
}//ProdjectGrTest