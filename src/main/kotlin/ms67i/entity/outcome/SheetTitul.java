package ms67i.entity.outcome;

/**
 * Класс для включения в список обработанных данных информации
 * о листе исходного документа и количества столбцов
 * Create 05.09.2025
 * пока не используется
 */
public class SheetTitul {
    private String name;    //имя листа
    private int spanCol;    //количество столбцов на листе (для расчета смещения)

    public SheetTitul() {
        this(0,null);
    }

    public SheetTitul(int spanCol, String name) {
        this.spanCol = spanCol;
        this.name = name;
    }
}//public class SheetTitul {

