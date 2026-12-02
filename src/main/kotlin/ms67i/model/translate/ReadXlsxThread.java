package ms67i.model.translate;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;

//import static model.ReadFileThread.*;

/**
 * Класс параллельного ввода таблицы, активизируемый из класса ReadFileThread
 * Класс построен на основе class ReadXLSX с добавлением много поточности от 310825
 * Чтение и первичная фиксация данных исходного
 * call: class ReadFileThread.startThread() 107
 * @author User
 */
public class ReadXlsxThread implements Runnable {
    private boolean isActive; //флаг для принудительной остановки процесса
    private String fileIn; //имя файла с исходными данными
//определяем активность потока
    void disable(){ isActive=false; }
//в конструкторе задаем активность потока
    ReadXlsxThread(String fileIn){
        isActive = true;
        this.fileIn=fileIn;
    }

    @Override
    public void run() { //код выполняемый в параллельном потоке
    //тестовый код
        System.out.printf("%s started... \n", Thread.currentThread().getName());
        int counter=1; // счетчик циклов
//        while(isActive){
//            System.out.println("Loop " + counter++);
//            try{
//                Thread.sleep(400);
//            }
//            catch(InterruptedException e){
//                System.out.println("Thread has been interrupted");
//            }
//        }
//        System.out.printf("%s finished... \n", Thread.currentThread().getName());
//    }//run

/*
 * call ControlProcessingData.LoadSourseDataAction() 41
 * call class App.init() 31
 * @param fileIn имя исходного файла
 * @return 
 */
//    public static int [] InputXLSXfile(String fileIn) {
//        int t[] = new int[13]; //для диагностики распознавания ячеек

        int jrow, jcol; //текущий счетчик строк и колонок
        List<Integer> witMidCol; //средняя ширина колонки
        List<Integer> countCol;  //количество данных в колонке
        int upRow;     // номер первой строки листа
        int leftCol;    // номер правой колонки листа
        int rightCol;   // номер левой колонки листа
        int dwnRow;     //максимальный номер строки листа
        String str;     //временная переменная для строки
        boolean errorCell;
        try {
            FileInputStream file = 
                    new FileInputStream(new File(fileIn));
//            CellRdJson cl;
            ReadFileThread.lstSeet.clear();//очищаю ранее считанные данные
//            for (Sheet sheet1 : new XSSFWorkbook(file)) {//Цикл по листам
//                System.out.println("78 Read "+sheet1.getSheetName());
//                ReadFileThread sh = new ReadFileThread(sheet1.getSheetName());
//                synchronized (ReadFileThread.lstSeet){
//                    ReadFileThread.lstSeet.add(sh); //добавляю лист
//                }
//                upRow = -1;
//                leftCol = -1;
//                rightCol = -1 ;
//                dwnRow =-1;
//                witMidCol   = new ArrayList<>();
//                countCol    = new ArrayList<>();
//
////                for (Row row : sheet1) { //цикл по строкам
////                    if( row == null ) continue; //пустая строка - пропускаю
////                    jrow = row.getRowNum();//номер текущей строки
////
////                    for (Cell cell : row) { //цикл по столбцам
////                        if(cell == null){ continue; }//пустая ячейка
////                        jcol = cell.getColumnIndex(); //индекс столбца
////                        errorCell=false;
////                        while (witMidCol.size() <= jcol) {
////                            witMidCol.add(0);
////                            countCol.add(0);}
////
////                        cl = new CellRd(jrow, jcol,null);
////                        str=null;
////                        switch (cell.getCellType()) {
////                            case STRING:
////                                str = cell.getStringCellValue();
////                                if (str.isEmpty()){ break;}
////                                cl.setObj(str);
////                                break;
////                            case NUMERIC:
////                            	cl.setObj((double)cell.getNumericCellValue());
////                                break;
////                            case BOOLEAN:break;
////                            case FORMULA:
////
////                                switch (cell.getCachedFormulaResultType()){
////                                    case NUMERIC:
////                                cl.setObj((double)cell.getNumericCellValue());
////                                        break;
////                                    case STRING:
////                                        str = cell.getStringCellValue();
////                                        if (str.isEmpty()){ break;}
////                                        cl.setObj(str);
////                                        break;
////                                    case ERROR:
////                                        errorCell=true; break;
////                                    case BLANK:
////                                        break;
////                                    case _NONE:
////                                        break;
////                                }
////                                break;//завершение анализа формулы
////                            case ERROR: errorCell=true; break;
////                            case _NONE: break;
////                            case BLANK: break;
////                            //обработчик
////                            default:
////                        }//switch
////
////                        if (errorCell){
////                            synchronized (ReadFileThread.lstSeet){
////                                sh.getErrCell().add(new CellRd(jrow,jcol,null));
////                            }
////                            continue;
////                        }
////                        if (cl.getObj()== null) continue;
////
////                        if (leftCol < 0 || leftCol>=jcol ) leftCol = jcol;
////                        if (rightCol <= jcol) rightCol = jcol;
////                        if (upRow < 0 ) upRow = jrow;
////                        if (dwnRow <= jrow ) dwnRow = jrow;
////                        witMidCol.set(jcol,witMidCol.get(jcol)+((str==null)?6:str.length()));
////                        countCol.set(jcol,countCol.get(jcol)+1);
////                        synchronized (ReadFileThread.lstSeet){
////                            sh.getLstCell().add(cl); //анализирую и сохраняю в списке
////                            sh.set(upRow,dwnRow,leftCol,rightCol);
////                        }
////                    }//for Cell
////                    viewCounterRow.set(jrow);
////                }//for Row//for Row//for Row//for Row
//                synchronized (ReadFileThread.lstSeet){
//                    sh.set(witMidCol,countCol);
//                }
//
//            }//for Sheet
        } catch (FileNotFoundException ex) {
            System.out.println("Файл исходных данных ERROR "
                    + "FileNotFoundException");
        } catch (IOException ex) {
            System.out.println("Файл исходных данных ERROR IOException"); }

        System.out.printf("%s finished... \n", Thread.currentThread().getName());
    }//InputXLSXfile

}//class ReadXLSX
