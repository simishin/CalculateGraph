/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ms67i.model.translate;

import ms67i.entity.outcome.OutcomeIntr;
import ms67i.entity.translate.EmMaket;
import ms67i.entity.translate.EmSheet;

import java.util.ArrayList;
import java.util.List;

import static ms67i.utilits.StringPros.rmStrgIgnBadge;
//import static ms67i.utilits.SystemInfo.assPrn;

/**
 * создан 190925 для осуществления выбора методов обработки данных на основании
 * поля idSheet в макете.
 * Данный клас предназначен для запуска обработчика информации на основании 
 * данных поля idSheet в соответствующем макете.
 * @author mishin@CONSTELLATION.LOCAL
 */
public class SelectTypeMaket {
    //место куда пишем результат
    public static List<OutcomeIntr> rezList = new ArrayList<>();
    
    public static void convert(List<ReadFileThread> lstSeet, EmMaket maketTh){
//        assPrn("class SelectTypeMaket.convert() ----");
        //результат работы
        List<OutcomeIntr>   rez         = new ArrayList<>();
        
        
        assert maketTh != null: "@class SelectTypeMaket.convert()21: пустой макет";
        int type =  maketTh.getIdSheet();
        EnumTypeMaket eType = null;
        for (EnumTypeMaket value : EnumTypeMaket.values()) {
            if(value.ordinal() == type){
                eType = value;
                break;
            }
        }
        if( eType == null) eType = EnumTypeMaket.XXX;
//        assPrn("~"+eType.getTitul());
        assert lstSeet!=null: "@class SelectTypeMaket.convert()32: пустой исходник";
        if (lstSeet.isEmpty()) return;
        int q = maketTh.getIdSheet();
        //EnumTypeMaket.
        EnumTypeMaket u = EnumTypeMaket.values()[maketTh.getIdSheet()];
        //
        boolean isDef;
        String shIn;
        for (EmSheet emSheet : maketTh.getLstSeet()){
            isDef =true;
            shIn = emSheet.getName();
//            assPrn("лист макета:"+shIn+":");
            for (ReadFileThread sheetIn : lstSeet){//цикл по листам
//                assPrn("лист исходника:"+sheetIn.getName());
                if( rmStrgIgnBadge(sheetIn.getName(),shIn)){//сравнили строки
                    isDef = false; //есть задание на такой лист
//                    assPrn("\nSelectTypeMaket.convert() -> Had sheet maket");
//                    rez.addAll( u.enTypeConvert(sheetIn,emSheet));
                    
                    rez.addAll(AnalizAndConvert.convert(sheetIn, emSheet, u.obj()));
                    break; 
                }
                if(isDef) { //нет задания на такой лист
//                    assPrn("\nSelectTypeMaket.convert() -> No sheet maket");
                }//        
            }
        }//цикл по листам////цикл по листам
//        assPrn(">>> sise "+rez.size());
        for (OutcomeIntr outcomeIntr : rez) {
                outcomeIntr.print("`");
            }
    }//convert
    
}//SelectTypeMaket
