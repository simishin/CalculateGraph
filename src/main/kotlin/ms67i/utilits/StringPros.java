
package ms67i.utilits;

//import static ms67i.utilits.SystemInfo.prnq;

/**
 *
 * @author mishin
 */
public class StringPros {
    public static String arxivInttoStr(int x){
        if( x <1 ) return "";
        String str = String.valueOf(x).trim();
        if( str.length() != 6) String.valueOf(x);
        return str.substring(0, 2)+'-'+str.substring(2)+" ==="+str;
    }//arxivInttoStr
    
    public static String arxivInttoStr(String str){
        if(str.isEmpty()) return "";
        if( str.length() != 6) return str;
        if( str.charAt(0)>'9') return str;
        return str.substring(0, 2)+'-'+str.substring(2)+" ==="+str;
    }
    /**
     * Замена всех символов кроме букв и цифр символом вопроса.
     * Преобразование всех букв в заглавные.
     * @param x произвольный символ
     * @return заглавная буква или цифра или знак вопроса
     */
    public static char normalChar(char x){
        if(( x >= '0' && x <= '9') ||
           ( x >= 'A' && x <= 'Z') ||
           ( x >= 'А' && x <= 'Я') ) return x;
         if( x >= 'а' && x <= 'я') return (char) (x-('а'-'А'));
         if( x >= 'a' && x <= 'z') return (char) (x-('a'-'A'));
         return '?';
    }//normalChar
    /**
     * Сравнение строк с игнарированием регистра и без учета символов,
     * не являющимися буквами или цифрами. 
     * Строки сравниваются с начала, первые символы должны совпадать
     * @param a первая строка
     * @param b вторая строка
     * @return ИСТИНА, если смысл совпал, Короткая строка входит в большую
     */
    public static boolean eqStrgIgnBadge(String a, String b){
        if( a==null || b==null) return false;
        if( a.isEmpty()&& b.isEmpty()) return true;
        if( a.isEmpty() || b.isEmpty()) return false;
        int i=0, j=0;
        char ci,cj;
        while (i< a.length() && j < b.length()) {            
            ci = normalChar(a.charAt(i));            
            if(ci =='?'){ i++; continue; }
            cj = normalChar(b.charAt(j));
            if(cj =='?'){ j++; continue; }
            if(ci != cj) return false;
            i++;
            j++;
        }
        return  true;
    }//equalsStrgIgnoreBadge
    
    /**
     * Сравнение строк с игнарированием регистра и без учета символов,
     * не являющимися буквами или цифрами. 
     * Ищется вхождение строки stencil в строку review.
     * @param review первая строка
     * @param stencil вторая строка (маска)
     * @return ИСТИНА, если stencil содержится целиком в review
     */
    public static boolean rmStrgIgnBadge(String review, String stencil){
        if( review==null || stencil==null) return false;
        if( review.isEmpty() && stencil.isEmpty()) return true;
        if( review.isEmpty() || stencil.isEmpty()) return false;
        int i=0, j=0;
        char ci,cj;
        boolean t=false;
        while (i< review.length() && j < stencil.length()) {
            ci = normalChar(review.charAt(i));
            if(ci =='?'){ i++; continue; }
            cj = normalChar(stencil.charAt(j));
            if(cj =='?'){ j++; continue; }
            
            if(ci == cj){ t=true; i++; j++; continue; }
            if(t) j=0;
            i++;
        }
        return  j == stencil.length();
    }//equalsStrgIgnoreBadge
    /**
     * Поиск в строке информации об номере изменения.
     * @param str искомая строка для анализа
     * @return номер изменения или ноль, если нет или -1б если пустая строка.
     */
    public static int isChange(String str){
        //System.out.println(">"+str);
        if(str == null) return -1;
        if(str.isEmpty()) return -1;
        int i=0, j=0, z=0;
        char ci;
        while (i< str.length()){
            ci = str.charAt(i++);
            if( ci == 'И' || ci== 'и'){ j=1; continue; }
            if(ci == ' ' || ci == '.'){ continue; }
            if(j==0) continue;
                if((ci == 'з' || ci == 'З')&& j==1){ j=2;}
                else if((ci == 'м' || ci == 'М')&& j==2){ j=3;}
                //else if(ci == ' '){ j=4; }
                //else if(ci == '.'){ j=5; }
                else if((j<5)&&( ci >= '0' && ci <= '9')){ z=z*10+ ci - '0'; j=4; }
                else if(j==4) return z;
                else j=0;
            
        } //while
        return z;
    }//isChange
    
    public static String normaliz(String s){
        //очищаю строку от лишних символов
        s=s.trim();
        int length = s.length();
        if( length < 1) return "";
        char[] y = new char[length+1];
        int newLen = 0;
        y[newLen]= s.charAt(newLen++);
        for (int  j = newLen ; j < length; j++) {
            
            char ch=s.charAt(j);
            if(ch < 32 || ch > 'ё') ch=32;
            if ((ch > 32) || (ch==32 && y[newLen-1]>32)) {
                y[newLen] = ch;
                newLen++;
            }
        }//for
        return new String(y, 0, newLen);
    }//normaliz

    /**
     * Нахождение включения в исходную строку другой строки маски
     * с игнарированием регистра и без учета символов,
     * не являющимися буквами или цифрами.
     * Символ означает << $ >> любое количество символов исходной строки
     * Символ означает << & >> любой символов исходной строки
     * @param review исходная строка
     * @param mask маска
     * @return ИСТИНА, если stencil содержится целиком в review
     */
    public static boolean inclusion(String review, String mask){
        if( review==null || mask==null) return false;
        if( review.isEmpty() && mask.isEmpty()) return true;
        if( review.isEmpty() || mask.isEmpty()) return false;
        final int jk = mask.length();
        final int ik = review.length();
        int i=0, j=0;//i-счетчик исходной строки, j-счетчик маски
        char ci,cj='?',ck;
        boolean t=false; // символы совпали
        boolean v=false; // найден символ замещения(
        boolean w=false; //найден символ пропуска до совпадения
        while (i< ik ) {
            if ( j < jk ) {
                ck = mask.charAt(j);
                if (ck == '&') { j++; v = true;
//                    continue; //17
                }
                if (ck == '$') {
                    if ( t ) return true;
                    j++; w = true;
//                    if ( j==jk ) return true;
                    continue; }
                cj=ck;
//                cj = delNoPrnChar(ck);//чтение маски
                if (cj == ' ') { j++;
                    continue; }
            }
            ci=review.charAt(i);
//            ci = delNoPrnChar(review.charAt(i));//чтение исходной строки
            if(ci ==' '){ i++; continue; }
            if(v){ i++; v=false; continue; }

            if(ci == cj){ t=true; w=false; i++; j++; continue; }
            if (w) { i++; continue; }
            if(t) j=0;
            else return false;
            t=false;
//            i++;
        }
        return  ( i == ik && t && j == jk ) || w;
    }//inclusion

    /**
     * Замена не печатаемых символов пробелом.
     * @param x произвольный символ
     * @return
     */
    public static char delNoPrnChar(char x){
        if (x < 32 ) return 32;
        if (x < 128) return x;
        if (x =='ё') return 'ё';
        if (x =='Ё') return 'Ё';
        if (x < 'А') return 32;
        return x;
    }//normalChar

    /**
     * Нахождение включения в исходную строку другой строки маски
     * Символ означает << $ >> любое количество символов исходной строки
     * Символ означает << & >> любой символов исходной строки
     * @param review исходная строка в которой будут убраны не печатаемые символы
     * @param mask маска включая символы $ и & для замены
     * @return порядковый номер первого символа совпадения или -1 при отсутствии
     */
    public static int indexOf(String review, String mask){
        if( review==null || mask==null) return -1;
        if( review.isEmpty() && mask.isEmpty()) return 0;
        if( review.isEmpty() || mask.isEmpty()) return -1;
        final int jk = mask.length();
        final int ik = review.length();
        if (jk > ik) return -1; //маска длиннее исходной строки
        int i=0, j=0;//i-счетчик исходной строки, j-счетчик маски
        int rez=-1;
        int ampr=0; //количество амперсендов
        //пока до конца не ясна задача!!!!
        char ci,cj='?',ck;
        boolean t=false; // символы совпали
        boolean v=false; // найден символ замещения(
        boolean w=false; //найден символ пропуска до совпадения
        while (i< ik ) {
            if ( j < jk ) {
                ck = mask.charAt(j);
                if (ck == '&') {
                    j++;
                    v = true;
                    if (!t) ampr++;
//                    continue;
                }
                if (ck == '$') {
                    if ( t ) return rez-ampr;
//                    if ( j==jk ) return rez-ampr;
                    j++; w = true;
                    continue; }
                cj=ck;
//                cj = delNoPrnChar(ck);//чтение маски
                if (cj == ' ') { j++;
                    continue; }
            }
//            ci = delNoPrnChar(review.charAt(i));//чтение исходной строки
            ci=review.charAt(i);
            if(ci ==' '){ i++; continue; }
            if(v){ i++; v=false; continue; }

            if(ci == cj){
                t=true; rez = rez < 0 ? i : rez;
                w=false; i++; j++; continue;
            }
            rez =-1;
            if (w) { i++; continue; }//пропускаю по баксу
            if(t) j=0;
            else return -2;
            t=false;
//            i++;
        }
        //исходная строка прочитана
        if (( i == ik && t && j == jk ) || w) return rez-ampr;
//        return  ( i == ik && t && j == jk ) || w;
        return -1;
    }//inclusion

    public static int indexOf(String review,int beg, String mask){
        if( review==null || mask==null) return -1;
        if( review.isEmpty() && mask.isEmpty()) return 0;
        if( review.isEmpty() || mask.isEmpty()) return -1;
        final int jk = mask.length();
        final int ik = review.length();
        if (jk > ik) return -1; //маска длиннее исходной строки
        if (beg > ik) return beg;//точка начала выходит за пределы поиска
        int i=0, j=0;//i-счетчик исходной строки, j-счетчик маски
        int rez=-1;
        int ampr=0; //количество амперсендов
        //пока до конца не ясна задача!!!!
        char ci,cj='?',ck;
        boolean t=false; // символы совпали
        boolean v=false; // найден символ замещения(
        boolean w=false; //найден символ пропуска до совпадения
        while (i< ik ) {
            if ( j < jk ) {
                if (i < beg ) continue;//пропускаю пока не достиг точки начала поиска
                ck = mask.charAt(j);
                if (ck == '&') {
                    j++;
                    v = true;
                    if (!t) ampr++;
//                    continue;
                }
                if (ck == '$') {
                    if ( t ) return rez-ampr;
//                    if ( j==jk ) return rez-ampr;
                    j++; w = true;
                    continue; }
                cj=ck;
//                cj = delNoPrnChar(ck);//чтение маски
                if (cj == ' ') { j++;
                    continue; }
            }
//            ci = delNoPrnChar(review.charAt(i));//чтение исходной строки
            ci=review.charAt(i);
            if(ci ==' '){ i++; continue; }
            if(v){ i++; v=false; continue; }

            if(ci == cj){
                t=true; rez = rez < 0 ? i : rez;
                w=false; i++; j++; continue;
            }
            rez =-1;
            if (w) { i++; continue; }//пропускаю по баксу
            if(t) j=0;
            else return -2;
            t=false;
//            i++;
        }
        //исходная строка прочитана
        if (( i == ik && t && j == jk ) || w) return rez-ampr;
//        return  ( i == ik && t && j == jk ) || w;
        return -1;
    }//inclusion
    /**
     *
     * @param review исходная строка
     * @param mask строка маски для определения длинны заменяемого участка
     * @param begChar с какого символа начинать замену, начиная с нуля
     * @param substitution строка на которую маска будез заменена
     * @return
     */
    public static String replace(String review, String mask, int begChar, String substitution){
        if( mask==null ) return "";
        if( mask.isEmpty() ) return "";
        return replace(review, mask.length(),begChar,substitution );
    }
    public static String replace(String review, int jk, int begChar, String substitution){
        if( review==null || substitution==null) return "";
        if( review.isEmpty() || substitution.isEmpty() ) return "";
//        if( review.isEmpty() && mask.isEmpty()) return "";
        final int ik = review.length();
//        final int jk = mask.length();
        final int kk = substitution.length();
        if (jk > ik) return ""; //маска длиннее исходной строки
        final int q = ik+kk-jk+1;
//        assert prnq(begChar+" >"+ik+" "+jk+" "+kk+" ="+q);
        if ( begChar > (ik-jk)) return review;
        char[] rez = new char[q];
        int i=0, j=0, k=0;//i-счетчик исходной строки, j-счетчик маски
        char ci,cj='?',ck;
        boolean t=false; // пробел
        while ( i < begChar && i< ik){
            ci = delNoPrnChar(review.charAt(i));//чтение исходной строки
            i++;
//            if( ci ==' ' )
//                if (t)  continue;
//                else t=true;
//            t=false;
            rez[j]=ci;
            j++;
        }//while
        while (k<kk && j < (q-1) ){
            rez[j] = substitution.charAt(k);
            j++; k++;
        }
        i+=jk;//смещаюсь за длину маски

        t=false;
        while (i<ik){
            ci = delNoPrnChar(review.charAt(i));//чтение исходной строки
            i++;
//            if( ci ==' ' )
//                if (t)  continue;
//                else t=true;
//            t=false;
            rez[j]=ci;
            j++;
        }
//        return Arrays.toString(rez);
        return new String(rez, 0, q-1);
    }//replace

    /**
     * Очистка строки от не печатных символов и двойных пробелов
     * @param s исходная строка
     * @return строка результата
     */
    public static String normal(String s){
        if(s == null) return "";
        if(s.isEmpty()) return "";
        //очищаю строку от лишних символов
        final int ik = s.length();
        char[] rez = new char[ik+1];
        int j=0;
        boolean t=true; // пробел
        char ci;

        for (int i=0; i< ik; i++){
            ci = delNoPrnChar(s.charAt(i));//чтение исходной строки
            if( ci ==' ' ) {
                if (t) continue;
                else t = true;
            }
            else t=false;
            rez[j]=ci;
            j++;
        }
        if (t) j--;
        return new String(rez, 0, j);
    }//normaliz

}//class StringPros
