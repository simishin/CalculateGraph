package ms67i.entity.outcome;

//import entityApp.EmMaket;
//import entityApp.EmSheet;
import ms67i.entity.translate.EmMaket;
import ms67i.entity.translate.EmSheet;
import ms67i.model.translate.EnumTypeMaket;
import ms67i.model.translate.EnumTypeTranslate;

import java.util.List;

import static ms67i.utilits.DateTim.curentDay;
import static ms67i.utilits.StringPros.normaliz;
//import static model.DateTim.curentDay;
//import model.EnumTypeMaket;
//import model.EnumTypeTranslate;
//import static model.StringPros.normaliz;
//import static model.SystemInfo.assPrn;

/**
 * Описание единиц основных средств
 * создан 160925 для хранения в дальнейшем в базе данных о средствах
 * данные получаются из таблиц присылаемых бухгалтерией при инвентаризации
 * используется в class AnalizAndConvert.convert() через интерфейс- но не сейчас
 * @author mishin@CONSTELLATION.LOCAL
 */
public class FixedAssets implements OutcomeIntr{
    private int     id;     //идентификатор в базе
    private String  name;   //наименование
    private String  inventNumber;   //инвентарный номер по бухгалтерии
    private int     dateReceipt;    //дата поступления (в формате таблиц)
    private int     dateCreat;      //дата создания записи (в формате таблиц)
    private int     dateUpdate;     //дата подтверждения записи (в формате таблиц)
    private float   costHistorical; //первоначальная стоимость
    private float   costResidual;   //остаточная стоимость
    private int     depreciation;   //амортизации
    private int     balansAccount;  //счет учета
   
    public FixedAssets() { this(-1,"","",-1,-1,-1,0,0,-1,-1); }

    public FixedAssets(int id, String name, String inventNumber, int dateReceipt, int dateCreat, int dateUpdate, float costHistorical, float costResidual, int depreciation, int balansAccount) {
        this.id = id;
        this.name = name;
        this.inventNumber = inventNumber;
        this.dateReceipt = dateReceipt;
        this.dateCreat = dateCreat;
        this.dateUpdate = dateUpdate;
        this.costHistorical = costHistorical;
        this.costResidual = costResidual;
        this.depreciation = depreciation;
        this.balansAccount = balansAccount;
    }
    
    //public static List<Object> list(){ return lst; }
    
    public void print(String x){
        System.out.println(x+" \t"+id+" \t"+dateCreat+" \t"+dateUpdate+" \t"+
                dateReceipt+" \t"+costHistorical+" \t"+costResidual+" \t"+
                depreciation+" \t"+balansAccount+" \t>"+inventNumber+"< \t>"+
                name+"<");
    }
    
    public int      getId() { return id;}
    public void     setId(int id) { this.id = id;}
    public String   getName() {return name; }
    public void     setName(String name) { this.name = name;}
    public String   getInventNumber() { return inventNumber; }
    public void     setInventNumber(String inventNumber) {this.inventNumber = inventNumber; }
    public int      getDateReceipt() { return dateReceipt; }
    public void     setDateReceipt(int dateReceipt) { this.dateReceipt = dateReceipt; }
    public int      getDateCreat() { return dateCreat; }
    public void     setDateCreat(int dateCreat) { this.dateCreat = dateCreat; }
    public int      getDateUpdate() { return dateUpdate; }
    public void     setDateUpdate(int dateUpdate) { this.dateUpdate = dateUpdate;}
    public float    getCostHistorical() {  return costHistorical; }
    public void     setCostHistorical(float costHistorical) { this.costHistorical = costHistorical; }
    public float    getCostResidual() { return costResidual; }
    public void     setCostResidual(float costResidual) { this.costResidual = costResidual; }
    public int      getDepreciation() { return depreciation; }
    public void     setDepreciation(int depreciation) {this.depreciation = depreciation; }
    public int      getBalansAccount() { return balansAccount; }
    public void     setBalansAccount(int balansAccount) { this.balansAccount = balansAccount; }
    
    public String   defaultInFile(){ return  "OS.xlsx";}
    public String   defaultOutFile(){ return  "OSRez.xlsx";}
    public String[] defaultSheet(){ String[] lst = {"Лист"}; return  lst;}
    
    @Override
    public EmMaket createMaket(){
        EmMaket mk = new EmMaket("основные средства");
        mk.setFileIn(defaultInFile());
        mk.setFileOut( defaultOutFile());
        mk.setIdSheet(EnumTypeMaket.OS.ordinal());
        int titlrow = 0;
        int begrow =7;
        EmSheet sh = new EmSheet("Лист",titlrow,begrow);
        sh.addCol("Амортизационная группа"); //0
        sh.addCol("Основное средств");
        sh.addCol("Дата принятия к учету"); 
        sh.addCol("Первоначальная стоимость");
        sh.addCol("Остаточная стоимость");
        sh.addCol("Остаточная стоимость");
        mk.addSheet(sh);
        return mk;
    }

    @Override
    public OutcomeIntr addElementAndCreate(List<OutcomeIntr> rez) {
//        assPrn("class FixedAssets.addElementAndCreate()");
        if(this.dateUpdate > 0){
            FixedAssets qw = new FixedAssets( );
            qw.setBalansAccount(this.balansAccount);
            qw.setCostHistorical(costHistorical);
            qw.setCostResidual(costResidual);
            qw.setDateCreat(dateCreat);
            qw.setDateReceipt(dateReceipt);
            qw.setDateUpdate(dateUpdate);
            qw.setDepreciation(depreciation);
            qw.setInventNumber(inventNumber);
            qw.setName(name);
            rez.add(qw);
        }
        this.id = -1;
        this.name = "";
        this.inventNumber = "";
        this.dateReceipt = -1;
        this.dateCreat = -1;
        this.dateUpdate = curentDay();
        this.costHistorical = 0;
        this.costResidual = 0;
        this.depreciation = -1;
        this.balansAccount = -1;
        
//        assPrn("addElementAndCreate > "+rez.size());
        return this;
    }//addElementAndCreate

    @Override
    public boolean parse(int col, Object obj) {
        if( obj == null )return true;
//        assPrn("class FixedAssets.parse() "+ (col-1)+"  "+obj.toString());
        
        switch (col-1){
            case 0://Амортизационная группа
                int x= EnumTypeTranslate.AMORTGROUP.tInt(obj);
                if(x < 0) return true;
                this.setDepreciation(x);
                return false;
            case 1://Основное средство, Инв №
                String sd = normaliz(obj.toString());
                int si= sd.lastIndexOf(',');
                this.setName(sd.substring(0, si));
                this.setInventNumber(sd.substring(si+1).trim());
                break;
                
            case 2://Дата принятия к учету
                int xa= EnumTypeTranslate.DATA.tInt(obj);
                if(xa < 0 || xa > curentDay()) return true;
                this.setDateReceipt(xa);
                return false;
                
            case 3://Первоначальная стоимость
                float dc = EnumTypeTranslate.COST.tFloat(obj);
                if(dc < 0) return true;
                this.setCostHistorical(dc);
                return false;
            case 4://Остаточная стоимость
//                float dd = EnumTypeTranslate.COST.tFloat(obj);
//                if(dd < 0) return true;
//                this.setCostHistorical(dd);
                return false;
                
            case 5://Остаточная стоимость
                float de = EnumTypeTranslate.COST.tFloat(obj);
                if(de < 0) return true;
                this.setCostResidual(de);
                return false;
           default: return true;
        }
        return false;
    }//parse
}//class FixedAssets 
