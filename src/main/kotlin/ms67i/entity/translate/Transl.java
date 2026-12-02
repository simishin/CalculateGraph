package ms67i.entity.translate;

/**
 * замена класса Pair<String,String>
 * @author User
 */

public class Transl implements Cloneable{
    private String  key;
    private String  value;

    public Transl() {
    }

    public Transl(String key, String value) {
        this.key = key;
        this.value = value;
    }

    @Override
    public Object clone() throws CloneNotSupportedException {
        return new Transl(this.getKey(), this.getValue());
    }

    public String getKey() { return key; }
    public void setKey(String key) {this.key = key;}
    public String getValue() { return value; }
    public void setValue(String value) { this.value = value; }

    @Override
    public boolean equals(Object obj) {
        if( obj == null ) return false;
        if( !(obj instanceof Transl) ) return false;        
        Transl x =  (Transl) obj;
        return this.key.equals(x.key) && this.value.equals(x.value);
    }
    public void print(String str){
        System.out.println(str+" >"+this.key+":"+this.value+";");
    }
}//Transl
