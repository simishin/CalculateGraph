package ms67i.Primavera.entityStr

import ms67i.Primavera.PrmFildEnum

/**
 * Сласс заглушка для листов данные с которых не обрабатываются
 * используется в Object PimaveraIsXlsx fun initItm(type: Int): PrimaItrf
 */
class PrimUnit: PrimaItrf {
//    override fun set(i: Int, obj: Any) { }
    override fun set(e: PrmFildEnum, obj: Any) {  }
}