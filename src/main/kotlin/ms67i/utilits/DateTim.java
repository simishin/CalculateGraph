package ms67i.utilits;

//import java.rmi.server.Operation;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;


public class DateTim {
    public  static final long begSecund = 1610643835L;//2021-01-15T00
    //количество секунд. Дублируется с ms67i.Primavera.entityStr class PrimUser
    public static final long nowDataLong = ZonedDateTime.now().toEpochSecond();
    //точка перехода от относительной даты к абсолютной в формате EXEL.
    // Дублируется с ms67i.Primavera.entityStr class PrimUser
    public static final int RootData = 43000;//точка перехода от относительной даты к абсолютной в формате EXEL
    static DateTimeFormatter 
            zdtfm=DateTimeFormatter.ofPattern("dd-MM-yy HH:mm (O)");
    static DateTimeFormatter dtfl=DateTimeFormatter.ofPattern("dd-MM-yy HH:mm");
    public static String currentG(){return zdtfm.format(ZonedDateTime.now());}
    public static String currentL(){return dtfl.format(ZonedDateTime.now());}
    public static boolean previous(String s){//создана ранее
        try { return ZonedDateTime.parse(s,zdtfm).isBefore(ZonedDateTime.now());
        }catch (Exception ex){ return true; }
    }//previous
    public static boolean previous(String s,String n){//создана ранее
        try {
        return ZonedDateTime.parse(s,zdtfm).isBefore(ZonedDateTime.parse(n,zdtfm));
        }catch(Exception ex){ return true; }
    }//previous
    //------------------------------------------------------------------------
    //получение даты на основе количества прошедших секунд с  1.01.1970
    public static String newDateFromSeconds(long i){
        return zdtfm.format(ZonedDateTime.ofInstant(Instant.ofEpochSecond(i),
                ZonedDateTime.now().getZone()));
    }//newDateFromSeconds
    //------------------------------------------------------------------------
    public  static String  getNowData(){return DateTim.currentG();}//текущая дата

    //----------------------------------------------------------------------
    public int cnvertd(String s){
        try {
            LocalDate ld =LocalDate.parse(s,
                    DateTimeFormatter.ofPattern("dd.MM.yy"));
            return (int) ChronoUnit.DAYS.between(LocalDate.of(1899,12,30),ld);
        } catch (Exception e){return 0;} }//cnvertd
    /**
     * Преобразование строки содержащую дату в число дней прошедших с 1900 
     * года
     * @param s строка содержащая дату, начинающуюся с префикса "от"
     * возвращает количество дней от 1990 года и строку перед датой без 
     * пробелов
     * для нормальной работы строка должна заканчиваться символом после даты 
     * @param eld массив для записи результата распознавания строки и кол.дней
     * от 1990 года
     * @return возвращает количество обнаруженных и распознанных дат
     */
//    public static int convertStringR(String s, EinStr[] eld) {
//        //System.out.println(" >"+s+"< ");
//        //Определяю количество "ОТ"
////        String[] ars=new String[5];
//        char[] ct= new char[s.length()];//временный массив для предварительной
//        //char[] ct= new char[33];//временный массив для предварительной сборки
////        int[] ari = new int[5];
//        int n=0;
//        int k=0;//количество записей
//        int d=-1;
//        int m=-1;
//        int g=-1;
//        int t=0;
//        short p=0;//номер прохода
//        char cb=32;
//        for (int j = 0; j < s.length(); j++) {
//            char c = s.charAt(j);
////            prnt("\n"+j+"\t"+p+"~\t"+(int)cb+"\t"+(int)c+"   \t"+c+"\t");
//            if ((c<32 || c==32 && cb==c)) continue; //обхожу непечатные
//            cb=c;
//            switch (p) {
//                case 0: if (c>32 && c!='/') { n=0; p=1; ct[n++]=c; }
//                    break;
//                case 1: if (c=='о'){  p=2; eld[k].s=new String(ct); }
////                case 1: if (c=='о'){  p=2; ars[k]=new String(ct); }
//                    ct[n++]=c;
//                    break;
//                case 2:  if (c=='т')  p=3; break;
//                case 3:  if (c>='0' && c<='9'){ t=(c-'0'); p=4;} break;
//                case 4:  if (c>='0' && c<='9'){ t=(c-'0')+t*10;}
//                else { d=t; p=5;}
//                    break;
//                case 5:  if (c>='0' && c<='9'){ t=(c-'0'); p=6;} break;
//                case 6:  if (c>='0' && c<='9'){ t=(c-'0')+t*10;}
//                else { m=t; p=7;}
//                    break;
//                case 7:  if (c>='0' && c<='9'){ t=(c-'0'); p=8;} break;
//                case 8:  if (c>='0' && c<='9'){ t=(c-'0')+t*10;}
//                            else { p=0;
//                                g=t<100 ? t+2000 : t;
//                                eld[k++].i= (int) ChronoUnit.DAYS.between(
////                                ari[k++]= (int) ChronoUnit.DAYS.between(
//                                LocalDate.of(1899, 12, 30),
//                                LocalDate.of(g, m, d));
//                                
//                            }
//                    //ari[k++]= g+m*10000+d*1000000; }
//                    break;
//                default: System.out.println("Error while");
//            }//switch
//            if (k>eld.length) { System.out.println("Error array is less "); 
//                break; }//превышение размера буфера
////            prnq("~");
//        }//цикл по строке
//        return k;
//    }//convertString---------------------------------------------------------

    /**
     * Определения присутствия цифр в строке
     * @param s исходная стока
     * @return наличие цифр
     */
    public static boolean isNumbr(String s){
        for (int j = 0; j < s.length(); j++) {
            char c = s.charAt(j);
            if (c>='0' && c<='9') return true;
        }//for
        return false;
    }//testNumbr
/**
 * Преобразование количества дней электронной таблицы в строковую дату
 * @param day количество дней от 30.12.1899
 * @return строка даты день, месяц, год через точку
 * @author mishin 100924 
 */
    public static String toStrDate(int day){
        LocalDate q = LocalDate.of(1899, 12, 30).plusDays(day);
        return ""+q.getDayOfMonth()+"."+q.getMonthValue()+"."
                +q.getYear();
    }//toStrDate
    /**
     * Количество дней с 30.12.1899 до сегодняшнего дня (формат XLS)
     * @return 
     */
    public static int curentDay(){        
        LocalDate date2 = LocalDate.now();
        LocalDate date1 = LocalDate.of(1899, 12, 30);
        long daysBetween = ChronoUnit.DAYS.between(date1, date2)-1;
//        System.out.println("@@@@ "+daysBetween);
        return (int)daysBetween;
    }
    
/**
 * Интерфейс для лямбды определяемой и используемой в методе dataFrStr
 */
    interface OperCalc{ int z(int u, int v, int w);}
/**
 * Метод преобразования строки с датами в целочисленный массив количества дней
 * прошедших с  30.12.1899, что соответствует миксософт ЕХСЕЛ преобразованию.
 * @param str строка содержащая до двух дат, остальные игнорируются.
 * @return целочисленный массив из двух элементов с кол-вом дней от 30.12.1899
 */
    public static int[] dataFrStr(String str){
        if(str==null) return null;
        if(str.isEmpty())return null;
        int[] rez = new int[2];
        int i=0, j = 0;
        char c;
        int d=-1;
        int m=-1;
        int g=-1;
        

        OperCalc wr;
        wr = (u,v,w) -> {
            w=w<100 ? w+2000 : w;
            int z =0;
            try {
                z = (int) ChronoUnit.DAYS.between( LocalDate.of(1899, 12, 30),
                                    LocalDate.of(w, v, u));
            } catch (Exception e) {   }
            return z;
        };

        int p=0;//номер прохода
        while (i< str.length()){
            c = str.charAt(i++);
            if(c>='0' && c<='9') switch(p){
                case 0: d=c-'0'; break;
                case 1: d= d*10 +(c-'0'); break;
                case 3: m=c-'0'; break;
                case 4: m= m*10 +(c-'0'); break;
                case 6: g=c-'0'; break;
                case 7:
                case 8: 
                case 9:  g= g*10 +(c-'0'); break;
                default: p=-1;
            } else switch(p){
                case 2:
                case 5:  if(c !='.' && c !='/') p=-1;  break;
                case 8:  p=9;break;
                default: p=-1;
            }//switch
            p++;
            if(p==10){
                p = wr.z(d,m,g);
                if(p>0)rez[j++] = p;
                if( j>1 )return rez;
                p=0;
            }
        }//while
        if(p==8) rez[j] = wr.z(d,m,g);
        if(rez[0] <1 ) return null;
        return rez;
    }//dataFrStr
}//class DateTim
