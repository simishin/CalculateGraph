package ms67i.JsonXlsx.entityJSON

import ms67i.JsonXlsx.entityJSON.CellRdJson

class SheetXlsxJson(
    var name: String ="", //наименование листа (маски) исходного
    val lstCell: ArrayList<CellRdJson> = ArrayList(), //список считанных ячеек
    val errCell: ArrayList<CellRdJson> = ArrayList() //список errCell ячеек
    ): SerializMs67i {//SheetXlsxJson
    /**
     * call^ class ReadWriteXLSXfile.readFile() [75]
     */
    constructor(_name: String) : this() { name=_name }

    override fun copy(itm: Any) {
        if ( itm !is SheetXlsxJson) return
        this.name =itm.name
        for (x in itm.lstCell) this.lstCell.add(x)
    }

    override fun prnt(bgn: String ,end: String ): String {
        val str: StringBuffer = StringBuffer("${bgn} SheetXlJn: $name [\n\t ")
        for (i in lstCell){ str.append(i.prnt()).append("\n\t ") }
        return " $str]\n $end"
    }

    override fun newObj(): SerializMs67i { return SheetXlsxJson() }

    override fun nameFild(): Array<String> {
        return arrayOf("name","lstCell")
    }

    override operator fun set(id: Int, value: String, type: Int): SerializMs67i {
        when(id) {
            0 -> {
                if (type == 1) name = value }
            1 -> return CellRdJson()
        }//when
        return this
    }//set()

    override fun set(id: Int, obj: SerializMs67i): SerializMs67i {
        when(id) {
            1 -> {
                if (obj is CellRdJson){
                    lstCell.add(obj)}
            }
        }//when
        return this
    }//set()

    //используется в class ReadWriteXLSXfile.readFile() 136
    fun set(leftCol: Int, rightCol: Int) {
//        this.leftCol = leftCol
//        this.rightCol = rightCol
    }

    override fun getJson(i: Int): String {
        when (i){
            0 -> return "\"$name\""
            1 ->  {
                var str = "["
                for (x in lstCell) {
                    str += "${x.getJson()},"
                }
                return str.dropLast(1)+"]"
            }
        }
        return "?"
    }//getJson
    override fun prnType(): String { return "-sheet-" }
}//class SheetXlsxJson