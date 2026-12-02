package ms67i.exzample;

import ms67i.KotlinClass;
import ms67i.KotlinFunKt;
import ms67i.KotlinObject;

public class exzample {
    public void test(){
        KotlinObject.prnit();// @JvmStatic in file
        KotlinObject.INSTANCE.prnitv();// is not  @JvmStatic in file
        KotlinFunKt.prn();
        new KotlinClass().pr();//создание объекта и вызов его функции
        KotlinFunKt.runtimeTest();
        System.out.println("------------------------------");
        KotlinFunKt.callExecute();

        System.out.println("+++");
    }
}
