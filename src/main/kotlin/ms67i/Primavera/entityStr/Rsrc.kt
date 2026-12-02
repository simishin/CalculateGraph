package ms67i.Primavera.entityStr

import ms67i.Primavera.PrmFildEnum

data class Rsrc(
    val id:         Int,     //внутренний идентификатор
    var idName:     String="",  //70 Resource ID
    var actFlag: Boolean=false,  //71 (*)Active
    var title:      String="",  //72 Resource Name
    var type:       String="",  //73 (*)Resource Type
    var unitMeas:   Double=0.0, //74 Unit of Measure
    var role:       String="", //75 (*)Role ID
    var unitTime:   Double=0.0, //76 Default Units / Time(h/h)
):PrimaItrf{
    override fun prn(bgn: String, end: String): String {
        return "$bgn $id  \t$idName  \t$title  \t$type \t$actFlag  $end"
    }
//    override fun set(i: Int, obj: Any) {
//        when (i) {
//            70-> idName = obj as String
//            71-> actFlag  = (obj as String).endsWith('Y')
//            72-> title = obj as String
//            73-> type  = obj as String
//            74-> unitMeas =(obj as String).toDoubleOrNull()?:0.0
//            75-> role =obj as String
//            76-> unitTime =(obj as String).toDoubleOrNull()?:0.0
//            else -> {}
//        }
//    }//set
    override fun set(e: PrmFildEnum, obj: Any) {
        when (e) {
            PrmFildEnum.rsrc_short_name -> idName = e.getStr(obj)
            PrmFildEnum.active_flag     -> actFlag  = e.getBool(obj)
            PrmFildEnum.rsrc_name       -> title = e.getStr(obj)
            PrmFildEnum.rsrc_type       -> type  = e.getStr(obj)
            PrmFildEnum.unit_id         -> unitMeas =e.getDubl(obj)
            PrmFildEnum.role_id         -> role =e.getStr(obj)
            PrmFildEnum.def_qty_per_hr  -> unitTime =e.getDubl(obj)
            else -> {}
        }//when
    }//set
}//class Rsrc
