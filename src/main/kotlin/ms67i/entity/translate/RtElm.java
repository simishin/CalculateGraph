package ms67i.entity.translate;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
/**
 * Базовый класс для сериализации. Объект создается один раз.
 * Содержит текущие настройки интерфейса и список макетов class EmMaket
 * цепочка сериализации class RtElm -> EmMaket -> EmSheet -> EnCol
 * @author User
 */
public class RtElm {
    public  static final String nuwMaket ="Nuw_maket";
    public  static RtElm ini = new RtElm(); //НЕ трогать - сериализация требует

   
    private int idTh;           //id текущего макета
    public  List<EmMaket> lst;  //список макетов

    public RtElm() {
        this.lst = new ArrayList<>();
        this.idTh = -1;
    }
    /**
     * 
     * @return имя текущего, в данной сессии макета
     */
    public String nameMkt(){ 
    	if( this.lst.isEmpty() ) return null;
    	if( this.idTh<0 ) this.idTh = 0;
    	else if( this.idTh >= this.lst.size() ) this.idTh = this.lst.size()-1;
    	return this.lst.get(this.idTh).getName(); }
    /**
     * 
     * @return объект текущего, в данной сессии макета
     */
    public  EmMaket maketTh(){
        if( this.lst.isEmpty() ) return null;
    	if( this.idTh<0 ) this.idTh = 0;
    	else if( this.idTh >= this.lst.size() ) this.idTh = this.lst.size()-1;
        return  this.lst.get(this.idTh); }  

    /**
     * 
     * @return список имен мекетов, подгруженных в системе
     */
    public List<String>  nameMktS(){
        //System.out.println("RtElm.nameMktS "+this.lst.size());
        if( this.lst.isEmpty() ){
        	System.out.println("RtElm.getList  >>>>>>>> lst ==NULL ");
            this.idTh = 0;
            EmMaket z = new EmMaket();
            z.setName(nuwMaket);
            //this.lst.add(new EmMaket("Nuw_maket"));
            this.lst.add(z);
        }        
        return this.lst.stream().map(p-> p.getName()).
                collect(Collectors.toCollection(ArrayList::new));
    }//getList
    /**
     * установка идентификатора текущего макета по имени его
     * @param name имя макета
     */
    public void setIdTh(String name){
        if(name == null){  return;} 
        if(name.isEmpty()) {  return;} 
        if( this.lst.isEmpty() ) {  return;} 
		
        for( int i=0; i< this.lst.size();i++ ) 
            if( this.lst.get(i).getName().equalsIgnoreCase(name)){
                this.idTh = i;
                break;
        }
    }//setIdTh
    
    public static void setThMaket(EmMaket nMaket){
        if( nMaket == null ) return;
        ini.lst.add(nMaket);
        ini.setIdTh(ini.lst.size()-1);
    }
    
    public static void addMaket(EmMaket mk){
        RtElm.ini.lst.add(mk);
    }
    
     public static void addCurrent(String name, String fileIn) {
        EmMaket a = new EmMaket(name);
        a.setFileIn(fileIn);
        RtElm.setThMaket(a);
    } //addCurrent
    //    public static void addCurrent(EmMaket mk){
    //        RtElm.setThMaket(mk);
    //    }
            
    /**
     * сохранение текущего макета под новым именем через клонирование объекта
     * @param name новое имя макета
     * @throws CloneNotSupportedException 
     */
    public  boolean save(String name){
        if(name == null) return true;
        if(this.lst.isEmpty()) return true;
        if(name.isEmpty()) name = nuwMaket;
        
        boolean b;
        do {
            b = false;
            for( int i=0; i< this.lst.size();i++ ) 
		if( this.lst.get(i).getName().equalsIgnoreCase(name)){
                    b=true;
                    break;
            }
            if(b) name = name.concat("+");
        } while (b);
        //делаю копию объекта
        try {
            EmMaket nw = this.lst.get(this.idTh).clone();
            nw.setName(name);
            this.lst.add(nw);
            setIdTh(name);
        } catch (CloneNotSupportedException ex) {ex.printStackTrace(); return true;}
         return false;
    }//save
    
    //@Override
    public boolean delete(String name) { setIdTh( name); return delete(); }
    /**
     * Удаление текущего макета и установка текущим предыдущего по списку макета
     * @return ИСТИНА если макет удален
     */	
    public boolean delete(){
        if( this.idTh <0 || this.idTh >= this.lst.size() ||  this.lst.size() < 2) 
            return false;
        this.lst.remove(this.idTh);
        this.idTh = (this.idTh > 0) ? this.idTh-1: 0;       
        return true;
    }//delete

    public List<EmMaket> getLst() { return lst;}
    public void setLst(List<EmMaket> lst) { this.lst = lst; }
    public void setIdTh(int idTh){this.idTh = idTh;}
    public int getIdTh(){ return idTh; }

    public void print(String x) { 
        System.out.println(x+"RtElm.print: id текущего макета(idTh):"+idTh+"  Количество макетов(lst):"+lst.size());
        lst.forEach(q -> { q.print("   "); });
    }
    
    public boolean loadJson(File file){
//        try {
//            ObjectMapper mapper = new ObjectMapper();
//            mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
//            RtElm.ini = mapper.readValue(file, RtElm.class);
//        } catch(IOException e)
//        {e.printStackTrace(); System.out.println("LOAD ERROR"); return false;}
        return true;
    }
}//class RtElm
