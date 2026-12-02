package ms67i.entity.translate;
//import javafx.collections.ObservableList;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
//import javafx.beans.property.BooleanProperty;
//import javafx.beans.property.IntegerProperty;
//import javafx.beans.property.SimpleBooleanProperty;
//import javafx.beans.property.SimpleIntegerProperty;
//import javafx.collections.ObservableList;
/**
* Класс описания работы с колонками
* четвертый сериализуемый класс, class RtElm -> class EmMaket -> class EmSheet -> class EnCol
 * Копируется в class PropertyColumn для визуализации и корректировки
 * type: 1 - строка, 4-ккс, 8-дата, 16-целое число, 32- число, 
 * 64-несколько ккс, 128-несколькодат, 256- короткая строка (до 13)
 * -строка с отступом - до 7 строк в столбце
 
*/
public class EnCol implements Cloneable{
    private String  titul;      //шапка колонки результата
    private String  serch;      //маска для автоопределения колонки по шапке
    private int     numbSrs;    //номер с 0 колонки исходной таблицы
    private int     numbRes;    //номер колонки таблицы результата (-1 не записывается)
    private int     type;       //тип данных в исходной таблицы и способ их обработки
    private int     numbNorm;   //номер колонки результата с нормализованными данными
                                //количество строковых данных
    private int     translete;  //номер таблицы подстановок для результирующей таблицы
                                //количество числовых данных
    private boolean change;     //колонка может содержать номер версии документа
    private boolean isTrans;
    private List<Transl> trans; //таблица подстановок
    
    public int incrNumbNorm(){ return numbNorm++; }//количество строковых данных
    public int incrTranclete(){ return translete++; }//количество числовых данных
    public int incrNumbRes(){ return numbRes++; }//количество коротких строк - дат
    public void clearInt(){ numbNorm=0; numbRes=0; translete=0;}
	
    @Override
    public EnCol clone(){
        try {
            EnCol obj = (EnCol) super.clone();
            obj.trans =  new ArrayList<>();
            for (Transl x : trans) { obj.trans.add((Transl) x.clone()); }
            return obj;
        } catch (CloneNotSupportedException ex) { return null; }
    }//clone
    public EnCol() {
        this(null,null,-1,-1,-1,-1,-1,
                false,false,new ArrayList<Transl>()); }
    @Deprecated
    public EnCol(String[] str) {
        this(null,null,-1,-1,-1,-1,-1,
                false,false,new ArrayList<Transl>()); 
    }

    public EnCol(String titul, String serch, int numbSrs, int numbRes, 
            int type, int numbNorm, int translete, boolean change, 
            boolean isTrans, List<Transl> trans) {
        this.titul = titul;
        this.serch = serch;
        this.numbSrs = numbSrs;
        this.numbRes = numbRes;
        this.type = type;
        this.numbNorm = numbNorm;
        this.translete = translete;
        this.change = change;
        this.isTrans = isTrans;
        this.trans = (trans==null) ? new ArrayList<Transl>(): trans;
        
        //trans.add(new Transl("as","ux"));
    }
    public void setIni(String[] str){
        if(str.length < 1) return;
        this.titul = str[0];
        this.serch = str[0]+"_Serch";
        for (int i = 1; i < str.length; i++) {
            Transl q = new Transl(str[i] + "_key", str[i] + "_val");
            this.trans.add(q);
        }
        
    }
    
//    public IntegerProperty numbSrsProperty() {
//        return new SimpleIntegerProperty(numbSrs); }
//    public IntegerProperty numbResProperty() {
//        return new SimpleIntegerProperty(numbRes); }
//    public IntegerProperty numbNormProperty() {
//        return new SimpleIntegerProperty(numbNorm); }
//    public IntegerProperty transleteProperty() {
//        return new SimpleIntegerProperty(translete); }
//    public BooleanProperty changeProperty(){
//        return new SimpleBooleanProperty(change); }
//    public BooleanProperty isTransProperty(){
//        return new SimpleBooleanProperty(isTrans); }
    
//    public static void print(ObservableList items) {
//        System.out.println("EnCol.print ");
//        for (Object item : items) {
//            EnCol j = (EnCol) item;
//            System.out.println(" Имя в шапке:"+j.titul+" Маска по шапке:"+j.serch+" s:"+j.numbSrs+" r:"
//                    +j.numbRes+" n:"+j.numbNorm+" t:"+j.type+" c:"+j.change+
//                    " x:"+j.isTrans);
//        }
//    }//

    public void print(){ print("");}
    public void print(String x){
        System.out.println(x+" \t"+numbSrs+"->  \t"+numbRes+","+numbNorm+" @"+type+" <"+serch+"> \t:"+titul);
                
//                " Имя:"+titul+" Маска:"+serch+" колонка:"+numbSrs+"->"+numbRes+","+numbNorm
//                    +"\n\t"+x+" Тип:"+type+" Версия:"+change+
//                    " ККС:"+isTrans+" Кол-во подстановок:"+trans.size());
        for (Transl tran : trans) { tran.print("--->");}
    }    
    public String   getTitul() { return titul; }
    public void     setTitul(String titul) { this.titul = titul; }
    public String   getSerch() { return serch; }
    public void     setSerch(String serch) { this.serch = serch; }
    public int      getNumbSrs() { return numbSrs; }
    public void     setNumbSrs(int numbSrs) { this.numbSrs = numbSrs; }
    public int      getNumbRes() { return numbRes; }
    public void     setNumbRes(int numbRes) { this.numbRes = numbRes; }
    public int      getType() { return type; }
    public void     setType(int type) {  this.type = type;  }
    public int      getNumbNorm() { return numbNorm; }
    public void     setNumbNorm(int numbNorm) { this.numbNorm = numbNorm;  }
    public int      getTranslete() {  return translete;  }
    public void     setTranslete(int translete) { this.translete = translete;  }
    public boolean  isChange() {  return change; }
    public void     setChange(boolean change) { this.change = change; }
    public boolean  isIsTrans() {  return isTrans; }
    public void     setIsTrans(boolean isTrans) {  this.isTrans = isTrans; }
    public List<Transl> getTrans() {  return this.trans;  }
    public void     setTrans(List<Transl> trans){this.trans = trans;}

    @Override
    public boolean equals(Object obj) {
        if (this == obj) { return true;}
        if (obj == null) { return false;}
        if (getClass() != obj.getClass()) { return false;}
        final EnCol other = (EnCol) obj;
        if (this.numbSrs != other.numbSrs) { return false; }
        if (this.numbRes != other.numbRes) { return false; }
        if (this.type != other.type) { return false; }
        if (this.numbNorm != other.numbNorm) { return false; }
        if (this.translete != other.translete) { return false; }
        if (this.change != other.change) { return false; }
        if (this.isTrans != other.isTrans) { return false; }
        if (!Objects.equals(this.titul, other.titul)) { return false; }
        if (!Objects.equals(this.serch, other.serch)) { return false; }
        if(this.trans.size() != other.getTrans().size()) return false;
        boolean b;
        for (Transl tran : this.trans) {
            b=true;
            for (Transl tran1 : other.getTrans()) {
                if( tran.equals(tran1)) {b = false; break; }
            }
            if( b ) return false;
        }
        return true;
    }
    
    public void incTinyStr(){
        int x = (this.type & 3)+1;
        this.type = this.type | (this.type & 0xFFFFFFFC+((x>3) ? 3: x));
    }
    public void incSmallStr(){
        int x = (this.type & 12 )+1;
        this.type = this.type | (this.type & 0xFFFFFFF3 +((x>3) ? 3: x));
    }        
    public void incMidStr(){
        int x = (this.type & ( ~0xFFFFFFCF))+1;
        this.type = this.type | (this.type & 0xFFFFFFCF+((x>3) ? 3: x));
    }
    public void incBigStr(){
        int x = (this.type & ~0xFFFFFF3F)+1;
        this.type = this.type | (this.type & 0xFFFFFF3F+((x>3) ? 3: x));
    }
    public void incKKC(){
        int x = (this.type & ~0xFFFFFCFF)+1;
        this.type = this.type | (this.type & 0xFFFFFCFF+((x>3) ? 3: x));
    }
    public void incDate(){
        int x = (this.type & ~0xFFFFF3FF)+1;
        this.type = this.type | (this.type & 0xFFFFF3FF+((x>3) ? 3: x));
    }
    public void incDates(){
        int x = (this.type & ~0xFFFFCFFF)+1;
        this.type = this.type | (this.type & 0xFFFFCFFF+((x>3) ? 3: x));
    }
    public void incInt(){
        int x = (this.type & ~0xFFFF3FFF)+1;
        this.type = this.type | (this.type & 0xFFFF3FFF+((x>3) ? 3: x));
    }
    public void incDouble(){
        int x = (this.type & ~0xFFFCFFFF)+1;
        this.type = this.type | (this.type & 0xFFFCFFFF+((x>3) ? 3: x));
    }
    public void incOfset1(){
        int x = (this.type & ~0xFFF3FFFF)+1;
        this.type = this.type | (this.type & 0xFFF3FFFF+((x>3) ? 3: x));
    }
    public void incOfset2(){
        int x = (this.type & ~0xFFCFFFFF)+1;
        this.type = this.type | (this.type & 0xFFCFFFFF+((x>3) ? 3: x));
    }
    public void incOfset3(){
        int x = (this.type & ~0xFF3FFFFF)+1;
        this.type = this.type | (this.type & 0xFF3FFFFF+((x>3) ? 3: x));
    }
    public void incOfset4(){
        int x = (this.type & ~0xFCFFFFFF)+1;
        this.type = this.type | (this.type & 0xFCFFFFFF+((x>3) ? 3: x));
    }
    public void incOfset5(){
        int x = (this.type & ~0xF3FFFFFF)+1;
        this.type = this.type | (this.type & 0xF3FFFFFF+((x>3) ? 3: x));
    }
    public void incOfset6(){
        int x = (this.type & ~0xCFFFFFFF)+1;
        this.type = this.type | (this.type & 0xCFFFFFFF+((x>3) ? 3: x));
    }
    public void incLong(){
        this.type = this.type | ~0xBFFFFFFF;
    }
    public int isLong(){ return (this.type & ~0xBFFFFFFF)>0 ? 1:0; }
    
    public int isTinyStr(){ return this.type & 3; }
    public int isSmallStr(){ return (this.type & 12 )>>2;}
    public int isMidStr(){ return (this.type & ~0xFFFFFFCF )>>4;}
        
    public int isBigStr(){ return (this.type & ~0xFFFFFF3F )>>6;}
        
    public int isKKC(){ return (this.type & ~0xFFFFFCFF )>> 8;}
        
    public int isDate(){ return (this.type & ~0xFFFFF3FF )>> 10;}
        
    public int isDates(){ return (this.type & ~0xFFFFCFFF )>> 12;}
        
    public int isInt(){ return (this.type & ~0xFFFF3FFF )>> 14;}
        
    public int isDouble(){ return (this.type & ~0xFFFCFFFF )>> 16;}
        
    public int isOfset1(){ return (this.type & ~0xFFF3FFFF )>> 18;}
        
    public int isOfset2(){ return (this.type & ~0xFFCFFFFF )>> 20;}
        
    public int isOfset3(){ return (this.type & ~0xFF3FFFFF )>> 22;}
        
    public int isOfset4(){ return (this.type & ~0xFCFFFFFF )>> 24;}
        
    public int isOfset5(){ return (this.type & ~0xF3FFFFFF )>> 26;}
        
    public int isOfset6(){ return (this.type & ~0xCFFFFFFF )>> 28;}
        

    
}//class EnCol
/**
 * * 
 * 00 строка длинной от 0 до 7 симвоов
 * 01 вторая длинной от 0 до 7 симвоов
 * 02 строка длинной от 7 до 13 симвоов
 * 03 вторая длинной от 7 до 13 симвоов
 * 04 строка длинной от 13 до 48 симвоов
 * 05 вторая длинной от 13 до 48 симвоов
 * 06 строка длинной от 48 симвоов
 * 07 вторая длинной от 48 симвоов
 * 10 в строке обнаруженн ККС
 * 11 в строке обнаруженно более одного ККС
 * 12 обнаружена дата
 * 13 обнарудена вторая дата в одной строке
 * 14 целое число в столбце
 * 15 более одного целого числа в столбце
 * 16 вещественное целое число в столбце
 * 17 олее одного вещественного числа в столбце
 * 20 строка с 1 отступом
 * 21 строка с 1 отступом
 * 22 строка с 2 отступом
 * 23 строка с 2 отступом
 * 24 строка с 3 отступом
 * 25 строка с 3 отступом
 * 26 строка с 4 отступом
 * 27 строка с 4 отступом
 * 30 строка с 5 отступом
 * 31 строка с 5 отступом
 * 32 строка с 6 отступом
 * 33 строка с 6 отступом
 * 34 строка с 7 отступом
 * 35 строка с 7 отступом
 * 36 обнаружено днинное целое (8 байт)
 * 37
 */