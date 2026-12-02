package ms67i.entity.view;
//import javafx.beans.property.BooleanProperty;
//import javafx.beans.property.SimpleBooleanProperty;
//import javafx.beans.property.SimpleStringProperty;
//import javafx.beans.property.StringProperty;
import ms67i.entity.translate.EnCol;
//import entityApp.EnCol;
/**
 * Для визуализации в таблице TableView tableView в ViewSettingsConvert.View() 
 * инициализируется из объекта class EnCol и туда же возвращает данные
 * @author User
 */
public class PropertyColumn {
//    private StringProperty  titul;      //шапка колонки результата
//    private StringProperty  serch;      //маска для автоопределения колонки по шапке
//    private StringProperty  numbSrs;    //номер с 0 колонки исходной таблицы
//    private StringProperty  numbRes;    //номер колонки таблицы результата
//    private StringProperty  type;       //тип данных в исходной таблицы
//    private StringProperty  numbNorm;   //колонка результата с нормализованными
//    private StringProperty  translete;  //таблица подстановок
//    private BooleanProperty change;     //колонка с номер версии документа
//    private BooleanProperty isTrans;
    private EnCol objb;         //ссылка на базовый элемент для сохранения данных
//    private BooleanProperty isSave;     //флаг необходимости сохранить изменения
    //private List<EnCol> lstCol;	//ссылка на базовыйперечень колонок с методом их обработки

    public PropertyColumn(EnCol obj) {
        this.objb = obj;
        //this.lstCol =lstCol;
//        this.titul = new SimpleStringProperty( obj.getTitul());
//        this.serch = new SimpleStringProperty( obj.getSerch());
//        this.numbSrs =
//                new SimpleStringProperty( Integer.toString(obj.getNumbSrs()));
//        this.numbRes =
//                new SimpleStringProperty( Integer.toString(obj.getNumbRes()));
//        this.type =new SimpleStringProperty( Integer.toString(obj.getType()));
//        this.numbNorm =
//                new SimpleStringProperty( Integer.toString(obj.getNumbNorm()));
//        this.translete =
//                new SimpleStringProperty( Integer.toString(obj.getTranslete()));
//        this.change = new SimpleBooleanProperty( obj.isChange());
//        this.isTrans = new SimpleBooleanProperty( obj.isIsTrans());
//        this.isSave = new SimpleBooleanProperty(false);
    }    
    public PropertyColumn() {
        this.objb = null;
        //this.lstCol =lstCol;
//        this.titul = new SimpleStringProperty( "");
//        this.serch = new SimpleStringProperty( "");
//        this.numbSrs = new SimpleStringProperty( "");
//        this.numbRes = new SimpleStringProperty( "");
//        this.type = new SimpleStringProperty( "");
//        this.numbNorm = new SimpleStringProperty( "");
//        this.translete = new SimpleStringProperty( "");
//        this.change = new SimpleBooleanProperty( false);
//        this.isTrans = new SimpleBooleanProperty( true);
//        this.isSave = new SimpleBooleanProperty(false);
    }    
    public boolean getEnCol(){
        if( objb==null){
            System.out.println("PropertyColumn.PropertyColumn() : ERROR");
            return true;
        }
        boolean err = false; //ИСТИНА, если конвертация не выполнилась
//        objb.setTitul(titul.get());
//        objb.setSerch(serch.get());
//        objb.setChange(change.get());
//        objb.setIsTrans(isTrans.get());
//        objb.setNumbSrs(0);
//        try { int i = Integer.parseInt(numbSrs.get());
//            objb.setNumbSrs(i); } catch (NumberFormatException e){err = true;}
//        try { int i = Integer.parseInt(numbRes.get());
//            objb.setNumbRes(i); } catch (NumberFormatException e){err = true;}
//        try { int i = Integer.parseInt(numbNorm.get());
//            objb.setNumbNorm(i); } catch (NumberFormatException e){err = true;}
//        try { int i = Integer.parseInt(translete.get());
//            objb.setTranslete(i); } catch (NumberFormatException e){err=true;}
//        try { int i = Integer.parseInt(type.get());
//            objb.setType(i); } catch (NumberFormatException e) { err = true;}
//        if( !err ) this.isSave = new SimpleBooleanProperty(false);
        return err;
    }//getEnCol

    public EnCol getObjb() { return objb; }    
//    public StringProperty getTitul() { return titul; }
//    public StringProperty getSerch() { return serch; }
//    public StringProperty getNumbSrs() { return numbSrs; }
//    public StringProperty getNumbRes() { return numbRes; }
//    public StringProperty getType() { return type; }
//    public StringProperty getNumbNorm() { return numbNorm;  }
//    public StringProperty getTranslete() { return translete;  }
//    public BooleanProperty getChange() { return change; }
//    public BooleanProperty getIsTrans() { return isTrans;  }
//    public boolean isSave(){ return isSave.get(); }
//    public void setSave(boolean b){this.isSave = new SimpleBooleanProperty(b);}
//    public void setTitul(String s) { this.titul =new SimpleStringProperty(s);}
//    public void setTitul(StringProperty titul) { this.titul = titul; }
//    public void setSerch(String s){ this.serch =new SimpleStringProperty(s);}
//    public void setSerch(StringProperty s) { this.serch = s;}
//    public void setNumbSrs(StringProperty numbSrs) { this.numbSrs = numbSrs; }
//    public void setNumbSrs(String s) { this.numbSrs =new SimpleStringProperty(s);}
//    public void setNumbRes(StringProperty numbRes) { this.numbRes = numbRes; }
//    public void setNumbRes(String s) { this.numbRes =new SimpleStringProperty(s);}
//    public void setType(String s) { this.type =  new SimpleStringProperty(s); }
//    public void setType(StringProperty type) { this.type = type; }
//    public void setNumbNorm(String s) { this.numbNorm=new SimpleStringProperty(s);}
//    public void setNumbNorm(StringProperty numbNorm) { this.numbNorm = numbNorm; }
//    public void setTranslete(String s){this.translete=new SimpleStringProperty(s);}
//    public void setTranslete(StringProperty translete){this.translete = translete;}
//    public void setChange(BooleanProperty change) { this.change = change; }
//    public void setChange(Boolean b) { this.change = new SimpleBooleanProperty(b); }
//    public void setIsTrans(BooleanProperty isTrans) { this.isTrans = isTrans; }
//    public void setIsTrans(Boolean b) { this.isTrans = new SimpleBooleanProperty(b);}
    public void setObjb(EnCol objb) { this.objb = objb;}   
    public void print(){
        System.out.println(
//                titul+" "+serch
        );
    }    
}//class PropertyColumn    