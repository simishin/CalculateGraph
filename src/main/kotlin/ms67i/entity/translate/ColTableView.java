
package ms67i.entity.translate;

/**
 * Описание считанных данных конкретного столбца в методе ReadXLSX.InputXLSXfile()
 * @author User
 */
public class ColTableView {
    
    private static final int delt =7; //константа для расчета ширины столбца в окне
    public int     countStr;   //количество обнаруженных строк в столбце
    public int     countNoStr; //количество считанных числовых данных в столбце
    private int     lengMaxStr; //максимальная длинна считанных строк
    public int     sumSrtLengh; //строка где найден первый текст

    public ColTableView() {
        this.lengMaxStr =0;
        this.countStr   =0;
        this.countNoStr =0;
        this.sumSrtLengh =0;
    }
    public static String printTitul(){
        return "всего строк ! из них с числами ! макс.дл.строки ! первая с текстом ";
    }
    public String print(){
        return " \t"+countStr+"   \t \t "+countNoStr+"   \t \t "+lengMaxStr+"   \t \t "+sumSrtLengh;
    }
    /** 
     * Счетчик количество строковых ячеек и общей их длинны строк 
     * @param x исходная строка для регистрации
     */
    public void incStr(String x){ 
        this.countStr++;
        this.sumSrtLengh += x.length();
        if( this.lengMaxStr < x.length() )this.lengMaxStr = x.length();
    }
    public void incNStr(){this.countNoStr++;}
    /**
     * Возвращаю ширину столбца
     * @return ширина в РХ
     */
    public int widthCol(){
        if( this.countStr > 0 ){ 
            if ( getMiddle() > 48 ) return delt*52;
            else return (delt*(getMiddle()+3));
        }
        if(this.countNoStr > 1 ) return delt*9;
        return delt*3;
    }//widthCol
/**
 * Для вывода диагностической информации в метке столбца шапки таблицы
 * @return интегрированный текст
 */
    @Override
    public String toString() {
        return "s" + countStr + "\nn" + countNoStr + "\nL" + lengMaxStr + "\na" 
                + sumSrtLengh + "\nm" +getMiddle() + "\n=" +widthCol();
    }
    /**
     * Средняя длинна строки в столбцах таблицы
     * @return средняя длинна
     */
    public int getMiddle() {return (countStr > 0) ? sumSrtLengh/countStr : -1;}
    
}//class ColTableView
