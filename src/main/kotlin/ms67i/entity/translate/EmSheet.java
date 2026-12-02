package ms67i.entity.translate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
/**
* Описание листов исходного документа.
* Определяются какие листы подлежат считыванию, с какой строки искать 
* шапку таблицы, с какой строки начинать ввод данных и до какой строки 
* считывать данные.
* Имя листа задается в виде маски имени таблицы
* третий сериализуемый класс после class RtElm -> class EmMaket-> class EmSheet -> class EnCol
*/
public class EmSheet  implements Cloneable {
    private String 	name;//наименование листа (маски) исходного документа
    private boolean     enable;//ИСТИНА, если лист подлежит обработке
    private int         begrow; //начальная строка данных
    private int         endrow; //конечная строка данных
    private int         titlrow; //строка размещения шапки для анализа
    private List<EnCol> lstCol;	//перечень колонок с методом их обработки

    public EmSheet() {
        this.name = null;
        this.enable = false;
        this.begrow = -1;
        this.endrow = -1;
        this.titlrow = -1;
        this.lstCol = new ArrayList<>();
    }

    public EmSheet(String name, int titlrow, int begrow) {
        this.name = name;
        this.begrow = begrow;
        this.endrow = -1;
        this.titlrow = titlrow;
        this.enable = true;
        this.lstCol = new ArrayList<>();
    }
    
    @Override
    public EmSheet clone() throws CloneNotSupportedException{
        EmSheet obj = (EmSheet) super.clone();
        obj.lstCol = new ArrayList<>();
        for (EnCol x : lstCol) { obj.lstCol.add(x.clone()); }
    	return obj;
    }//clone

    public void print(){
        System.out.println("name:"+name+" row:"+begrow+"~"+endrow+" titl:"+titlrow);
        for (int i=0; i< lstCol.size(); i++) lstCol.get(i).print(">"+i);
        //for (EnCol x :lstCol){ x.print();}
        System.out.println("-------"+lstCol.size());
    }//print
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public boolean isEnable() { return enable; }
    public void setEnable(boolean enable) { this.enable = enable; }
    public List<EnCol> getLstCol() { return lstCol; }
    public void setLstCol(List<EnCol> lstCol) { this.lstCol = lstCol; } 
    public int getBegrow() { return begrow; }
    public int getEndrow() { return endrow; }
    public int getTitlrow() { return titlrow; }
    public void setBegrow(int begrow) { this.begrow = begrow; }
    public void setEndrow(int endrow) {  this.endrow = endrow; }
    public void setTitlrow(int titlrow) { this.titlrow = titlrow; }
    public void setBegrow(String s) {
        if( s == null) return;
        if( s.isEmpty()) return;
        try { begrow = Integer.parseInt(s); }catch(NumberFormatException e){}}
    public void setEndrow(String s) {
        if( s == null) return;
        if( s.isEmpty()) return;
        try { endrow = Integer.parseInt(s); }catch(NumberFormatException e){}}
    public void setTitlrow(String s) {
        if( s == null) return;
        if( s.isEmpty()) return;
        try { titlrow = Integer.parseInt(s); }catch(NumberFormatException e){}}
    public void print(String x) { System.out.println(x+"EmSheet: name:"+name+
        "  Обрабатывать:"+enable+" Со строки:"+begrow+" До строки:"+endrow+" Строка шапки:"+
            titlrow+" Количество колонок:"+lstCol.size());
        lstCol.forEach(enCol -> { enCol.print(" \t\t\t"); });
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) { return true; }
        if (obj == null) { return false; }
        if (getClass() != obj.getClass()) { return false; }
        final EmSheet other = (EmSheet) obj;
        if (this.enable != other.enable) { return false; }
        if (this.begrow != other.begrow) { return false; }
        if (this.endrow != other.endrow) { return false; }
        if (this.titlrow != other.titlrow) { return false; }
        if (!Objects.equals(this.name, other.name)) { return false; }
        
       // return Objects.equals(this.lstCol, other.lstCol);
         if(this.lstCol.size() != other.lstCol.size()) return false;
        boolean b;
        for (EnCol tran : this.lstCol) {
            b=true;
            for (EnCol tran1 : other.lstCol) {
                if( tran.equals(tran1)) {b = false; break; }
            }
            if( b ) return false;
        }
        return true;
    }
    // выкопировка из проекта inRD170924+++: class ERsheet
    /**
     * добавление описания листа в массив листов подлежащих обработке
     * @param name      наименование по которому искать нужный лист в таблице
     * @param titlrow   номер строки с которой искать шапку таблицы, начиная с 0
     * @param begrow    номер строки с которой начинать анализ данных,начиная с 0
     */
    public static EmSheet addSheet(String name,int titlrow,int begrow){
        return addSheet(name, titlrow, begrow, -1);
    }
    public static EmSheet addSheet(String name,int titlrow,int begrow,int endrow){
        
        EmSheet a = new EmSheet();
        if(name == null || name.isEmpty()) a.setName("test");
        else a.setName(name);
        if (titlrow >=0) a.setTitlrow(titlrow);
        if (begrow >=0) a.setBegrow(begrow);
        if (endrow >=0) a.setEndrow(endrow);
        RtElm.ini.maketTh().getLstSeet().add(a);
        return a;
    }//addSheet
    
    public void addCol(String mask, String titul){ addCol(-1, mask, -1, titul);}
    public void addCol(String mask){ addCol(-1, mask, -1, mask);}
    public void addCol(String mask, int type){ addCol(-1, mask, type, mask);}
    public void addCol(int colOut, String mask){ addCol(colOut, mask, -1, mask);}
    public void addCol(int colOut, String mask, int type){ addCol(colOut, mask, type, mask);}
    public void addCol(int colOut, String mask, int type, String titul){
        if( mask == null || mask.isBlank()) return;//строка маски пуста
        int j =  0;
        boolean b= colOut >=0;
        for (EnCol enCol : lstCol){
            int i = enCol.getNumbRes();
            j = (j <= i )? i+1 : j;
            if ( colOut == i ) b=false;
        }
        if(b) j = colOut;
        this.lstCol.add(new EnCol(titul,mask,-1,j,type,-1,-1,false,false,null));
        //EnCol(String titul, String serch, int numbSrs, int numbRes, 
        //    int type, int numbNorm, int translete, boolean change, 
          //  boolean isTrans, List<Transl> trans) {
    }//addCol
    
    public void addCol(String[] ary){
        if( ary == null ) return;
        if( ary.length < 1) return;
        for (int i = 0; i < ary.length; i++) {
            String str = ary[i];
            this.lstCol.add(new EnCol(str,str,-1,i,-1,-1,-1,false,false,null));
        }
        
    }//addCol
    
    
    /**
     * Проверка class EnCol.numbRes - номер колонки таблицы результата
     * на допустимость значения, существует ли такой номер уже. 
     * Если номер существует, то находится другой свободный.
     * @param colOut
     * @return 
     */
    public int isNumRes(int colOut){
        int j =  -1;
        boolean b= colOut >=0;
        for (EnCol enCol : lstCol){
            int i = enCol.getNumbRes();
            j = (j <= i )? i+1 : j;
            if ( colOut == i ) b=false;
        }
        if(b) j = colOut;
        return j;
    }//isNumRes
}//EmSheet
