package ms67i.DAOentity

import jakarta.persistence.*

/**
 * текстовые сообщения с привязкой к проектам и критерию объекта проекта
 * Создан 161026
 */
@Entity
@Table(name = "graph_title")
open class TitleDb(
) : IntCommunication<TitleDb> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long = 0   //идентификатор дуги (первичный ключ)
//        get() = field
//        set(value) {
//            field = value
//        }
    @Column( length=253, nullable=false )
    open var name: String = ""
//        get() = field
//        set(value) {
//            field = value
//        }
    @Column( nullable=false )
    open var idProdj: Int = 0  //идентификатор проекта для фильтрации
//        get() = field
//        set(value) {
//            field = value
//        }
    @Column( nullable=false )
    open var idTitle: Int = 0
//        get() = field
//        set(value) {
//            field = value
//        }
//    @CreationTimestamp
//    @Temporal(TemporalType.TIMESTAMP)
    @Column(name="created_time", nullable=false)
    open var dataCreat: Long = 0//унификация записи через время создания (контроль)
//        get() = field
//        set(value) {
//            field = value
//        }
    @Column( nullable=false )
    open var oldId: Long = 0
        //ссылка на предыдушую запись данной работы
//        get() = field
//        set(value) {
//            field = value
//        }

    override fun localId(): Int {
        return idTitle
    }

}
