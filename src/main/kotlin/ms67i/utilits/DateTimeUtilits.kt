package ms67i.utilits
/**
 * Создан 021226 как экстракт статических методов работы с датами из class PrimUserTest
 */
import java.time.LocalDate
import java.time.temporal.ChronoUnit
/**
 * Текущая дата в формате числа дней от 1700 года (формат xlsx)
 */
fun nowData(): Int{
    return ChronoUnit.DAYS.between(
        LocalDate.of(1899, 12, 30),
        LocalDate.now()
    ).toInt()
}

/**
 * Преобразование относительной даты в абсолютную
 */
fun absolutData(data: Int=0): Int{
    val tdata=if (data< RootData) LocalDate.now()
    else LocalDate.of(1899, 12, 30)
    val today = tdata.plusDays(data.toLong())
    return ChronoUnit.DAYS.between(
        LocalDate.of(1899, 12, 30),
        today).toInt()
}
/**
 * Преобразует число в строковой вид даты с заданным разделителем и представлением месяца
 */
fun translData(data:Int, separator: Char ='-', typeMonth: Boolean=true):String{
    var year: Int
    var month: Int
    var day: Int
    val tdata=if (data<RootData) LocalDate.now()
    else LocalDate.of(1899, 12, 30)
    val today = tdata.plusDays(data.toLong())
    year = today.year
    year = if (year>=2000) year - 2000 else year
    month = today.monthValue
    day = today.dayOfMonth
    return "%02d$separator${covertMonth(month, typeMonth)}$separator%02d".format(day, year)
}//translData

fun covertMonth(month:Int, type: Boolean):String{
    if (!type) return "%02d".format(month)
    return when (month){
        1 ->"Jan"
        2 ->"Feb"
        3 ->"Mar"
        4 ->"Apr"
        5 ->"May"
        6 ->"Jun"
        7 ->"Jul"
        8 ->"Aug"
        9 ->"Sep"
        10->"Oct"
        11->"Nov"
        12->"Dec"
        else -> "xxx"
    }
}//covertMonth

/**
 * Дата хх.хх.202х соответствующая данному числу предназначена
 * для определения является число отностельной датой,
 * если оно меньше этого числа или абсолютной датой,
 * если оно больше данного числа.
 * Если оно равно этому числу, то считается , что дата не установлена.
 */
val RootData = 43000