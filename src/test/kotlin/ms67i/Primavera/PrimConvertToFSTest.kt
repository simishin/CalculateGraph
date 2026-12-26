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
import ms67i.servis.prnRelationPrim
import ms67i.servis.prnTaskDscript
import ms67i.servis.prnTaskGr
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

/**
 *  Первый тест.
 *  Проверяю преобразование формата примаверы в формат графа.
 *  Второй тест в class PrimConvertTest (Проверяю
 *  преобразование формата примаверы в формат графа.)
 *  третий тест в class ProdjectGrTest (проверка расчета)
 */

class PrimConvertToFSTest {
    /**
     * Проверка связей графика (Половинчатое преобразование)
     */
    @Test
    fun PrimConvertTest_A(){
    //только создание работ без зависимостей
        addTaskPrim(0,0, TskTypEnm.Str)
        addTaskPrim(1,0, TskTypEnm.Fin)
        addTaskPrim(2)
        addTaskPrim(3,8, TskTypEnm.TskR)
        addTaskPrim(4,99, TskTypEnm.HUM)
        addTaskPrim(5,99, TskTypEnm.WB)
        addTaskPrim(6, TskTypEnm.Str, ConstraintTypEnm.SBEF)
        addTaskPrim(7, TskTypEnm.Fin, ConstraintTypEnm.FBEF)
        addTaskPrim(8, ConstraintTypEnm.SBEF)
        addTaskPrim(9, ConstraintTypEnm.FBEF)
        addTaskPrim(10, ConstraintTypEnm.SBEF)
        addTaskPrim(11, ConstraintTypEnm.SBFA)
        addTaskPrim(12, ConstraintTypEnm.SBFA)
        initPrim()
        prnRelationGr()
        assertTrue(isRelationGrId(9,8,
            10,11,13,12,15,14,14,16,18,17,17,19))
        clear()
    }
    @Test
    fun PrimConvertTest_D(){
        addTaskPrim(0, ConstraintTypEnm.SBEF)
        addTaskPrim(1, ConstraintTypEnm.FBEF)
        addTaskPrim(2)
        addRelationPrim(0,1)
        addRelationPrim(1,2)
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
        assertTrue(pr.isEdgeRelation(2,4,
            4,3,3,1,0,2))
        clear(pr)
    }

    @Test
    fun PrimConvertTest_FNs() {
//        addTaskPrim(0)
        addTaskPrim(0)
        addTaskPrim(1)
        addTaskPrim(2)
        addTaskPrim(3)
        addTaskPrim(4)
        addTaskPrim(5)
        addRelationPrim(0, 1)
        addRelationPrim(1, 2)
        addRelationPrim(3, 1)
        addRelationPrim(3, 4)
        addRelationPrim(1, 5)
        addRelationPrim(4, 5)
        initPrim()
        prnRelationGr()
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
            2,4,4,1,0,3,3,5,5,1,3,2,4,5))
        clear(pr)
    }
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
//        prnRelationGr()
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
    fun PrimConvertTest_HR() {// Relation SS
        addTaskPrim(0,0, TskTypEnm.Str)
        addTaskPrim(1,0, TskTypEnm.Str)
        addTaskPrim(2)
        addTaskPrim(3)
        addTaskPrim(4)
        addRelationPrim(0, 3, RelTypEnm.SS)
        addRelationPrim(0, 1, RelTypEnm.SS,9)
        addRelationPrim(1, 2, RelTypEnm.SS)
        addRelationPrim(2, 3, RelTypEnm.SS)
        addRelationPrim(2, 4, RelTypEnm.SS,7)
        initPrim()
//        prnRelationGr()
        assertTrue(isRelationGrId(0,7,0,5,
            5,1,1,6,6,2,7,3,6,7,6,8,8,4))
        val pr=convertPrimaveraFormatToGraph()
        println()
        pr.prnEdge()
        pr.prnKnot()
        assertTrue(pr.isEdgeRelation(4,1,
            5,1,
            6,1,2,3,
            4,6,2,5,
            3,4,4,5, 0,2))
        clear(pr)
    }
    @Test
    fun PrimConvertTest_JR() {// Relation FF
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
        prnRelationGr()
        assertTrue(isRelationGrId(5,1,0,1,
            3,5,2,6,5,7,7,6,0,6,4,8,6,9,9,8,1,8))
        val pr=convertPrimaveraFormatToGraph()
        println()
        pr.prnEdge()
        pr.prnKnot()
        assertTrue(pr.isEdgeRelation(0,5,0,4,0,6,
            4,5,5,6,4,3,
            2,3,2,5,3,6,0,2,6,1))
        clear(pr)
    }
    @Test
    fun PrimConvertTest_K() {// Relation SF
        addTaskPrim(0,0, TskTypEnm.Str)
        addTaskPrim(1,0, TskTypEnm.Fin)
        addTaskPrim(2)
        addTaskPrim(3)
        addTaskPrim(4)
        addRelationPrim(0, 4)
        addRelationPrim(2, 1)
        addRelationPrim(3, 1)
        addRelationPrim(0, 2, RelTypEnm.SF)
        addRelationPrim(3, 2, RelTypEnm.SF)
        addRelationPrim(4, 3, RelTypEnm.SF)
        initPrim()
        prnRelationGr()
        assertTrue(isRelationGrId(0,7,5,1,
            8,1,2,5,0,5,6,3,6,5,7,4,3,8,7,8))
        val pr=convertPrimaveraFormatToGraph()
        println()
        pr.prnEdge()
        pr.prnKnot()
        assertTrue(pr.isEdgeRelation(0,4,
        5,7,6,1,2,6,4,3,7,3,
            2,4,5,4,6,7,0,2,3,1,0,5))
        clear(pr)
    }

    //****************************************
    fun initPrim() {
        prnRelationPrim()
        val primUser = PrimUser()
        primUser.formatData()
        val b1 = initListTaskGr(primUser) //Инициализация stTaskId,  lstTaskDscr
        prnTaskDscript()
        val b2 = initListRelationGrN()
        prnTaskGr()
    }
}//PrimConvertToFSTest