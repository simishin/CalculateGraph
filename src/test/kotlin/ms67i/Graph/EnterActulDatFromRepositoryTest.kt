package ms67i.Graph

import ms67i.Graph.entityGr.ProdjectR
import ms67i.Graph.entityPubl.TaskDescript
import ms67i.Primavera.ConstraintTypEnm
import ms67i.Primavera.PrimStringToInt.lstTaskDscr
import ms67i.Primavera.StatusEnm
import ms67i.Primavera.TskTypEnm
import ms67i.servis.addEdge
import ms67i.servis.addKnot
import ms67i.servis.prnEdge
import ms67i.servis.prnKnot
import ms67i.servis.prnTaskDscript
import org.junit.jupiter.api.Assertions.*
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

        val y = ProdjectR(descript)

        y.addEdge(11,21,17)
        y.addEdge(11,21,22)
        y.addEdge(12,19,17)
        y.addKnot(15,-1,8)
        y.addKnot(21,9,9)
        y.addEdge(15,21,22)
        println("-----------")
        prnTaskDscript()
        y.prnEdge()
        y.prnKnot()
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