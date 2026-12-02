package ms67i.JsonXlsx.entityJSON

import java.io.FileWriter

interface SerializMs67i {//SerializMs67i//SerializMs67i
    /**
     * Функция полного копирования объекта во вновь созданный.
     * Вызывается из class OperationJSON fun readObjectR и
     * объектов содержащих вложенные объекты
     */
    fun copy(itm: Any)
    /**
     * Сервисная функция печати объекта для отладки ПО
     */
    fun prnt(bgn: String ="",end: String =""):String {return "??? interface SerializMs67i"}
    /**
     * Создание нового объекта для дальнейшего заполнения полей данными
     * Вызывается из class OperationJSON fun readObject и fun readArrObjectR
     */
    fun newObj(): SerializMs67i
    /**
     * Получение массива имен полей для сопоставления в JSON
     * Вызывается из class OperationJSON fun readObject
     */
    fun nameFild(): Array<String>
    /**
     * Запись данных в поле и возвращение текущего объекта или
     * нулевого значения, если не совпадение типов при записи в поле
     * или нового объекта если переходим на вложенный объект, где
     * id - номер соответствующего поля из массива, начиная с нуля
     * value - значение поля и type - тип значения для контроля корректности
     * возвращает тот же объект с заполненным полем
     */
    fun set(id: Int, value: String, type: Int): SerializMs67i
    /**
     * Переброска полученного результата предыдущего вызова в поле типа объект
     * или массива. Применяется для сохранения вложенного объекта в текущем объекте
     */
    fun set(id: Int, obj: SerializMs67i): SerializMs67i { return this }
    /**
     *Отладочная функция обозначения класса объекта без лишней информации
     */
    fun prnType():String{ return "??? interface SerializMs67i" }
    /**
     * Возвращает значение поля, по заданному номеру, в виде строки
     * Нумерация начинается с нуля и соответствует массиву из fun nameFild()
     */
    fun getJson(i: Int): String { return ""}
    fun getJson(): String {
        val ar = nameFild()
        var i=0
        var str = "{\n"
        for (x in ar){
            str +="  \"$x\":${getJson(i++)},\n";
        }
        return str.dropLast(2)+"\n}"
//            return "$str}"
    }//getJson()
    fun getJsonGl(wrt: FileWriter) {
        val ar = nameFild()
        var i=0
        wrt.write("{")
        val k = ar.size-1
        while (i<k){
            wrt.write("  \"${ar[i]}\":${getJson(i++)}")
            wrt.write(",\n")
        }
        wrt.write("  \"${ar[i]}\":${getJson(i++)}")

//        for (x in ar){
//            wrt.write("  \"$x\":${getJson(i++)},\n")
//        }
        wrt.write("}")
    }//getJsonGl
    fun getJsonGlR(wrt: FileWriter) {
        val ar = nameFild()
        var i=0
        wrt.write("{")
        for (x in ar){
            wrt.write("  \"$x\":${getJson(i++)},\n")
        }
        wrt.write("}")
    }//getJsonGl
}//SerializMs67i


/**
 * Пусть существует объект чтения файла с указателем положения.
 * По запросу он возвращает пару переменная-значение
 * или факт перехода на уровень или к следующему элементу массива
 * и при этом хранит стек вложенности объектов по их именам.
 *
 * Головной объект вызывает функцию десериализации.
 * Запрашивается чтение и по возвращённому имени заполняется поле
 * если это подкласс то вызывается функция чтения подкласса
 * с возможной ей передачей ссылки для функции чтения
 * (функция чтения создает свой объект с указателем места чтения и вложенности)
 * Если это массив то создаётся пустой массив и далее он заполняется
 * Функция чтения должна сигнализировать о процессе чтения массива
 *
 * Возможен вариант чтения примитивного типа, объекта (фигурные скобки),
 * массива примитивных типов (квадратные скобки),
 * массива объектов (фигурные скобки через запитую в квадратных скобках)
 *
 * Рекурсивная функция
 */