package ms67i.primavera.entityStr

import ms67i.primavera.PrmFildEnum

/**
 * Класс заглушка для листов данные с которых не обрабатываются.
 * Используется в Object PimaveraIsXlsx fun initItm(type: Int): PrimaItrf
 */
class PrimUnit: PrimaItrf {
    override fun set(e: PrmFildEnum, obj: Any) {  }
}