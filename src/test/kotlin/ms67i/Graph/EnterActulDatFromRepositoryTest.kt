package ms67i.Graph

import ms67i.Graph.entityGr.ProdjectR
import ms67i.Graph.entityPubl.TaskDescript
import ms67i.primavera.ConstraintTypEnm
import ms67i.primavera.PrimStringToInt.lstTaskDscr
import ms67i.primavera.StatusEnm
import ms67i.primavera.TskTypEnm
import ms67i.servis.addEdge
import ms67i.servis.addKnot
import ms67i.servis.isEdgeRelation
import ms67i.servis.prnEdge
import ms67i.servis.prnKnot
import ms67i.servis.prnTaskDscript
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

/**
 * Четвертый тест. Создан 051026
 * Проверка вспомогательных функций по созданию, модификации,
 * объединению и декомпозиции графов.
 * Оерации отвязаны от примаверы.
 */
class EnterActulDatFromRepositoryTest {
    @BeforeEach
    fun setUp() {
        println("-------BeforeEach----------")
        lstTaskDscr.clear()

    }

    @Test
    fun enterActulDatFromRepository() {
    }

    @Test
    fun storeOfCalculateDataToRepository() {
    }

    @Test
    fun createNewGraphTest() {
        println("----createNewGraph----")
        val descript= TaskDescript(7,
            9,
            StatusEnm.ACTIV,
            12,
            TskTypEnm.Task,
            ConstraintTypEnm.NOT,
            "a0001",
            "test-first")
        lstTaskDscr.add(descript)

        val pr = ProdjectR(descript)

        pr.addEdge(11,21,17)
        pr.addEdge(11,21,22)
        pr.addEdge(12,19,17)
        pr.addKnot(15,-1,8)
        pr.addKnot(21,9,9)
        pr.addEdge(15,21,22)
        println("-----------")
        prnTaskDscript()
        pr.prnEdge()
        pr.prnKnot()
        assertTrue(pr.isEdgeRelation(11,21,11,21,12,19,15,21))
    }

    @Test
    fun createNewGraphFromEdge() {
    }

    @Test
    fun add() {
    }

    @Test
    fun sub() {
    }

}