package ms67i.entity.translate;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
/**
* класс описания макета конвертации таблицы
* второй по сериализации, после единственного объекта class RtElm
* class RtElm -> class EmMaket -> class EmSheet
*/
public class EmMaket implements Cloneable{

    private String  name;	//наименование макета (задается при сохранении макета)
    private String  fileOut;    //имя файла результата по умолчанию
    private String  fileIn;	//имя исходного файла по умолчанию
    private int     idSheet;    //с 190925 стал типом обрабатываемого документа
    List<EmSheet>   lstSeet;	//перечень колонок с методом их обработки
    
    public EmMaket(String name, String fileOut, String fileIn, List<EmSheet> lst){
        this.name = name;
        this.lstSeet = lst;
        this.fileOut = fileOut;
        this.fileIn = fileIn;
        this.idSheet = -1;
    }
    
    public EmMaket(){this("",null,null,new ArrayList<>());}
    
    public EmMaket(String name){this(name,null,null,new ArrayList<>());}
    
    @Override
    public EmMaket clone() throws CloneNotSupportedException{
        EmMaket obj = (EmMaket) super.clone();
        obj.lstSeet = new ArrayList<>();
        for (EmSheet x : lstSeet) { obj.lstSeet.add(x.clone()); }
    	return obj;
    }//clone
   //с 190925 стал типом обрабатываемого документа 
//    public void setThSheet(String name){
//        for (int i = 0; i < lstSeet.size(); i++)
//            if(lstSeet.get(i).getName().equals(name)){
//                this.idSheet = i;
//                return;
//            }
//    }//setThSheet
//    public static void print(){ RtElm.ini.maketTh().print("");}
    public void print(String x) { System.out.println(x+"EmMaket: имя макета:"+name+
        "  Файл результата:"+fileOut+" Исходный файл:"+fileIn+
            "\n   id текущего листа:"+idSheet+" Количество листов:"+lstSeet.size());
        lstSeet.forEach(q -> { q.print(" \t\t"); });
    }
    @Override
    public String   toString() { return name; }
    public int      getIdSheet() {  return idSheet; }
    public void     setIdSheet(int idSheet) { this.idSheet = idSheet; }
    
    public String   getName() { return name;}
    public void     setName(String name) { this.name = name; }
    public String   getFileOut() { return fileOut;}
    public void     setFileOut(String fileOut) { this.fileOut = fileOut; }
    public String   getFileIn() { return fileIn; }
    public void     setFileIn(String fileIn) { this.fileIn = fileIn; }
    public List<EmSheet> getLstSeet() { return lstSeet;}
    public void     setLstSeet(List<EmSheet> lstSeet) { this.lstSeet = lstSeet; }  
    //
    

    @Override
    public boolean equals(Object obj) {
        if (this == obj) { return true; }
        if (obj == null) { return false; }
        if (getClass() != obj.getClass()) { return false; }
        final EmMaket other = (EmMaket) obj;
        if (this.idSheet != other.idSheet) { return false; }
        if (!Objects.equals(this.name, other.name)) { return false; }
        if (!Objects.equals(this.fileOut, other.fileOut)) { return false; }
        if (!Objects.equals(this.fileIn, other.fileIn)) { return false; }
        
        if(this.lstSeet.size() != other.lstSeet.size()) return false;
        boolean b;
        for (EmSheet tran : this.lstSeet) {
            b=true;
            for (EmSheet tran1 : other.lstSeet) {
                if( tran.equals(tran1)) {b = false; break; }
            }
            if( b ) return false;
        }
        return true;
        
        //return Objects.equals(this.lstSeet, other.lstSeet);
    }//equals
    
    
    public void addSheet(EmSheet sh){
        if( sh == null ) return;
        lstSeet.add(sh);
    }

}//EmMaket