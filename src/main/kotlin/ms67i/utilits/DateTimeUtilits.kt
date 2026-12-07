package ms67i.utilits
/**
 * Создан 021226 как экстракт статических методов работы с датами из class PrimUserTest
 */
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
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

private fun covertMonth(month:Int, type: Boolean):String{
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
 * Если оно равно этому числу, то считается, что дата не установлена.
 */
val RootData = 43000 //22-Sep-17

//Int: хранит целое число от -2 147 483 648 (-231) до 2 147 483 647 (231 - 1) и занимает 4 байта
//                      2147483647
const val begSecund =   1610643835L //2021-01-15T00
inline fun secondsNowInt(): Int{ return (ZonedDateTime.now().toEpochSecond()-begSecund).toInt() }
//количество секунд. Дублируется с ms67i.Primavera.entityStr class PrimUser
val nowDataLong = ZonedDateTime.now().toEpochSecond()
var formData = DateTimeFormatter.ofPattern("dd-MM-yy HH:mm (O)")

//получение даты на основе количества прошедших секунд с 1.01.1970
fun secondsToDateString(secondsSinceEpoch: Long): String {
    // 1. Из секунд делаем момент времени (Instant — всегда в UTC)
    val instant = Instant.ofEpochSecond(secondsSinceEpoch)
    // 2. Превращаем в дату/время в локальном поясе (или укажите свой ZoneId)
    val localDateTime = LocalDateTime.ofInstant(instant, ZoneId.systemDefault())
    // 3. Форматируем в строку
//    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
    val formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
    return localDateTime.format(formatter)
}
//Вариант 3: сколько секунд от эпохи Unix (1970) до заданной даты
fun epochSeconds(dateTime: LocalDateTime): Long {
    return dateTime.atZone(ZoneId.systemDefault()).toInstant().epochSecond
}

fun mainqq() {
    val moment = LocalDateTime.of(2026, 12, 6, 23, 35, 52)
    println(epochSeconds(moment)) // например: 1796679352
}

