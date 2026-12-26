package ms67i.primavera.entityID

import ms67i.primavera.RelTypEnm

/**
 * создан 310726 как альтернатива class PrimRelationId с использаванием перечисления
 * Класс инициализируется объектами PimaveraIsXlsx.lstRelation
 * с заменой строковых параметров на числовые.
 * Значение typReal: Int=0 позволяет выделить созданные
 * новые элементы, отсутствующие в инициализирующем списке.
 * !!! Задержку нельзя сразу убрать, так как список зависимостей
 * формируется вместе со списком работ.
 * !!! Возможно на первомже проходе заменять задержку на работу!!!
 */
data class PrimRelationGr(
    var prdId:   Int,//ссылка на id PrimTaskGr предшественника
    var susId:   Int,//ссылка на id PrimTaskGr последователя
    var typReal: RelTypEnm,//"FS=1"FF=3"SS=2"SF=4 newFS=0
//    var log:     Int=0,
)
