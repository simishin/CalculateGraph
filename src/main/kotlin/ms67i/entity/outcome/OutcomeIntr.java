/**
 * интерфейс для взаимодеиствия с объектами выходных данных
 * создан 160925
 * применен в class FixedAssets
 * используется в
 * @author mishin@CONSTELLATION.LOCAL
 */
package ms67i.entity.outcome;

//import entityApp.EmMaket;
import ms67i.entity.translate.EmMaket;

import java.util.List;

public interface OutcomeIntr {
//    List<Object> lst = new ArrayList<>();
    void print(String x);
//    boolean set(int i, Object obj);
    EmMaket createMaket();
    //добавление в список объекта и создание на его месте новогой долванки
    //описавается в базовом классе,call:AnalizAndConvert.convert()
    OutcomeIntr addElementAndCreate(List<OutcomeIntr> rez);
    //добавление в новую болванку найденного параметра
    //описавается в базовом классе,call:AnalizAndConvert.convert()
    //возвращает ИСТИНА если распознование прошло не корректно, занесение в ОШИБКИ
    boolean  parse(int col, Object obj);
    //возвращает массв масок имен столбцов для создания списка entityApp.EnCol;
//    abstract String[] maskDetectList();
}//OutcomeIntr
