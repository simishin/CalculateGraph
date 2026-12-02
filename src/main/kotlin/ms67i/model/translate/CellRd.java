package ms67i.model.translate;

/**
 * Элемент считанной ячейки исходного документа
 * формируется в class ReadXLSX.InputXLSXfile
 * используется для вывода данных на экран в таблице
 * @author mishin
 */
public class CellRd {
	private int iCol;            //номер колонки
	private int iRow;            //номер строки
	private Object obj;	//считанный объект

    public CellRd(){ this(-1,-1,null);}

    public CellRd(int iRow, int iCol, Object obj){
    	this.iRow=iRow;
    	this.iCol =iCol;
    	this.obj = obj;
    }

    @Override
    public String toString(){ return this.obj.toString(); }
    public void setObj(double x){ this.obj = x;  }
    public void setObj(int x){ this.obj = x; }
    public String setObj(String x){ this.obj = x; return x;}
    public void setObj(boolean x){ this.obj = x ? 1: 0;  }
    
    public void setIRow(int iRow){ this.iRow=iRow;   }
    public void setICol(int iCol){ this.iCol =iCol;}
    public int getiCol() { return iCol; }
    public int getiRow() {  return iRow; }
    public Object getObj() {  return obj; }
    
}//CellRd