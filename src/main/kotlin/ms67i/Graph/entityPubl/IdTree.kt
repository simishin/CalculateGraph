package ms67i.Graph.entityPubl

/**
 * Базовый класс для композиции вместо наследования,
 * определяющий поведение системы при создании объектов
 * реализует функцию идентификатора наследуемого объекта
 *
 * title, level, root заблокированы для изменения с целью безопасности
 * id - изменяем, так как он должен создаваться позже самого объекта
 */
data class IdTree(
    var name:  String="",//наименование
    var level:  Int=-1,//уровень вложенности
    var root:   Int=-1,//ссылка не верхний уровень
    var title: String="",//Описание
    var id:     Int=-1,//идентификатор
){
    constructor():this("",-1)//используется для инициализации объектта в fun putTree
    override fun equals(other: Any?): Boolean {
//        println(">>>")
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as IdTree
//        println(">>$$id=${other.id} ${root}=${other.root} $level=${other.level} $$title=${other.title}")
        if ((id<0) or (other.id<0)) {
            if (root != other.root) return false
            if (level != other.level) return false
            if (name != other.name) return false
        }
        else if (id != other.id) return false
        return true
    }//equals

    fun isEQandSET(other: IdTree): Boolean {
        if (other.name.isEmpty())
            return this.title == other.title
        else {//имя существует
            if (this.name.isEmpty()){
                if (this.title != other.title) return false
                this.name = other.name
                return true
            } else {//оба имени существуют
                if (this.name != other.name)  return false
                if (this.title.isEmpty()) this.title = other.title
                return true
            }
        }
    }//isEQandSET
    override fun toString(): String { return " $id  \t$root  \tL$level \t'$name' \t'$title'" }
}//class IdTree
