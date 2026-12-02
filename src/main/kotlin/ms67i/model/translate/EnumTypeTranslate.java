/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package ms67i.model.translate;

import static ms67i.utilits.DateTim.dataFrStr;
import static ms67i.utilits.StringPros.rmStrgIgnBadge;

/**
 * класс создан 210925 для группировки способов обработки исходных объектов ячеек
 * вызыватся из методов parse() interface OutcomeIntr: class FixedAssets  
 * @author simish
 */
public enum EnumTypeTranslate {
    NO,
    NORMAL,
    DATA{
        @Override
        public int tInt(Object obj) {
            int rez =-1;
            if( obj instanceof String){
                String str = obj.toString();
                int[] dl= dataFrStr(str);
                if(dl == null) return -1;
                if(dl.length < 1) return -1;
                rez = dl[0];
            } else
            if( obj instanceof Double){  
                rez = (int) obj;
                if(rez != (Double) obj) return -1;
            }                
            if( rez < 41000) return -1;
            return rez;            
        }
    },
    COST{
        public float tFloat(Object obj) {
            if( obj instanceof Double){
                double x = (double) obj;
                return (float)x;
            }
            return -1;
        }
    },
    INTEGER,
    AMORTGROUP{
    @Override
    public int tInt(Object obj) {
        String str = obj.toString();
        if(rmStrgIgnBadge(str,"Перв")) return 1;
        if(rmStrgIgnBadge(str,"Втора")) return 2;//Вторая группа (свыше 2 лет до 3 лет включительно)
        if(rmStrgIgnBadge(str,"Треть")) return 3;//Третья группа (свыше 3 лет до 5 лет включительно)
        if(rmStrgIgnBadge(str,"Четверт")) return 4;//(свыше 5 лет до 7 лет включительно)
        if(rmStrgIgnBadge(str,"Пята")) return 5;//Пятая группа (свыше 7 лет до 10 лет включительно)
        return -1;
    }
    },
    XXX;

    public int tInt(Object obj) {
        throw new UnsupportedOperationException("Not supported yet."); // Genera
    }
    public float tFloat(Object obj) {
        throw new UnsupportedOperationException("Not supported yet."); // Genera
    }
}//enum EnumTypeTranslate
