package ms67i.model.translate;



import ms67i.entity.outcome.OutcomeIntr;
import ms67i.entity.translate.EmSheet;
import ms67i.entity.translate.EnCol;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static ms67i.utilits.StringPros.normaliz;
import static ms67i.utilits.StringPros.rmStrgIgnBadge;
//import static ms67i.utilits.SystemInfo.assPrn;

/**
 * Класс для анализа файла исходных данных и дальнейшей его конвертации
 */
public class AnalizAndConvert {
    public static AtomicInteger viewCounterRow = new AtomicInteger(0);
    public static AtomicInteger viewCounterSheet = new AtomicInteger(0);

    /**
     * Анализ исходного файла для заполнения и/или редактирования параметров конвертации
     * @param lstSeetIn список ячеек загруженного исходного файла
     * @param lstSeetMk список листов параметров конвертации
     * @param numSheet порядковый номер исходного листа для обработки или (0) если обрабатывать все
     * @param isEdit  список параметров создается новый или редактируется существующий
     */
    public static int analiz(List<ReadFileThread> lstSeetIn, 
                List<EmSheet> lstSeetMk, 
                boolean isEdit, int numSheet){
        System.out.printf("AnalizAndConvert.analiz()");
        int i=0;
        int rez=0;
        int count=1;
        String sheetInName;
        boolean isDef;
        if ( lstSeetMk==null) return -1;
        if (lstSeetMk.isEmpty() && isEdit) return -2;
        if (lstSeetIn == null ) return -1;
        if ( isEdit) return -4;//функция не разработана
        if (lstSeetIn.isEmpty()) return -2;
//        assPrn("~~~"+numSheet+"~~~"+lstSeetIn.size());
        if (numSheet > lstSeetIn.size()) return -3;
        viewCounterSheet.set(lstSeetIn.size()+1);
        for (ReadFileThread sheetIn : lstSeetIn){//цикл по листам
            viewCounterSheet.decrementAndGet();//визуализирую оставшееся количество циклов по листам
            if (numSheet > 0 && (count++) != numSheet) continue; //проверка на обрабатываемость листов
            // проверяю на существование параметров конвертации исходного листа
            sheetInName = sheetIn.getName();
            // цикл по листам параметров
            isDef =true;
            for (EmSheet emSheet : lstSeetMk)
                if( rmStrgIgnBadge(sheetInName,emSheet.getName())){//сравнили строки
                    isDef = false; //есть задание на такой лист
//                    assPrn("\nAnalizAndConvert.analiz() -> Had sheet maket");
                    analizTitul(sheetIn,emSheet);
                    break; 
                }
            if(isDef) { //нет задания на такой лист
//                assPrn("\nAnalizAndConvert.analiz() -> New sheet maket");
                EmSheet sheetMk = analizSheetNuwSh(sheetIn);
//                assPrn("** "+sheetMk.getName()+" **** "+sheetMk.getLstCol().size());
                if ( sheetMk != null ) lstSeetMk.add(sheetMk);
                rez <<= 2; // 3-авария, 2-принудительная остановка, 1- успешно, 0 -начальное значение
                rez += i & 3;
            }
        }//for по листам
        return rez;
    }//analiz
    
    public static int convert(List<ReadFileThread> lstSeetIn, 
                List<EmSheet> lstSeetMk ){
        System.out.printf("AnalizAndConvert.convert()");
                if ( lstSeetMk==null) return -1;
        if (lstSeetMk.isEmpty()) return -2;
        if (lstSeetIn == null ) return -1;
        if (lstSeetIn.isEmpty()) return -2;
//        assPrn("~~~"+numSheet+"~~~"+lstSeetIn.size());
//        if (numSheet > lstSeetIn.size()) return -3;
        boolean isDef;
        String sheetInName;
        for (ReadFileThread sheetIn : lstSeetIn){//цикл по листам
            isDef =true;
            sheetInName = sheetIn.getName();
            for (EmSheet emSheet : lstSeetMk) 
                if( rmStrgIgnBadge(sheetInName,emSheet.getName())){//сравнили строки
                    isDef = false; //есть задание на такой лист
//                    assPrn("\nAnalizAndConvert.convert() -> Had sheet maket");
//                    convert(sheetIn,emSheet);
                    break; 
                }
            if(isDef) { //нет задания на такой лист
//                assPrn("\nAnalizAndConvert.convert() -> No sheet maket");
                
            }
        }//for по листам
        return 0;
    }
    

    /**
     * Вывод диагностического сообщения
     * @return описание результата работы метода
     */
    public static String rezult(){
        switch (viewCounterRow.get()){
            case -1: return "";
            case -2:    return "";
            default: return "";
        }//switch
    }//rezult
    /**
     * Анализ данных на листе
     * Поисх в исходном файле шапки таблицы
     * @param sheetIn предмет анализа
     * @return код возврата
     */
    private static EmSheet analizSheetNuwSh(ReadFileThread sheetIn) {
//        assPrn("\n .analizSheetNuwSh() >Sheet name:" + sheetIn.getName());
        EmSheet emSheet = new EmSheet();
        viewCounterRow.set(sheetIn.getDwnRow()-sheetIn.getUpRow()+1); //визуализирую лист
        final int lfCol= sheetIn.getLeftCol();   //индекс солонки самой левой ячейки в строке
        final int spanCol= sheetIn.getRightCol()-lfCol;   //ширина листа в колонках
            //указатель на ячейку в цикле
        int lfCell=-1;  //указатель на самой левую ячейку в строке
        int rsdCotTab=spanCol+1;  //счетчик незаполненных позиций шапки
        int colSrt=0;   //количество строчных ячеек в строке
        int colNoStr=0; //количество числовых ячеек в строке
        int tRowCl=0;     //номер строки текущей ячейки
        int tColCl=-1;    //номер столбца текущей ячейки
        int pRowCl=-1;  //предыдущий номер строки
        int stp=0;      //номер ветки прохода CASE
        CellRd cellIn;  //ячейка исходных данных
        EnCol enCol;
        emSheet.setName(sheetIn.getName());
        for (int i=0; i<= spanCol; i++) emSheet.getLstCol().add(new EnCol());
        for (int jCell=0; jCell < sheetIn.getLstCell().size(); jCell++){
            cellIn = sheetIn.getLstCell().get(jCell);
            if (cellIn.getObj()==null) continue; //пропускаю пустые ячейки
            tColCl = cellIn.getiCol();
            tRowCl = cellIn.getiRow();
            switch(stp) {
                case 0://для самой первой строки
                    pRowCl = tRowCl;
                    lfCell = jCell-1;
                    if (cellIn.getObj() instanceof String) colSrt++; else colNoStr++;
                    stp++;
                    break;
                case 1:
                    if (cellIn.getObj() instanceof String) colSrt++; else colNoStr++;
                    if (pRowCl == tRowCl) break;

                    boolean b = lfCol + 2 > tColCl;//1) шапка должна начинаться не далее второго столбца
                    b = b && (spanCol * 3) < (4 * (colSrt + colNoStr+1));//иметь информацию по 3/4 столбцов
                    b = b && (colSrt * 10) > (colSrt + colNoStr);// не более 10% чисел

                    if (b) {//скорее всего это шапка
//                        assPrn("**** lfCell "+lfCell);
                        stp++;
                        jCell = lfCell; //возврат к началу строки
                        emSheet.setTitlrow(pRowCl);

                    } else {//это еще не шапка
                        lfCell = jCell-1; //запомнил новое начало
                        colSrt = 0;
                        colNoStr = 0;

                    }
                    pRowCl = tRowCl;
                    break;
                case 2://первичное заполнение шапки
                    int xCol = tColCl - lfCol;
                    enCol = emSheet.getLstCol().get(xCol);
                    if ( enCol.getTitul() !=null ) break;
                    enCol.setTitul(normaliz(cellIn.getObj().toString()));
                    enCol.setSerch(cellIn.getObj().toString());
                    enCol.setNumbSrs(xCol);
                    enCol.setNumbRes(xCol);
                    rsdCotTab--;
            }//switch
            if(rsdCotTab <=0 ) break;//все колонки исходного документа описаны
        }//цикл по считанным ячейкам
//        try {
//            emSheetQ=emSheet.clone();
//            assPrn("** "+emSheetQ.getName()+" **** "+emSheetQ.getLstCol().size());
//        } catch (CloneNotSupportedException e) { throw new RuntimeException(e);}
        return emSheet;
    }//analizSheetNuw
    
     /**
     * метод сопоставления данных полученных из исходного файла с заданием на
     * обработку при анализе шапки документа
     * @param sheetIn
     * @param emSheet 
     */
    public static void analizTitul(ReadFileThread sheetIn, EmSheet emSheet){
//        assPrn("\nAnalizAndConvert.analizTitul => Sheet name:" + sheetIn.getName());
        
        viewCounterRow.set(sheetIn.getDwnRow()-sheetIn.getUpRow()+1); //визуализирую лист
        final int lfCol= sheetIn.getLeftCol();   //индекс солонки самой левой ячейки в строке
        final int spanCol= sheetIn.getRightCol()-lfCol;   //ширина листа в колонках
        final int begTitul =  emSheet.getTitlrow();
        final int rowStop = (emSheet.getTitlrow() < emSheet.getBegrow() ) ? 
                emSheet.getBegrow()+1: emSheet.getTitlrow()+23;//до куда шапку искать
//        assPrn("*** lfCol "+lfCol+"  spanCol "+spanCol+"   begTitul "+begTitul+
//                "  rowStop "+rowStop+"   begrow "+emSheet.getBegrow());
        CellRd  cellIn;
        //описание столбца
         //ячейка исходных данных
        String  cellInStr;  //строковое значение елемента исходной ячейки
        boolean bDef;   //ячейка сопоставлена маски колонки
        boolean isNoHead=true;     //шапка не найдена
        int     tRowCl=-1;     //номер строки текущей ячейки
        int     tColCl;    //номер столбца текущей ячейки
        int     pRowCl=-1;  //предыдущий номер строки
        int     lfCell=-1;  //указатель на самой левую ячейку в строке
        int     colSrt=0;   //количество строчных ячеек в строке
        int     colNoStr=0; //количество числовых ячеек в строке

        //создаю маасив контроля идентификации колонок
        boolean[] isColNo =  new boolean[spanCol+1];
        for (boolean b : isColNo) { b =false; }

        for (int jCell=0; jCell < sheetIn.getLstCell().size() && tRowCl <rowStop; jCell++){
            cellIn = sheetIn.getLstCell().get(jCell);
            if (cellIn.getObj()==null) continue; //пропускаю пустые ячейки
            tColCl = cellIn.getiCol();//номер колонки в таблице 
            tRowCl = cellIn.getiRow();
            //пропускаю строки до обозначеного начала шапки
            if( tRowCl < begTitul) continue;

            cellInStr    = cellIn.getObj().toString();
            if(cellInStr.isBlank()) continue;

            //обнаруживаю переход на новую строку
            if(isNoHead) {//шапка еще на обнаружена
                if(tRowCl == pRowCl){//старая строка
                    if (cellIn.getObj() instanceof String) colSrt++; else colNoStr++;
                }else{//новая строка

                    if((spanCol * 3) < (4 * (colSrt + colNoStr+1)) &&
                          (colSrt * 10) > (colSrt + colNoStr)  ){
                        isNoHead=false;
                        //возврат на начало строки для повторного прохода
                        jCell = lfCell;
//                        assPrn("<N<"+
//                            sheetIn.getLstCell().get(jCell).getiRow()+"/"+
//                            sheetIn.getLstCell().get(jCell).getiCol()+"-"+
//                            sheetIn.getLstCell().get(jCell).getObj().toString());
                    } else {//это еще не шапка
                        pRowCl = tRowCl;//запомнил строку
                        lfCell = jCell;//запомнил ячейку
//                        assPrn("!!!"+jCell+"-"+tRowCl+"/"+tColCl);
                        colSrt = 0;
                        colNoStr = 0;
                    }
                }//новая строка
                
            }//шапка еще на обнаружена
            
            
            bDef = false;
            for (EnCol enColq : emSheet.getLstCol()) {//поиск по маске

                if( enColq.getNumbRes() >=0 && enColq.getNumbSrs() >=0 ) continue;

                if( rmStrgIgnBadge(cellInStr,enColq.getSerch())){//сравнили строки
                    enColq.setNumbSrs(tColCl);

                    isColNo[tColCl - lfCol] = true;
//                    assPrn("\tY "+tRowCl+"/"+tColCl+" \t>"+enColq.getNumbRes()+"\t="+cellInStr);
                    emSheet.setEndrow(tRowCl);//**************************
                    bDef=true;
                    if(isNoHead){
                        isNoHead=false;
                        //возврат на начало строки для повторного прохода
                        jCell = lfCell;
                        
//                        assPrn("<Y<"+
//                            sheetIn.getLstCell().get(jCell).getiRow()+"/"+
//                            sheetIn.getLstCell().get(jCell).getiCol()+"-"+
//                            sheetIn.getLstCell().get(jCell).getObj().toString());
                    }
                    break;
                }//удалось сопоставить
            }//цикл по колонкам
            if(bDef) continue;
            if( ! isNoHead) {//шапка еще на обнаружена
                if( isColNo[tColCl - lfCol] ) continue;//пропускаю использованные
                isColNo[tColCl - lfCol] = true;
                //наименование колонки неизвестное, создаю злемент с ним
                EnCol newCol =new EnCol();
                newCol.setTitul(normaliz(cellInStr));
                newCol.setSerch(cellInStr);
                newCol.setNumbSrs(tColCl);
                emSheet.getLstCol().add(newCol);
//                assPrn("\tN "+tRowCl+"/"+tColCl+" \t>\t="+cellInStr);
            }
        }//for cellIn
//        assPrn("\nAnalizAndConvert.analizTitul => END "+emSheet.getEndrow());
    }//analizTitulQ
    /**
     * просмотр результатов анализа шапки таблицы и удаление из нее лишних столбцов
     * лишним столбцом считается столбец с повторяющимся номером исходного столбца и
     * не имеющего номера столбца назначания, тоесть созданный до нахождения 
     * исходного наименования столбца по маске.
     * @param emSheet лист подлежащий очистки от лишних столбцов
     */
    public static void filtrAndClearHead(EmSheet emSheet){
//        assPrn("----подчищаю результат----");
        EnCol tmp;
        int r;
        int s;
        boolean isDel;
        int end =emSheet.getLstCol().size();
        for (int i = 0; i < end; i++) {
            tmp = emSheet.getLstCol().get(i);
            r= tmp.getNumbRes();
            if( r >= 0 ) continue;
            s= tmp.getNumbSrs();
            isDel = false;
//            assPrn(i+" / "+end+" \t"+s+"\t-> "+r);
            for (int j = 0; j < end; j++) {
                if( j == i) continue;
                if(emSheet.getLstCol().get(j).getNumbSrs()!=s )continue;
                isDel=true;
//                assPrn("---"+j);
                break;
            }//for j
            if( ! isDel) continue;
            emSheet.getLstCol().remove(tmp);
            end--;
            i = (i>0 )? i-1 :0;
        }//for i
    }//filtrAndClearHead
/**
 * Корректировка дублирующих записей колонок, полученных в результате распознования
 * маски имени колонки за пределами шапки таблицы. В результате появления 
 * описания двух и более (не проверял) описаний с одинаковами номерами исходных
 * колонок, но разными масками. И почвления колонок с подобными масками, но без 
 * номера целевой колонки. По анализу переношу номер целевой колонки в запись
 * без целевой колонки, а вругой записи убирается номер целевой колонки.
 * После данного метода можно вызвать очистку списка для этого же листа
 * AnalizAndConvert.filtrAndClearHead()
 * @param emSheet 
 */
    
    public static void filtrDubleColHead(EmSheet emSheet){
        int end =emSheet.getLstCol().size();
//        assPrn("----борюсь с дублерами----"+end);
        EnCol   tmp;
        EnCol   dubl;
        boolean isDubl=false;
        List<EnCol> dublCol =  new ArrayList<>();
        int r;
        int rd;
        int s;
        int sd;
        for (int i = 0; i < end; i++) {
            tmp = emSheet.getLstCol().get(i);
            s = tmp.getNumbSrs();
            r= tmp.getNumbRes();
            if( s < 0 )continue;
            for (int j = i+1; j < end; j++) {//поиск дублера
                dubl = emSheet.getLstCol().get(j);
                sd = dubl.getNumbSrs();
                rd = dubl.getNumbRes();
                if( s == sd && rd >= 0){
                    isDubl=true;
                    dublCol.add(dubl);
                }
            }//поиск дублера
            if( ! isDubl) continue; //дублеры не найдены идем дальше.
            
            dublCol.add(tmp);
//            assPrn("Yes dubler i"+i+" \tj"+" \ts "+s+" \tz "+dublCol.size());
            //начинаем зазбиратться с дублерами
            for (EnCol object : dublCol) {
                String str = object.getSerch();
                sd= object.getNumbSrs();
//                assPrn("is "+sd+" \t-> "+object.getNumbRes()+" \t"+str);
                //перебираю исходный массив
                for (int j = 0; j < end; j++) {
                    EnCol get = emSheet.getLstCol().get(j);
                    if( sd ==  get.getNumbSrs()) continue;//пропускаю саму себя
                    if(rmStrgIgnBadge(str,get.getSerch())){
//                        assPrn("to  "+get.getNumbSrs()+" -> "+get.getNumbRes());
//                        get.setNumbRes(object.getNumbRes());
//                        object.setNumbRes(-1);
                        break;
                    }//пара найдена
                }//просмотр всех столбцов в поисках пары дубликату
            }//цикл по списку дубликатов
            isDubl = false;
            dublCol.clear();
        }//цикл по всем столбцам анализа
    }//filtrDubleColHead
    
    
       /**
     * метод сопоставления данных полученных из исходного файла с заданием на
     * обработку при анализе шапки документа
     * @param sheetIn
     * @param emSheet 
     */

//-----------------------------------------------------------------------------
    /**
     * Call: class SelectTypeMaket.convert()56-> EnumTypeMaket.enTypeConvert()29
     * @param sheetIn
     * @param emSheet
     * @param obj
     * @return 
     */
    public static List<OutcomeIntr> convert(ReadFileThread sheetIn, EmSheet emSheet, OutcomeIntr obj){
        final String shName = emSheet.getName();
        final int begRow =  emSheet.getBegrow() > emSheet.getEndrow()? 
                emSheet.getBegrow() : emSheet.getEndrow();
//        assPrn("AnalizAndConvert.convert()-> sise:"+emSheet.getLstCol().size()+
//                "  begRow "+begRow);
        
        int sizeCol=emSheet.getLstCol().stream().map(p->p.getNumbSrs()).max(Integer::compare).get();
//        assPrn("~~~sizeCol "+sizeCol);
        //формирую массив соответствия
        int[] resiv = new int[sizeCol+2];
        for (EnCol enCol : emSheet.getLstCol()){
            int i = enCol.getNumbSrs();
            if(i <= sizeCol) resiv[i] = enCol.getNumbRes()+1;
//            else resiv[i] = -1;
        }
//        assPrn("=");
//        for (int i = 0; i < resiv.length; i++) {System.out.print(" "+i+":"+resiv[i]);}
//        assPrn("==");
        CellRd  cellIn;     //ячейка исходных данных
        int     tRowCl;     //номер строки текущей ячейки
        int     tColCl;    //номер столбца текущей ячейки
        int     pRowCl=-1;  //предыдущий номер строки

        List<OutcomeIntr> rez =  new ArrayList<>();
        //цикл по исходному документу
        for (int jCell=0; jCell < sheetIn.getLstCell().size(); jCell++){
            cellIn = sheetIn.getLstCell().get(jCell);
            if (cellIn.getObj()==null) continue; //пропускаю пустые ячейки
            tColCl = cellIn.getiCol();//номер колонки в таблице 
            tRowCl = cellIn.getiRow();
            //пропускаю строки до обозначеного начала данных
            if( tRowCl < begRow+2) continue;
            if( tColCl > sizeCol ) continue;//пропускаю столбцы на пределами массива
            if( resiv[tColCl] <= 0) continue;//пропускаю неиспользуемые
            
            if( tRowCl > pRowCl){//ноавя строка
                pRowCl = tRowCl;
                //сохраняю объект
                obj.addElementAndCreate(rez);
            }
            //защелкиваю параметры объекта
            if(obj.parse(resiv[tColCl],cellIn.getObj())){
//                assPrn("Error translate "+tRowCl+"/"+tColCl+":"+cellIn.getObj().toString());
            }
//assert jCell<50 :"тормоз на 454 convert()";
if(jCell > 62) break;
        }//цикл по исходному документу
        return rez;
    }//convert
}//AnalizAndConvert
