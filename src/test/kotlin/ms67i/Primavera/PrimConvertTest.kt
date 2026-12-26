package ms67i.Primavera

import ms67i.primavera.ConstraintTypEnm
import ms67i.primavera.PrimConvert.initListRelationGrN
import ms67i.primavera.PrimConvert.initListTaskGr
import ms67i.primavera.RelTypEnm
import ms67i.primavera.TskTypEnm
import ms67i.primavera.entityStr.PrimUser
import ms67i.servis.addRelationPrim
import ms67i.servis.addTaskPrim
import ms67i.servis.clear
import ms67i.servis.convertPrimaveraFormatToGraph
import ms67i.servis.isEdgeRelation
import ms67i.servis.isRelationGrId
import ms67i.servis.prnEdge
import ms67i.servis.prnKnot
import ms67i.servis.prnRelationGr
import ms67i.servis.prnTaskDscript
import ms67i.servis.prnTaskGr
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 * Второй тест.
 * Первый тест в class PrimConvertToFSTest- аналогичный
 * третий тест в class ProdjectGrTest (проверка расчета)
 * Проверяю преобразование формата примаверы в формат графа.
 */
class PrimConvertTest {
    fun initPrim(){
//        prnRelationPrim()
        val primUser = PrimUser()
        primUser.formatData()
        val b1 = initListTaskGr(primUser) //Инициализация stTaskId,  lstTaskDscr
        prnTaskDscript()
        val b2 = initListRelationGrN()
//        prnTaskGr()
//        prnRelationGr()
    }//****************************************

    @Test
    fun PrimConvertTest_H() {// Relation SS

        addTaskPrim(0,0, TskTypEnm.Str)
        addTaskPrim(1,0, TskTypEnm.Str)
        addTaskPrim(2)
        addTaskPrim(3)
        addTaskPrim(4)
        addRelationPrim(0, 1, RelTypEnm.SS,9)
        addRelationPrim(1, 2, RelTypEnm.SS)
        addRelationPrim(2, 3, RelTypEnm.SS)
        addRelationPrim(2, 4, RelTypEnm.SS,7)
        initPrim()
        prnRelationGr()
        assertTrue(isRelationGrId(0,5,
            5,1,1,6,6,2,6,3,6,7,7,4))
        val pr=convertPrimaveraFormatToGraph()
        println()
        pr.prnEdge()
        pr.prnKnot()
        assertTrue(pr.isEdgeRelation(4,1,
            4,1,5,1,2,3,4,5,3,4,0,2))
        clear(pr)
    }
    @Test
    fun PrimConvertTest_G() {// Relation FF

        addTaskPrim(0,0, TskTypEnm.Fin)
        addTaskPrim(1,0, TskTypEnm.Fin)
        addTaskPrim(2)
        addTaskPrim(3)
        addTaskPrim(4)
        addRelationPrim(3, 1, RelTypEnm.FF)
        addRelationPrim(0, 1, RelTypEnm.FF)
        addRelationPrim(3, 2, RelTypEnm.FF,9)
        addRelationPrim(0, 2, RelTypEnm.FF)
        addRelationPrim(2, 4, RelTypEnm.FF,7)
        addRelationPrim(1, 4, RelTypEnm.FF)
        initPrim()
//        prnRelationGr()
//        prnTaskGr()
//        prnRelationGr()
        assertTrue(isRelationGrId(5,1,0,1,3,5,
            2,6,5,7,7,6,0,6,4,8,6,9,9,8,1,8))
        val pr=convertPrimaveraFormatToGraph()
        println()
        pr.prnEdge()
        pr.prnKnot()
        assertTrue(pr.isEdgeRelation(0,5,0,4,0,6,
            4,5,5,6,4,3,
            2,3,2,5,3,6,
            0,2,6,1))
        clear(pr)
    }
    //***************************************
    @Test
    fun PrimConvertTest_F() {

        addTaskPrim(1)
        addTaskPrim(2)
        addTaskPrim(3)
        addTaskPrim(4)
        addTaskPrim(5)
        addTaskPrim(6)
        addRelationPrim(1, 2)
        addRelationPrim(2, 3)
        addRelationPrim(4, 2)
        addRelationPrim(4, 5)
        addRelationPrim(2, 6)
        addRelationPrim(5, 6)
        initPrim()
        assertTrue(isRelationGrId(0,6,8,2,
            6,1,7,6,
            3,7,7,4,
            1,8,8,9,
            9,5,4,9))
        val pr=convertPrimaveraFormatToGraph()
        println()
        pr.prnEdge()
        pr.prnKnot()
        assertTrue(pr.isEdgeRelation(0,2,
            2,4,4,1,
            0,3,3,5,
            5,1,3,2,
            4,5))
        clear(pr)
    }
    @Test
    fun PrimConvertTest_E(){

        addTaskPrim(1,7)
        addTaskPrim(2,6)
        addTaskPrim(3,9)
        addTaskPrim(4,8)
        addRelationPrim(1,2)
        addRelationPrim(1,3)
        addRelationPrim(4,3)
        initPrim()
        assertTrue(isRelationGrId(4,1,0,4,
                4,5,5,2,3,5))
        val pr=convertPrimaveraFormatToGraph()
        println()
        pr.prnEdge()
        pr.prnKnot()
        assertTrue(pr.isEdgeRelation(0,2,
            2,1,3,1,0,3,2,3))
        clear(pr)
    }

    @Test
    fun PrimConvertTest_D(){

        addTaskPrim(1,17, ConstraintTypEnm.SBEF)
        addTaskPrim(2,18, ConstraintTypEnm.FBEF)
        addTaskPrim(3,33)
        addRelationPrim(1,2)
        addRelationPrim(2,3)
        initPrim()
        assertTrue(isRelationGrId(1,0,
            2,3,
            0,2,
            3,4))
        prnRelationGr()
        val pr=convertPrimaveraFormatToGraph()
        println()
        prnTaskGr()
        pr.prnEdge()
        pr.prnKnot()
        assertTrue(pr.isEdgeRelation(2,4,4,3,3,1,0,2))
        clear(pr)
    }

    @Test
    fun PrimConvertTest_C(){

        addTaskPrim(1)
        addTaskPrim(2)
        addTaskPrim(3,99, TskTypEnm.HUM)
        addTaskPrim(4)
        addRelationPrim(1,2)
        addRelationPrim(1,3, RelTypEnm.SS)
        addRelationPrim(1,3, RelTypEnm.FF)
        addRelationPrim(2,3, RelTypEnm.FF)
        addRelationPrim(3,4)
        addRelationPrim(2,4)
        initPrim()
        clear()
    }


    @Test
    fun PrimConvertTest_B(){// ERROR (SS)

        addTaskPrim(1, TskTypEnm.Str, ConstraintTypEnm.SBEF)
        addTaskPrim(4,0, TskTypEnm.Fin)
        addTaskPrim(5)
        addTaskPrim(3, ConstraintTypEnm.FBEF)
        addRelationPrim(1,5, RelTypEnm.SS,7)
        addRelationPrim(3,4, RelTypEnm.SS)
        addRelationPrim(5,4, RelTypEnm.FF)
        addTaskPrim(2)
        addRelationPrim(5,2, RelTypEnm.FF)
        initPrim()
        assertTrue(isRelationGrId(3,4,0,6,6,2,7,3,7,1,8,1,2,8,5,9,8,9))
        prnTaskGr()
        prnRelationGr()
        val pr=convertPrimaveraFormatToGraph()
        println()
//        prnTaskGr()
        pr.prnEdge()
        pr.prnKnot()
        assertTrue(pr.isEdgeRelation(8,6,5,4,
            0,7,2,8,5,3,6,3,6,7,
            0,2,3,1,4,1,0,5,7,1))
        clear(pr)
    }

    @Test
    fun PrimConvertTest_A() { //от 170926

        addTaskPrim(100,15)
        addTaskPrim(101,12, ConstraintTypEnm.SBEF)
        addTaskPrim(102,14)
        addRelationPrim(100,101,5)
        addRelationPrim(101,102, RelTypEnm.SS)
        initPrim()
        assertTrue(isRelationGrId(2,1,0,4,4,2,2,3))
        prnTaskGr()
        prnRelationGr()
        val pr=convertPrimaveraFormatToGraph()
        println()
//        prnTaskGr()
        pr.prnEdge()
        pr.prnKnot()
        assertTrue(pr.isEdgeRelation(0,3,2,1,2,1,3,2))
        clear(pr)
    }

}//class PrimConvertTest