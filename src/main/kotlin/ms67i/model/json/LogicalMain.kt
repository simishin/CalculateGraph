package ms67i.model

import ms67i.model.ParsingCommandString.fileInp
import ms67i.model.ParsingCommandString.isFullLog
import ms67i.model.ParsingCommandString.isHelp
import ms67i.model.ParsingCommandString.isJsonToXlsx
import ms67i.model.ParsingCommandString.isLogFile
import ms67i.model.ParsingCommandString.isRUpdate
import ms67i.model.ParsingCommandString.parsingCommandString
import ms67i.model.ParsingCommandString.printGet
import ms67i.utilits.LoggerMs67i

/**
 * Создана 13062026 как основная логика программы
 * Вызывается из fun main()
 */
fun mainLogic(args: Array<String>){
    val  rez = parsingCommandString(args)
    LoggerMs67i.initLogger(if(isLogFile(rez)) fileInp else "",
        isFullLog(rez))
    LoggerMs67i.logger("$rez ::"+printGet( rez))
    when{
        (rez<0)->{ println(printGet(rez)); return }
        (isHelp(rez)) ->{return}

        (isRUpdate(rez))->{//update
//            println("-----update----")
//            val inTabl = ReadWriteXLSXfile()
//            val arr:ArrayList<SerializMs67i> = inTabl.lstSheet as ArrayList<SerializMs67i>
//            arr.add(SheetXlsxJson())
//            OperationJSON.readArrObjectR(fileAdd,arr)
//            val q = CRUdXlsxFile()
//            q.update(fileInp, fileOut, arr as List<SheetXlsxJson?>,taskUpdate(rez))
        }//update

        (isJsonToXlsx(rez))->{//json=>xlsx
//            val inTabl = ReadWriteXLSXfile()
//            val arr:ArrayList<SerializMs67i> = inTabl.lstSheet as ArrayList<SerializMs67i>
//            arr.add(SheetXlsxJson())
//            OperationJSON.readArrObjectR(OperationsFile.fileInp,arr)
//            inTabl.writeFile(fileOut, arr as List<SheetXlsxJson?>?)
//        }//json=>xlsx

//        else -> {//xlsx=>json
//            println("-----xlsx=>json----")
//            val inTabl = ReadWriteXLSXfile()
//            inTabl.readFile(fileInp)
//            if ( ! inTabl.isCorrect) LoggerMs67i.logAlw("Есть сбой в прочитанном файле")
//            val arJson = inTabl.lstSheet
//            OperationJSON.writeJson(fileOut, arJson)
        }//else
    }//when
    LoggerMs67i.closeLogger()
}//mainLogic()