package ms67i.dao_entity

import java.io.IOException
import java.sql.SQLException

/**
 * Создан 111226 как единая система вывода диагностических
 * сообщений при работе с базой данных
 */
enum class ErrorPrnt {
    NORMAL{ //0
        override fun prn(x: Any, s: String): Int{
            println("normal:(${x}) $s");
            return 0; }},
    ERRORQ{ //1
        override fun prn(x: Any, s: String): Int{
        println("ERROR:(${x}) $s");
        return -ordinal; }},
    EXCEPTOIN{  //2
        override fun prn(x: Any, s: String): Int{
        println("Connection failed...$s \n $x");
        return -ordinal; }},
    IO_EXSEPTION{   //3
        override fun prn(x: Any, s: String): Int{
        println("failed:(${(x as IOException).printStackTrace()})<$s>\"\n $x");
        return -ordinal; }},
    SQL_EXSEPTION{  //4
        override fun prn(x: Any, s: String): Int{
        println("SQL failed:$s \n${(x as SQLException).getSQLState()}");
        return -ordinal; }},
    CONNECT_CLOSE{  //5
        override fun prn(x: Any, s: String): Int{
        println("Connect is CLOSE:(${x}) $s");
        return -ordinal; }},
    SQL_ISEMPTY{    //6
        override fun prn(x: Any, s: String): Int{
        println("SQL isEmpty:(${x}) $s");
        return -ordinal; }},
    TABL_NAME_ISEMPTY{//7
        override fun prn(x: Any, s: String): Int{
        println("Table name isEmpty:(${x}) $s");
        return -ordinal; }},
    TABLE_NOT_FOUND{    //8
        override fun prn(x: Any, s: String): Int{
        println("Table not found:(${x}) $s");
        return -ordinal; }},
    STRUCTURE_TABLE_ERROR{//9
        override fun prn(x: Any, s: String): Int{
        println("Structure table is error:(${x}) $s");
        return -ordinal; }},
    SQL_WHEN_ISNOT{ //10
        override fun prn(x: Any, s: String): Int{
        println("When in SQL ISNOT:(${x}) $s");
        return -ordinal; }},
    LIST_IS_EMPTY{//11
        override fun prn(x: Any, s: String): Int{
        println("List isEmpty:(${x}) $s");
        return -ordinal; }},
    NO_FREE_IDENTIFIER{//12
    override fun prn(x: Any, s: String): Int{
        println("no free identifier:(${x}) $s");
        return -ordinal; }},
    NAME_IS_EMPTY{//13
    override fun prn(x: Any, s: String): Int{
        println("Name isEmpty:(${x}) $s");
        return -ordinal; }},
    BEYOND_THE_RANGE{//14 //выход за диапазон значений
    override fun prn(x: Any, s: String): Int{
        println("Beyond the range:(${x}) $s");
        return -ordinal; }};
    abstract fun prn(x: Any ="", s: String=""): Int
    fun cod(): Int{ return -ordinal}
}