package ms67i.utilits;

import java.io.File;
import java.net.UnknownHostException;
import java.util.Scanner;

import static java.lang.System.getProperty;

public class SystemInfo {
    
     //определяю разделитель элементов пути определенных операционной системой
    public  static final String fileSeparator= getProperty("file.separator");
    public  static final String sepr="\t";  //разделитель значений в файлах данных

    public static String javaVersion() {
        return getProperty("java.version");
    }

    public static String javafxVersion() {
        return getProperty("javafx.version");
    }
    // имя компьютера
    public static String cmpName(){
        //анализирую параметры операционной системы
        java.net.InetAddress localMachine = null;
        try { localMachine = java.net.InetAddress.getLocalHost();
        } catch (UnknownHostException e) { e.printStackTrace(); }
        return localMachine.getHostName();}

    String pfPrj=System.getProperty("user.dir");//текущая директория

//    public static void      assPrn(String s){assert prnq(s);}

    public static void prnInt(int r) {
        char[] y=new char[32];
        int j=r;
        for (int i=0; i<(4*8); i++){
            if ((j & 0x80000000) != 0)  y[i]='1';
            else  y[i]='0';
            if ((i+1)%4 ==0 )  y[i]=' ';
            j&=0x7FFFFFFF;
            j<<=1;
        }
    }//Job

    /**
     * Получение бинарного представления числа в виде строки
     * @param x число для перобразования в строку
     * @return бинарное представление Х
     */
    public static String prnBinLong(long x){
        char[] y=new char[80];
        for (int i = y.length-1; i >= 0; i--) {
            if (i==40){         y[i]='"'; continue; }
            if ((i)%10 ==0 ) {  y[i]='.'; continue; }
            if ((i)%5 ==0 ) {   y[i]='`'; continue; }
                if ((x & 1) == 0) y[i] = '0';
                else y[i] = '1';
                x >>>= 1;
        }//for
        return new String(y);
    }//prnBolLong

    public static int consolIn(String str, int min, int max){
        Scanner inp = new Scanner(System.in);
        int j=0;
        while (true){
            try {
                System.out.println(str);
                j = inp.nextInt();
            } catch (Exception ex) {
                if (inp.next().equals("q")) return min-1;
                System.out.println("error диапазон допустимых значений " +min+"-" +max+
                        " или <q>для выхода\n"+str);
            }//catch
            if (j>=min && j<=max ) return j;
        }// while
    }//consolIn

    /**
     * --- разбор списка значений командной строки ------------------------------------
     * @param args - командная строка
     * @return всегда истоно
     */
    public static boolean parsingComandStringXlsx(String[] args){//разбор командной строки
//        assert prnq("$ class BgFile parsingComandStringXlsx 115 $");
        String   flin  ="2021-01.xlsx";    //имя файла результата
        String   flout;                    //имя файла результата
        String mask ="tempPlan";
//        tinst=true;//флаг прохождения инициализации
        boolean tstAssert = false;
        assert tstAssert = true;
        if (tstAssert) { System.out.println("!!!       Assertions are enabled");
        } else { System.out.println("!!!     Assertions are disabled. set (-ea)"); }
        //--------
//        PrHelp.prntitl();//печать титула программы
        if (args.length!=0) { //аргументы есть
            for (String s:args){
//                assert prnq("~"+s);
                if(s.startsWith("-h")||s.startsWith("-H")||args.length>1){
//                    prnq("Один аргумент - имя исходного файла XLSX");
                    System.exit(0);
                }//if

                if (!s.endsWith(".xlsx")) continue; //это не файл  XLSX.
                File item = new File(s);//существует внутри цикла
                if (item.exists()){ flin = s; break;}//файл существует конец просмотра арг
            }//for args
        }
        //проверяю существование файла
        File item = new File(flin);//существует внутри цикла
        if (!item.isFile()) {
//            prnq("Файл с именем "+flin+" не найден. Выполнение программы завершено.");
            System.exit(1);
        }//if
        //создаю имя файла результата
        flout= flin.replaceFirst(".x",mask.concat(".x"));//резуль2021-01tempPlan.xlsx
        return true;
    }//parsingComandStringXlsx



}//class SystemInfo