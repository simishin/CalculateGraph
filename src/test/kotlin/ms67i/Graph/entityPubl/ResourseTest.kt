package ms67i.Graph.entityPubl

import ms67i.Primavera.PrimStringToInt.lstResurs
import ms67i.Primavera.PrimStringToInt.putListResourceTitle
import ms67i.Primavera.PrimStringToInt.putResourseAndSet
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class ResourseTest {
    @Test
    fun isEQandSET() {
        var a = Resourse(IdTree("Anm",-1,-1,"Atl",-1))
        var b = IdTree("Anm",-1,-1,"Atl",-1)
        assertFalse { a.isEQandSET(b) }
        a = Resourse(IdTree("Anm",-1,-1,"Atl",7))
        assertTrue { a.isEQandSET(b) }
        b = IdTree("Anm",-1,-1,"Btl",-1)
        assertTrue { a.isEQandSET(b) }
        a = Resourse(IdTree("Anm",-1,-1,"",7))
        assertTrue { a.isEQandSET(b) }
        println("\t=> '${a.idt.name}' '${a.idt.title}'")
        a = Resourse(IdTree("",-1,-1,"Atl",7))
        assertFalse { a.isEQandSET(b) }
        a = Resourse(IdTree("",-1,-1,"Btl",7))
        assertTrue { a.isEQandSET(b) }
        println("\t=> '${a.idt.name}' '${a.idt.title}' ${b.id}")
        a = Resourse(IdTree("Anm",-1,-1,"Atl",7))
        b = IdTree("Bnm",-1,-1,"Btl",-1)
        assertFalse { a.isEQandSET(b) }
        b = IdTree("Bnm",-1,-1,"Atl",-1)
        assertFalse { a.isEQandSET(b) }
        b = IdTree("Anm",-1,-1,"Btl",-1)
        assertTrue { a.isEQandSET(b) }
        b = IdTree("",-1,-1,"Atl",-1)
        assertTrue { a.isEQandSET(b) }
    }//isEQandSET

    @Test
    fun putListResourceTest(){
        lstResurs.clear()
        assertEquals(-2,        putListResourceTitle(""))
        var a = Resourse(IdTree("Anm",-1,-1,"Atl",7))
        lstResurs.add(a)
        putListResourceTitle("Atl")
        putListResourceTitle(",  Btl")
//        putListResourceTitle("Ctl  ,")
//        putListResourceTitle("Semion, vasiz-3, vasia-2, sde")

        putResourseAndSet("Bname","Btl")
        println("")
        for (e in lstResurs) println(e)
    }

}//ResourseTest