package ms67i.JsonXlsx.entityJSON

import ms67i.JsonXlsx.entityJSON.CellRdJson

class TestClaccJSON(
    var name:   String,
    var studio: String,
    val lst:    ArrayList<Int>,
    var cell: CellRdJson,
    var rating: Double
): SerializMs67i {//class TestClaccJSON
    //class TestClaccJSON
    constructor():this("","", ArrayList(), CellRdJson(),0.0)
    /**
     * Create object in class OperationJSON fun readArrObject
     */
    override fun newObj(): SerializMs67i { return TestClaccJSON() }
    override fun nameFild(): Array<String> {
        return arrayOf("name","studio","rating","lst","cell")
    }
    /**
     * Set field object in class OperationJSON fun readArrObject
     * return True if save field
     */
    override fun set(id: Int, value: String, type: Int): SerializMs67i {
//        println("\ttstCl: $id  $type")
        when(id){
            0 -> {
                if (type == 1) name = value
            }
            1 -> {
                if (type == 1) studio = value
            }
            2 -> {
                if (type == 6) rating = value.toDouble()
            }
            3 -> {
                if (type == 2) lst.add(value.toInt())
            }
            4 -> {
                if (type == 5) return this.cell
            }
        }//when
        return this
    }//set(()

    override fun set(id: Int, obj: SerializMs67i): SerializMs67i {
        when(id) {
            4 -> {
                if (obj is CellRdJson){
                    println("\t+= "+obj.prnt())
//                    lstCell.add(obj)
                }
            }
        }//when
        return this
    }//set()

    override fun prnType(): String { return "-test-" }

    override fun copy(itm: Any){
        if ( itm !is TestClaccJSON) return
        this.name =itm.name
        this.studio=itm.studio
        this.rating=itm.rating
        for (x in itm.lst) this.lst.add(x)
        cell = CellRdJson()
        cell.copy(itm.cell)
    }//copy()

    override fun prnt(bgn: String, end: String): String {
        return "$bgn >$name< >$studio< $rating "+
                prnLst()+"["+cell.prnt()+"] $end"
    }

    fun prnLst(): String{
        val str: StringBuffer = StringBuffer("")
        for (i in lst){ str.append(i).append(" ") }
        return "{ "+str.toString()+"}"
    }

    companion object{

    }// companion
}//class TestClaccJSON