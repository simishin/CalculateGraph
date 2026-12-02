package ms67i.utilits

var isLoggerMS67i: Boolean=true
fun LoggerEnable(){isLoggerMS67i=true}
fun LoggerDisable(){isLoggerMS67i=false}
fun prne(s: String?): Boolean {
    System.err.println(s)
    return true
}
fun prnLog(s: String?): Boolean {
    if (!isLoggerMS67i) return false
    print(s)
    return true
}