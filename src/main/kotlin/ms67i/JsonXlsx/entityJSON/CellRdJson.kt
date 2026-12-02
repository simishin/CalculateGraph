package ms67i.JsonXlsx.entityJSON

/**
 * copy 070426 from /home/CONSTELLATION.LOCAL/mishin/prodject/RearWriteXLSXfile
 * Элемент считанной ячейки исходного документа.
 * Используется для ввода / вывода данных
 * @author mishin
 */
class CellRdJson @JvmOverloads constructor(//номер строки
    private var iRow: Int = -1, //номер колонки
    private var iCol: Int = -1,
    obj: Any = Unit
): SerializMs67i { //CellRd
    var obj: Any //считанный объект
        private set
    //------------------------
    init {
        this.iCol = iCol
        this.obj = obj
    }

    override fun toString(): String { return this.obj.toString() }
    fun isObj(): Boolean {return this.obj is Unit}
    fun setObj(x: Double) { this.obj = x }
    fun setObj(x: Int) { this.obj = x }
    fun setObj(x: String): String { this.obj = x; return x }
    fun setObj(x: Boolean) { this.obj = x }
    fun setIRow(iRow: Int) { this.iRow = iRow }
    fun setICol(iCol: Int) { this.iCol = iCol }
    fun getiCol(): Int { return iCol }
    fun getiRow(): Int { return iRow }

    override fun copy(itm: Any) {
        if ( itm !is CellRdJson) return
        this.iRow = itm.iRow
        this.iCol = itm.iCol
        when (itm) {
            is Int -> {
                this.obj = itm.obj as Int
            }
            is Double -> {
                this.obj = itm.obj as Double
            }
            is Boolean -> this.obj = itm.obj as Boolean

            is Unit -> this.obj = Unit
            else -> {
                this.obj = itm.obj.toString()
            }

        }//when
    }//copy

    override fun prnt(bgn: String, end: String): String {
        return "$bgn CellRdJson: $iRow/$iCol:${typtName(obj)} $obj  $end"
    }

    fun typtName(obj: Any): String{
        return when(obj){
            is Int -> "i"
            is Double ->"D"
            is Boolean ->"b"
            is String ->"`"
            else -> "^"
        }
    }

    override fun newObj(): SerializMs67i { return CellRdJson() }

    override fun nameFild(): Array<String> { return arrayOf("iRow","iCol","obj") }
    override fun set(id: Int, value: String, type: Int): SerializMs67i {
        when (id) {
            0 -> {
                if (type == 2) iRow = value.toInt()
            }
            1 -> {
                if (type == 2) iCol = value.toInt()
            }
            else -> obj = when(type){
                    1-> value
                    2-> value.toInt()
                    6-> value.toDouble()
                    8-> true
                    16->false
                    32->Unit
                    else -> { "@$type"}
                }
        }//when
        return this
    }//set()

    override fun getJson(i: Int): String {
        when (i){
            0 -> return "$iRow"
            1 -> return "$iCol"
            2 -> return when (obj){
                    is String -> "\"$obj\""
                    is Unit -> "null"
                    else -> "$obj"
            }
        }
        return "?"
    }//get

    override fun set(id: Int, obj: SerializMs67i): SerializMs67i {
        TODO("Not yet implemented")
    }

    override fun prnType(): String { return "--cell-" }

    /*
    -0 	 _NONE
    -1 	 NUMERIC
    -2 	 STRING
    -3 	 FORMULA
    -4 	 BLANK
    -5 	 BOOLEAN
    -6 	 ERROR
    возвращает ИСТИНА, если типы совпали
     */
    fun equalsType(type: Int): Boolean{
        when(obj){
            is Int -> return type == 1
            is String -> return type == 2
            is Boolean -> return type == 5
            is Long -> return type == 1
            is Double -> return type == 1
            is Float -> return type == 1
            is Char -> return type == 2
            else -> return false
        }
    }//equalsType()
    fun numeric(): Double?{
        if (obj is Double) return (obj as Double)
        if (obj is Int) return (obj as Int).toDouble()
        val s: String = obj as String
        try {
            return s.toDouble()
        } catch (e: NumberFormatException) {return null}
    }//numeric()

    fun booleanz(): Boolean?{
        if (obj is  Boolean) return obj as Boolean?
        if (obj !is Int) return null
        if (obj== 0 ) return false
        else if (obj == 1) return true
        return null
    }//boolean()
}//class CellRdJson