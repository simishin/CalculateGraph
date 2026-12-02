package ms67i.Primavera.entityStr

import ms67i.Primavera.PrmFildEnum
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

class PrimUser: PrimaItrf {//PrimUser
    var seting="DurationQtyType=QT_Hour\n" +
            "ShowAsPercentage=0\n" +
            "SmallScaleQtyType=QT_Hour\n" +
            "DateFormat=dd'-'mmm'-'yy\n" +
            "CurrencyFormat=US Dollar\n"//считанная строка из XLSX листа
    var arFrDt = IntArray(10, {0})
    var typeMonth= false//месяц в виде числа или строки
    var durTyp: DurationQtyType=DurationQtyType.QT_Hour
    var separator ='-'
//    override fun set(i: Int, obj: Any) {
//        seting=obj.toString()
////        println("PrimUser >>>> $obj")
//    }//set----------------------------------

    override fun set(e: PrmFildEnum, obj: Any) { seting=obj.toString() }

    enum class DurationQtyType{
        QT_Hour,
        QT_Week
    }
    fun isDurTyp(str: String):DurationQtyType{
        return when(str){
            "QT_Hour" -> DurationQtyType.QT_Hour
            "QT_Week" -> DurationQtyType.QT_Week
            else -> DurationQtyType.QT_Week
        }
    }

    /**
     * Проверка на инициализацию PrimUser на основании соответствующего листа
     * ИСТИНА - если инициализации не было и преобразование дат не возможно
     */
    fun isPrimUser(): Boolean{ return arFrDt.sum()<32 }

    fun formatData(): Boolean{
        if (seting.isEmpty()) return true
        //--------------------------------
        val xd=seting.indexOf(  "DurationQtyType=" )
        val xe=seting.indexOf(  "ShowAsPercentage=" )
        val xs=seting.substring((xd+16),(xe-1))
        durTyp=isDurTyp(xs)
//        println("[${xs}]")
        //--------------------------------
        val x= seting.indexOf(  "DateFormat=" )+11
        val y= seting.indexOf(  "Currency" )-1
        val s = seting.substring(x,y)
        arFrDt[0]=s.indexOf('d')
        arFrDt[1]=s.indexOf('m')
        arFrDt[2]=s.indexOf('y')
        arFrDt[3]=s.lastIndexOf('d')
        arFrDt[4]=s.lastIndexOf('m')
        arFrDt[5]=s.lastIndexOf('y')
        arFrDt[6]=s.length
        typeMonth = (arFrDt[4]-arFrDt[1])>1
//print("${arFrDt[4]} ${arFrDt[1]}  : ")
        arFrDt[1]-=2
        arFrDt[2]-=4
        arFrDt[4]-=2
        arFrDt[5]-=4
//        separator=s.subSequence(arFrDt[1],arFrDt[2]-1)[0]
        separator=s[arFrDt[1]]
        println("PrimUser: separator:$separator: Type month is String:$typeMonth" )
//        println("$s :${s.length}"); for (x in arFrDt){ print("$x  ")}; println(" S${arFrDt.sum()}")
        return false
    }
    fun translData(str: String): Int{
        if (str.isEmpty()) return 0
//        println("$str :${str.length}"); for (x in arFrDt){ print("$x  ")}; println()
        val d = str.substring(arFrDt[0],arFrDt[3]+1).toIntOrNull()?:-1
        val y = str.substring(arFrDt[2],arFrDt[5]+1).toIntOrNull()?:-1
        val m = if (!typeMonth) str.substring(arFrDt[1],arFrDt[4]+1).toIntOrNull()?:-1
        else when(str.substring(arFrDt[1],arFrDt[4]+1)){
            "Jan"   -> 1
            "Feb"   -> 2
            "Mar"   -> 3
            "Apr"   -> 4
            "May"   -> 5
            "Jun"   -> 6
            "Jul"   -> 7
            "Aug"   -> 8
            "Sep"   -> 9
            "Oct"   ->10
            "Nov"   ->11
            "Dec"   ->12
            else -> -1
        }
//        println("$str : $d  $m  $y ")
        if ((d <0) or (m<0) or (y<0 )) return -1
        var w = y
        w = if (w < 100) w + 2000 else w
        try {
            return ChronoUnit.DAYS.between(
                LocalDate.of(1899, 12, 30),
                LocalDate.of(w, m, d)
            ).toInt()
        } catch (e: Exception) { }
        return -1
    }//transl

    fun translData(data:Int):String{
        return ms67i.utilits.translData(data, separator, typeMonth)
    }//translData

    //дублирует с package ms67i.utilits public class DateTim
    val nowDataLong: Long = ZonedDateTime.now().toEpochSecond()
}//class PrimUser