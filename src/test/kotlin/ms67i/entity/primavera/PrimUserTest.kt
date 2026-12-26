package ms67i.entity.primavera

import ms67i.primavera.entityStr.PrimUser
import org.junit.jupiter.api.Test

class PrimUserTest {
    @Test
    fun formatData() {
        val primUser = PrimUser()
        primUser.seting = "DurationQtyType=QT_Hour\n" +
                "ShowAsPercentage=0\n" +
                "SmallScaleQtyType=QT_Hour\n" +
                "DateFormat=dd'-'mmm'-'yy\n" +
                "CurrencyFormat=US Dollar\n"

//        primUser.seting = "DurationQtyType=QT_Week\n" +
//                "ShowAsPercentage=0\n" +
//                "SmallScaleQtyType=QT_Hour\n" +
//                "DateFormat=dd'.'mm'.'yy\n" +
//                "CurrencyFormat=Рубль\n"

        primUser.formatData()

        println("${primUser.arFrDt.size}");
        for (x in primUser.arFrDt){ print("$x  ")};
        println(" S${primUser.arFrDt.sum()}  ${primUser.typeMonth}")


        val x = "13-Jan-21"
        val y=primUser.translData(x)
        println("$x =>$y")

        val k=44209
        val z=primUser.translData(k)
        println("$k => '$z'")

    }//formatData

}