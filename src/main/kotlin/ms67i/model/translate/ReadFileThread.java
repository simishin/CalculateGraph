package ms67i.model.translate;

//import entity.original.CellRd;
//import entityApp.RtElm;
//import views.ViewReadFileThread;


import ms67i.entity.translate.RtElm;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
/**
 * Класс пакетной обработки чтения файла исходных данных.
 * Вызывает class ReadXlsxThread implements Runnable, с единственным методом
 * Основной статический метод: startThread(String fileIn) с именем исходного файла
 * Результат помещается в static public List<ReadFileThread> lstSeet
 * сделан в замен class ReadXLSX чтения исходного файла в одном потоке.
 * @author mishin@CONSTELLATION.LOCAL
 */
public class ReadFileThread {
    static public List<ReadFileThread> lstSeet  = new ArrayList<>();
    private static String fileName;
    public static AtomicInteger viewCounterRow = new AtomicInteger(0);

    private final String 	name;	//наименование листа (маски) исходного
    private int upRow;     // номер первой строки где найдено
    private int leftCol;    // номер правой колонки
    private int rightCol;   // номер левой колонки
    private int dwnRow;     //максимальный номер строки
    public List<CellRd> lstCell; //список считанных ячеек
    private final List<CellRd> errCell; //список аварийных ячеек
    private List<Integer> witMidCol;    //средняя ширина колонки
    private List<Integer> countCol;    //количество данных в колонке


    public ReadFileThread(String sheetName) {
        this.name = sheetName;
        this.upRow = -1;
        this.leftCol = -1;
        this.rightCol = -1 ;
        this.dwnRow =-1;
        this.lstCell = new ArrayList<>();
        this.errCell = new ArrayList<>();
        this.witMidCol = new ArrayList<>();
        this.countCol = new ArrayList<>();
    }
    public int lstColsize(){
        return countCol.size();
    }
    public String descript(){
        return "Лист:<<"+name+">> прочитано "+upRow+" строк и "+leftCol+" колонок";
    }

    public static String getFileName() {return fileName;}

    public void set(int upRow, int dwnRow, int leftCol, int rightCol){
        this.upRow = upRow;
        this.leftCol = leftCol;
        this.rightCol = rightCol;
        this.dwnRow = dwnRow;
    }
    public void set(List<Integer> witMidCol, List<Integer> countCol){
        this.witMidCol = witMidCol;
        this.countCol = countCol;
    }
    public static String diagError(){
        String str = "";
        for (ReadFileThread q : lstSeet){
            if( q.errCell.isEmpty()) continue;
            str.concat(q.name+":"+q.errCell.size()+"   ");
        }
        return str;
    }

    public String diagnostic(int i){
        return countCol.get(i).toString();
    }
    public static boolean isLoader(int t[]){
        return isLoader();
    }
    public static boolean isLoader(){
        if( lstSeet == null ) return false;
        if( lstSeet.isEmpty() ) return false;
        if (lstSeet.get(0).countCol.isEmpty()) return false;
        return true;
    }
    public static boolean isСorrect(int t[]){
        return isСorrect();
    }
    public static boolean isСorrect(){
        for (ReadFileThread q : lstSeet){
            if (q.errCell.isEmpty()) continue;
            return false;
        }
        return true;
    }

    public int widthCol(int i){
        int getMiddle = witMidCol.get(i)/(countCol.get(i)+2);
        int delt =7; //константа для расчета ширины столбца в окне
        if ( getMiddle > 48 ) return delt*52;
        else return (delt*(getMiddle+3));
    }
    /**
     * call ViewInputInf.drawInput() 72
     */
    public List<CellRd> getLstCell() {  return lstCell; }
    public List<CellRd> getErrCell() {  return errCell; }
    public int getUpRow() {return upRow;}
    public int getDwnRow() {return dwnRow;}
    public int getRightCol() {return rightCol;}
    public int getLeftCol() {return leftCol;}
    public String getName() {return name;}

    /**
     * Запускает поток чтения файла и поток визуализации процесса чтения
     * call: class ControlProcessingData.loadInputInf() 62
     * @param fileIn
     */
    public static void startThread(String fileIn){
        System.out.println("Main thread started...startThread()");
        fileName =fileIn;
        viewCounterRow.lazySet(0);//атомарный счетчик межпоточного обмена
        ReadXlsxThread th = new ReadXlsxThread(fileIn);
        Thread thread = new Thread(th,"ReadXLSL");
        thread.start();

        //запуск визуализатора
//        ViewReadFileThread vth =new ViewReadFileThread(thread);
//        new Thread(vth,"ViewReadXLSX").start();
        try{
            Thread.sleep(1100);
//            th.disable();//принудительная остановка потока
            thread.join(); //обязательно иначе тормозит все потоки в консольном режиме
        }
        catch(InterruptedException e){
            System.out.println("Thread has been interrupted");
        }
//        printStatist();
//        System.out.println("Main thread finished...startThread()");
    }//startThread
    
    public static void startTest(){
        String fileIn =  RtElm.ini.maketTh().getFileIn();
        ReadXlsxThread th = new ReadXlsxThread(fileIn);
        Thread thread = new Thread(th,"ReadXLSL");
        thread.start();
        try { thread.join();} catch (InterruptedException e) {throw new RuntimeException(e);}

    }//startTest

    public static void printStatist(){
        System.out.println("ReadFileThread.printStatist--------->>>>");
        if( lstSeet.isEmpty() ) { System.out.println(" список считанных листов ПУСТ!"); return; }
        for (ReadFileThread readXLSX : lstSeet) {
            readXLSX.printTitul();
            readXLSX.printCol();
        }//for
        System.out.println("ReadFileThread.printStatist---------====");
    }//printStatist
    public  void printTitul(){
        System.out.println("name <<"+this.name+">>");
        System.out.println("\tRow "+this.upRow+"`~`" + this.dwnRow+"  Col "
                +this.leftCol+"~" +this.rightCol);
        System.out.println("\tCount char: "+this.lstCell.size()+"  col "+this.countCol.size());
        System.out.println("Error Cell " + this.errCell.size());
    }//print
    public  void printCol(){
        for (int i = 0, colSize = countCol.size(); i < colSize; i++) {
            System.out.print(i+":" + countCol.get(i)+"~"+ witMidCol.get(i)+"   ");
        }
        System.out.println("*");
    }
}//ReadFileThread
