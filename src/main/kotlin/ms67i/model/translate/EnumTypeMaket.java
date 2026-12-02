/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Enum.java to edit this template
 */
package ms67i.model.translate;

//import entity.outcome.FixedAssets;
//import entity.outcome.OutcomeIntr;
//import entityApp.EmSheet;
import ms67i.entity.outcome.FixedAssets;
import ms67i.entity.outcome.OutcomeIntr;
import ms67i.entity.translate.EmSheet;

import java.util.List;

//import static ms67i.utilits.SystemInfo.assPrn;
//import static model.SystemInfo.assPrn;

/**
 * создан 190925 как перечисление существующих типов информации в обрабатываемых
 * файлах. Исползуется для выбора в class SelectTypeMaket и работы с полем 
 * class EmMaket.idSheet;
 * в дальнейшем возможно применение его как исходных данных для формирования
 * схемы обработки файлов
 * @author mishin@CONSTELLATION.LOCAL
 */
public enum EnumTypeMaket {
    XXX(""),
    OS("основные средства"){
        @Override
        public OutcomeIntr obj(){ return new FixedAssets(); }
        @Override
        List<OutcomeIntr> enTypeConvert(ReadFileThread sheetIn, EmSheet emSheet) {
//            assPrn("\nEnumTypeMaket.OS.convert()");
//            FixedAssets obj = new FixedAssets();
            return AnalizAndConvert.convert(sheetIn, emSheet, new FixedAssets());
        }
    },
    TMZ("товарно материальные ценности");
    private final   String titul;
    private         EnumTypeMaket(String titul) { this.titul = titul;}
    //------------------------------
    public static   EnumTypeMaket getOs() {return OS; }
    public static   EnumTypeMaket getTmz() { return TMZ; }
    public          String getTitul() { return titul; }
    
    List<OutcomeIntr> enTypeConvert(ReadFileThread sheetIn, EmSheet emSheet) {
//        assPrn("\nEnumTypeMaket.convert() -> No sheet maket");
        return null;
    }
    public OutcomeIntr obj(){ return null; }
}//EnumTypeMaket
