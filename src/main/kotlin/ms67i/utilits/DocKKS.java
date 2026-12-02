package ms67i.utilits;
//import java.util.logging.Logger;
/**
 * Класс преобразования строки KKS проектной документации, 
 * рабочей и исполнительной в целочисленные значения объекта 
 * класса для сокращения вычислительных объемов при 
 * оперировании (хранении, фльтрации, выборке) требуемых KKS
 * кодов документации. 
 **/
/*Например:
 * KUR.0130.02UBG.0.AT.TB0002               ПРОЕКТ
 * KUR.0120.10UBA.0.AE.FS0011-EFA0001       ЛИСТ ПРОЕКТА
 * @author mishin@CONSTELLATION.LOCAL
 */ 
public class DocKKS {
    private long kksh; //эквивалент строки кода KKS старшая часть.
    private long kksc; //эквивалент строки кода KKS средняя часть.
    private long kksl; //эквивалент строки кода KKS младшая часть.
    private long kksn; //эквивалент строки кода KKS номер.
    
    public DocKKS() {
        this.kksh = 0;
        this.kksc = 0;
        this.kksl = 0;
        this.kksn = 0;
    }

    public DocKKS(String str) {
        this();
        set( str );
    }//ConvertDocKKS

    public DocKKS(long kksh, long kksc, long kksl, long kksn) {
        this.kksh = kksh;
        this.kksc = kksc;
        this.kksl = kksl;
        this.kksn = kksn;
    }

    public DocKKS(DocKKS obj) {
        this.kksh = obj.getKksh();
        this.kksc = obj.getKksc();
        this.kksl = obj.getKksl();
        this.kksn = obj.getKksn();
    }
/**
 * Чтение части кода для серилизации
 * @return  часть кода
 */
    public long getKksh() { return kksh;}
    /**
     * Чтение части кода для серилизации
     * @return  часть кода
     */
    public long getKksc() { return kksc; }
    /**
     * Чтение части кода для серилизации
     * @return  часть кода
     */
    public long getKksl() { return kksl; }
    /**
     * Чтение части кода для серилизации
     * @return часть кода
     */
    public long getKksn() { return kksn; }
    
    
    @Override
    public String toString() { return  get(); }
/*
    @Override
    public int hashCode() {
        int hash = 7;
        return hash;
    }
*/
    /**
     * Проверка сущесьвования объекта
     * @return ИСТИНА - объект не существует
     */
    public boolean isEmpty(){ return ( this.kksn & 63 ) == 0; }
    
    /**
     * Проверка на полное совпадение объектов,KKS коды идентичны 
     * @param obj объект для сравнения
     * @return ИСТИНА, если объекты идентичны
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == null) { return false; }
        if (getClass() != obj.getClass()) { return false; }
        final DocKKS other = (DocKKS) obj;
        if (this.kksh != other.kksh) { return false; }
        if (this.kksc != other.kksc) { return false; }
        if (this.kksl != other.kksl) { return false; }
        if (this.kksn != other.kksn) { return false; }
        return true;
    }//equals
 /**
  * Сравнение объектов с возможностью вхождения обного в другого.
  * @param obj объект для сравнения
  * @return ИСТИНА, если объекты идентичны или один входит в другой
  */
     public boolean compare(Object obj) {
        if (obj == null) { return false; }
        if (getClass() != obj.getClass()) { return false; }
        final DocKKS other = (DocKKS) obj;
        if( (this.kksn  & 0x3F) != (other.kksn  & 0x3F) ) return false;
        long th=this.kksh, tl=this.kksl; 
        long tc=this.kksc, tn=this.kksn;
        long oh=other.kksh, ol=other.kksl;
        long oc=other.kksc, on=other.kksn;
        boolean rez = true;
        for (int k = 0; k < 10; k++) {            
            rez &= (th & 63)==(oh & 63) || (((th & 63)==0 || (oh &63)==0)
                    && (th & 63)!=8 && (oh &63)!=8);
            rez &=(tc & 63) == (oc & 63)|| (((tc & 63)==0 ||(oc & 63)==0)
                    &&((tc & 63)!=8)&&((oc & 63)!=8));
            rez &=(tl & 63) == (ol & 63)|| (((tl & 63)==0 ||(ol & 63)==0)
                    && (tl & 63)!=8 && (ol & 63)!=8);
            rez &=(tn & 63) == (on & 63)|| (((tn & 63)==0 ||(on & 63)==0)
                    && (tn & 63)!=8 && (on & 63)!=8);
            if( !rez ) return false;
            th >>>= 6;
            tc >>>= 6;
            tl >>>= 6;
            tn >>>= 6;
            oh >>>= 6;
            oc >>>= 6;
            ol >>>= 6;
            on >>>= 6;
        }//for
        return rez;
     }//compare
 // 00000000001111111111222222222
 // 01234567890123456789012345678
 //"KUR.8134.01UBG.0.HV.TB0235"
/**
 * Обратное преобразование объекта в KKS код.
 * @return строка KKS кода.
 */
 public String get(){
    int i= (int) (this.kksn  & 0x3F);
    if( i == 0 ) return "";
    char[] str = new char[i];
    int k;
    long[] tmp= {0,0,0,0};
    tmp[0]=this.kksh;
    tmp[1]= this.kksc;
    tmp[2]=this.kksl;
    tmp[3]=this.kksn;
    tmp[3] >>>=6;
    i--;
    for( ; i>=0; i--){
    	k = i / 10;
        str[i]= (char) ((char) (tmp[k] & 0x3F) +38);
    	tmp[k] >>>=6;
    }
    return new String(str);
 }//get
 
 /**
  * преобразование строки KKS кода в объект.
  * @param str исходная строка KKS кода.
  * @return ИСТИНА, если преобразование прошло и объект сформирован.
  */
 public final boolean set(String str){
    if( str == null) return false;
    if( str.isEmpty()) return  false; 
    int	x;
    int	i=0, k=0;
    long[] tmp= {0,0,0,0};
    boolean prj=false;//это проект или лист проекта
    for (int j = 0; j < str.length(); j++) {
        x=normalCharShort(str.charAt(j));
        if ( x == 63 ) continue; //пропускаю непечатные символы
        tmp[k] <<= 6;
        tmp[k] += x;
        
        i++;
	if( (i % 10) == 0 ) k++;       
        if( k == 4 ) return false;       
    }//for
    tmp[3] <<= 6;
    tmp[3] +=i;
    this.kksh=12;
    this.kksh=tmp[0];
    this.kksc=tmp[1];
    this.kksl=tmp[2];
    this.kksn=tmp[3];
    return true;
 }//set
 
  public static char normalCharShort(long  x){
 	return (char) ((x & 0x3f) +38);//45;
 }

  /**
   * Метод нормализации символов до 6 битного эквивалента
   * '.'=8;'-'=7;' '=0;'0'=10;'9'=19;'A'=27;'Z'=52
   * @param x Исходный символ
   * @return соответствующий код
   */
public static int normalCharShort(char  x){
//    if( x =='-') return 7;// 45
//    if( x <='.') return 8;// 46
    if( x < 35) return 63;//символы до '#'
    if( x < 43) return 0; //символы до '&'   
    if( x < 45) return 63;
    if( x == 47) return 63;// '/'
    if( x <='9') return x-38;    //45;//57 '0'=48 -> 3
    if( x <='@') return 63;
    if( x =='O') return 10;
    if( x =='I') return 11;
    if( x <='Z') return x-38;//45;
    if( x =='o') return 10;
    if( x =='i') return 11;
    if( x <'a')  return 63;
    if( x <='z') return x-70;//77;
    switch(x){
    	case 'Й': return 43;	//Q  17   	1   2
    	case 'Ц': return 49;	//W 23    	2   4
    	case 'У': return 31;	//E  5    	3   8
    	case 'К': return 44;	//R  18   	4   16
    	case 'Е': return 46;	//T    20	 5   32
    	case 'Н': return 51;	//Y   25  	6   64
    	case 'Г': return 47;	//U  21	   	7   128
  //  	case '-': return 35;	//I    9  	8   256
  //  	case 'Щ': return 41;	//O  15   	9   512
    	case 'З': return 42;	//P  16
    	case 'Ф': return 27;	//A	1
    	case 'Ы': return 45;	//S	19
    	case 'В': return 30;	//D	4
    	case 'А': return 32;	//F	6
    	case 'П': return 33;	//G	7
    	case 'Р': return 34;	//H	8
    	case 'О': return 36;	//J	10
    	case 'Л': return 37;	//K	11
    	case 'Д': return 38;	//L	12
    	case 'Я': return 52;	//Z	26
    	case 'Ч': return 50;	//X	24
    	case 'С': return 29;	//C	3
    	case 'М': return 48;	//V	22
    	case 'И': return 28;	//B	2
    	case 'Т': return 40;	//N	14
    	case 'Ь': return 39;	//M	13
    	case 'й': return 43;	//Q	17
    	case 'ц': return 39;	//W	23
    	case 'у': return 31;	//E	5
    	case 'к': return 44; 	//R	18
    	case 'е': return 46;	//T	20
    	case 'н': return 51;	//Y	25
    	case 'г': return 47;	//U	21
 //   	case 'ш': return 35;	//I	9
   // 	case 'щ': return 41;	//O	15
    	case 'з': return 42;	//P	16
    	case 'ф': return 27;	//A	1
    	case 'ы': return 45;	//S	19
    	case 'в': return 30;	//D	4
    	case 'а': return 32;	//F	6
    	case 'п': return 33;	//G	7
    	case 'р': return 34;	//H	8
    	case 'о': return 36;	//J	10
    	case 'л': return 37;	//K	11
    	case 'д': return 38;	//L	12
    	case 'я': return 52;	//Z	26
    	case 'ч': return 50;	//X	24;
    	case 'с': return 29;	//C	3
    	case 'м': return 48;	//V	22
    	case 'и': return 28;	//B	2
    	case 'т': return 40;	//N	14
    	case 'ь': return 39;	//M	13 
    }
    return 63;
}//normalCharShort
 
}//ConvertDocKKS=====================================================
