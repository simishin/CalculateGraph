package ms67i.JsonXlsx

import ms67i.JsonXlsx.entityJSON.SerializMs67i
import ms67i.utilits.OperationsFile
import java.io.BufferedReader
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.FileWriter
import java.io.IOException

/**
 * Класс создан 030526 (010626) в проекте testKotFX и testFX для
 * сериализация и десериализации объектов в JSON.
 * Для работы класса требуется чтоб объекты
 * реализовывали interface SerializMs67i
 * Реализует стандарт JSON5 в части запятых
 */

class OperationJSON constructor(fileName: String) {
    var brSmIn: BufferedReader? = null //источник данных (вместо fin)
    var fin: FileInputStream? = null //источник данных
    var type: Int = 0 //1-строка, 2-целое, 4-вещественое, 8-ИСТИНА, 16-ЛОЖ, 32-NULL
    var key: String =""    //имя поля
    var isKey: Boolean = false
    var value: String =""   //значение поля
    var rez: Int = -1// 1-, 2-[ 3-] 4x 5-{ 6-}

    data class inerFld(val key: String, val obj: SerializMs67i, val isArr: Boolean = false)
    val queInr = ArrayList<inerFld>()

    init {
        try {
            fin = FileInputStream(fileName)
            brSmIn = BufferedReader(FileInputStream(fileName).reader(OperationsFile.kodCharOs()))
        } catch (e: FileNotFoundException) {
            fin?.close()
            fin = null
        }
    }//init
    override fun toString(): String {
        return " $rez r ${type}t ${queInr.size} >$key<>$value<"
    }

    fun close(){
        fin?.close()
        fin = null
    }

    fun readObject(itm: SerializMs67i): SerializMs67i? {
        var x = itm.newObj()
        while ( readItem().rez > 0 ) {
            val v = numbFild(key,*x.nameFild())
//            println(prnt()+" v$v  ")
            when(rez){
                5 -> {  //{
                    queInr.add(inerFld(key,x))
                    //определили класс следующей записи и переключились на него
                    x = x.set(v,value,type) //  x = x.set(obj)
                }
                6 -> {  //}
                    isKey = false
                    //имеет закрывающийся класс и сохраняем в него последние данные
                    x.set(v,value,type)// x.set(obj)
                    //возвращаюсь на предыдущий класс в иерархии
                    val y = queInr.removeLast()
                    key=y.key
                    val i = numbFild(key,*y.obj.nameFild())
                    //забрасываю вложенный объект в восстановленный объект
                    x =y.obj.set(i,x)
                    if (queInr.isEmpty()) {
                        return x
                    }
                }
                1 ->{
                    if (isKey) x = x.set(v, value, type)
                }
                3 ->{
                    if (isKey) x = x.set(v, value, type)
                }
            }//when
        }//while
        return null
    }

    companion object{//companion *****************************
    fun readObjectR(fileName: String, itm: SerializMs67i) {
//        println(">>>rearObject()>>>" + fileName)
        val obj = OperationJSON(fileName)
        obj.readObject(itm)?.let { itm.copy(it) }
        obj.close()
    }//readObject --------------------------
    fun readArrObjectR(fileName: String, arr: ArrayList<SerializMs67i>) {
//        println(">>>OperationJSON.readArrObject()>>>"+fileName)
        val obj = OperationJSON(fileName)
        if (arr.isEmpty()) {
//            println("Error array is empty. Exit function: OperationJSON.readArrObject")
            return
        }
        val itm = arr.removeLast()
        //---------------------------------
        var d = obj.readObject(itm)
        while (d != null) {
            arr.add(d)
            d = obj.readObject(itm.newObj())
        }
        obj.close()
    }//readArrObject ----------------------------
        /**
         * Вывод в поток консоли содержимого указанного в параметре файла
         */
        fun prnt(fileName: String){
            val obj =  OperationJSON(fileName)
            var i = -1
            try {
                while ((obj.brSmIn!!.read().also { i = it }) != -1) {
                    print(i.toChar())
                }
            } catch (e: FileNotFoundException) {
                println("ERROR in OperationJSON.prnt() read file")
            }
            obj.fin?.close()
            println("   =>")
        }//print

        /**
         * Сериализация малых (помещаются в строку) объектов в JSON
         */
        fun writeJson(fileName: String, itm: SerializMs67i){
            try {
                val wrt = FileWriter(fileName, false)
                wrt.write(itm.getJson())
                wrt.flush();
            }
            catch(e: IOException){ println(e.message ) }
        }//writeJson

        fun writeJson(fileName: String, arr: List<SerializMs67i>){
            try {
                val wrt = FileWriter(fileName, false)
                wrt.write("[")
                for (x in arr){
                    wrt.write(x.getJson())
                    wrt.write(",")
                }
                wrt.write("]")
                wrt.flush();
            }
            catch(e: IOException){ println(e.message ) }
        }//writeJson
        /**
         * Сериализация больших объектов в JSON
         */
        fun writeJsonGl(fileName: String, arr: List<SerializMs67i>){
            if (arr.isEmpty()) return
            try {
                val wrt = FileWriter(fileName, false)
                wrt.write("[")
                var i =0
                val k = arr.size-1
                while (i<k){
                    arr[i++].getJsonGl(wrt)
                    wrt.write(",")
                }
                arr[i].getJsonGl(wrt)
                //----------------------
//                for (x in arr){
//                    x.getJsonGl(wrt)
//                    wrt.write(",")
//                }
                wrt.write("]")
                wrt.flush();
            }
            catch(e: IOException){ println(e.message ) }
        }//writeJsonGl

        fun writeJsonGlR(fileName: String, arr: ArrayList<SerializMs67i>){
            try {
                val wrt = FileWriter(fileName, false)
                wrt.write("[")
                for (x in arr){
                    x.getJsonGl(wrt)
                    wrt.write(",")
                }
                wrt.write("]")
                wrt.flush();
            }
            catch(e: IOException){ println(e.message ) }
        }//writeJsonGl
        fun writeJsonGl(fileName: String, itm: SerializMs67i){
            try {
                val wrt = FileWriter(fileName, false)
                itm.getJsonGl(wrt)
                wrt.flush();
            }
            catch(e: IOException){ println(e.message ) }
        }
        /**
         * определения соответствия считанного имени поля списку полей объекта
         * call from serializ class fun set()
         */
        fun numbFild(tstr: String, vararg namesFilds: String): Int{
            var i: Int = -1
            while (++i < namesFilds.size){
                if (namesFilds[i] == tstr){ return i}
            }
            return -1
        }//numbFild()
    }//companion *******************************************

    fun readItem(): OperationJSON {
        var i: Char = (-1).toChar()
        var isFld = false
        val str: StringBuffer = StringBuffer("")
        var b=true
        type=0
        try {
            while ((brSmIn!!.read().also { i = it.toChar() }) != -1) {
                if (i=='\\' ) {
                    b=false
                    continue}
                if (b and (i=='"') ) {
                    isFld = !isFld
                    continue
                }
                b=true
                if (isFld) {//читаем строку в кавычках
                    str.append(i)
                    type = type or 1
                    continue
                }
                when(i){
                    '{' -> {
                        str.setLength(0)
                        rez=5
                        type=5
                        return this //начало чтения объекта, понижение уровня (тоько ключ )
                    }
                    '}' -> {
                        value = str.toString()
                        rez=6
                        return this //сохранение объекта, повышение уровня
                    }
                    ':' -> {
                        key = str.toString()
                        isKey=true
                        str.setLength(0)
                        type=0
                    }
                    '[' -> {
                        value =""
                        rez=2
                        type=3
                        return this //начало чтения массива
                    }
                    ']' -> {
                        value = str.toString()
                        rez=3
                        return this //завершение чтения массива
                    }
                    ',' -> {
                        value = str.toString()
                        str.setLength(0)
                        rez=1
                        return this //переход к следующему элементу
                    }
                    '-' -> {
                        str.setLength(0)
                        str.append(i)
                    }
                    in '0'..'9' -> {
                        str.append(i)
                        type = type or 2
                    }
                    'n','N' ->{ type = type or 32 }
                    'f','F' ->{ type = type or 16 }
                    't','T' ->{ type = type or 8 }
//                    in 'a'..'z' -> {
//                        str.append(i)
//                    }
//                    in 'A'..'Z' -> {
//                        str.append(i+32)
//                    }
                    '.'-> {
                        str.append(i)
                        type = type or 4
                    }
                }//when
            }//while
        } catch (e: FileNotFoundException) {
            fin?.close()
            fin = null
        }
        rez=0
        return this
    }//readItem

    fun prnt(): String {
        var str = when (rez) {
            1 -> "1, "
            2 -> "2[ "
            3 -> "3] "
    //            4-> return ""
            5 -> "5{ "
            6 -> "6} "
            else -> "___ "
        }

        str += when (type) {
            0 -> "&"
            1 -> "S"
            2 -> "I"
            3 -> "["
            4 -> "@"
            6 -> "D"
            5 -> "{"
            8 -> "t"
            16 -> "f"
            32 -> "N"
            else -> "@"
        }
        return "$str `$key:$value` s${queInr.size}"
    }//prnt()

    fun prntQ(srt: String =""){
        print("\n ${queInr.size}= ")
        for (p in queInr){
            print(" `${p.key}:${p.obj.prnType()}  ")
        }
        println("+++ $srt")
    }
}//class OperationJSON