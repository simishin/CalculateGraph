package ms67i.dao_entity
/**
 * Создан 141226 как список статусов согласования идентификаторов между зеркалами
 */
enum class SynchronizationStatus(val ch: Char) {
    reserved_approval('A'),              //зарезервирован для утверждения
    request_approval('B'),               //запрос на утверждение
    refusal_approve('C'),                //отказ в утверждении
    approved_not_used('D'),              //утвержден но не использован
    approved_used_begin_updating_project('E'),//утвержден и использован начать обновление проекта
    approved_used_freeze_update('F'),    //утвержден и использован заморозить обновление проекта
    Approved_decommissioned('G'),        //утвержден и выведен из использования (удаление проекта)
    refusal_use_to_free('H'),            //отказ от использования — сделать свободным
    external_request_been_received('J'), //внешний запрос на утверждение поступил
    confirmed_external_request_sent('K'),//подтвержден для внешнего запроса отправил
    external_request_approved_not_used('L'),         //утвержден внешний запрос на не использован
    external_request_approved_project_update('M'),   //утвержден внешний запрос и использован начать обновление проекта
    external_request_approved_project_update_frozen('N'),//утвержден внешний запрос и использован заморозить обновление проекта
    external_request_approved_removed_use('P'),      //утвержден внешний запрос и выведен из использования
    external_identifier_released('R')    //внешний идентификатор освобожден
}//SynchronizationStatus