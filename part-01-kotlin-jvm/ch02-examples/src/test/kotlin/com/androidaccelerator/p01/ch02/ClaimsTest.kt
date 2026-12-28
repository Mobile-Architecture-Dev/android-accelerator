package com.androidaccelerator.p01.ch02

import com.androidaccelerator.p01.ch02.s1_generics.Cached
import com.androidaccelerator.p01.ch02.s1_generics.Message
import com.androidaccelerator.p01.ch02.s1_generics.describeLoose
import com.androidaccelerator.p01.ch02.s1_generics.isSortedAscending
import com.androidaccelerator.p01.ch02.s1_generics.mergeNewest
import com.androidaccelerator.p01.ch02.s1_generics.orElse
import com.androidaccelerator.p01.ch02.s1_generics.valueOr
import com.androidaccelerator.p01.ch02.s2_variance.Animal
import com.androidaccelerator.p01.ch02.s2_variance.Box
import com.androidaccelerator.p01.ch02.s2_variance.Cat
import com.androidaccelerator.p01.ch02.s2_variance.CatShelter
import com.androidaccelerator.p01.ch02.s2_variance.Dog
import com.androidaccelerator.p01.ch02.s2_variance.GeneralVet
import com.androidaccelerator.p01.ch02.s2_variance.Shelter
import com.androidaccelerator.p01.ch02.s2_variance.Vet
import com.androidaccelerator.p01.ch02.s2_variance.clearAll
import com.androidaccelerator.p01.ch02.s2_variance.describe
import com.androidaccelerator.p01.ch02.s2_variance.move
import com.androidaccelerator.p01.ch02.s2_variance.moveAll
import com.androidaccelerator.p01.ch02.s3_erasure.TypeRef
import com.androidaccelerator.p01.ch02.s3_erasure.buggy.firstOrderLabel
import com.androidaccelerator.p01.ch02.s3_erasure.total
import com.androidaccelerator.p01.ch02.s4_reified.Banner
import com.androidaccelerator.p01.ch02.s4_reified.EventLog
import com.androidaccelerator.p01.ch02.s4_reified.Post
import com.androidaccelerator.p01.ch02.s4_reified.castOrNull
import com.androidaccelerator.p01.ch02.s4_reified.findBanner
import com.androidaccelerator.p01.ch02.s4_reified.typeName
import com.androidaccelerator.p01.ch02.s5_realapis.EventStream
import com.androidaccelerator.p01.ch02.s5_realapis.JavaCaller
import com.androidaccelerator.p01.ch02.s5_realapis.Observer
import com.androidaccelerator.p01.ch02.s5_realapis.catNames
import com.androidaccelerator.p01.ch02.s5_realapis.sortCats
import java.lang.reflect.InvocationTargetException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking

/** Checks the outputs and crashes that chapter 1.2 promises. */
class ClaimsTest {
    @Test
    fun `1_2_1 generic classes, constraints and nullability`() {
        assertEquals("new", Cached("old", savedAtMs = 0).valueOr("new", nowMs = 100, maxAgeMs = 50))
        assertTrue(listOf(1, 2, 2, 5).isSortedAscending())
        val merged = mergeNewest(listOf(Message("a", 1), Message("b", 9)), listOf(Message("a", 5)))
        assertEquals(listOf(Message("a", 5), Message("b", 9)), merged)
        assertEquals("length 4", describeLoose(null))               // "null" has 4 letters
        val missing: String? = null
        assertEquals("guest", missing.orElse("guest"))
    }

    @Test
    fun `1_2_2 variance`() {
        val shelter: Shelter<Animal> = CatShelter()
        val vet: Vet<Cat> = GeneralVet()
        assertEquals("Miso", shelter.adopt().name)
        assertEquals("Miso is fine", vet.treat(Cat("Miso")))

        val animalBox = Box<Animal>(Dog("Rex"))
        move(from = Box(Cat("Miso")), to = animalBox)
        assertEquals("Miso", animalBox.content.name)

        val animals = mutableListOf<Animal>()
        moveAll(mutableListOf(Cat("Miso"), Cat("Luna")), animals)
        assertEquals(2, animals.size)
        assertEquals("2 items, first: 7", describe(listOf(7, "x")))
        clearAll(listOf(animals))
        assertEquals(0, animals.size)
    }

    @Test
    fun `1_2_2 a forced cast lets a dog into the list of cats`() {
        val cats = mutableListOf(Cat("Miso"))
        @Suppress("UNCHECKED_CAST")
        val animals = cats as MutableList<Animal>
        animals.add(Dog("Rex"))                                     // no crash here
        assertEquals(2, cats.size)
        assertFailsWith<ClassCastException> { cats[1].purr() }      // the crash is here
    }

    @Test
    fun `1_2_3 the type argument is gone at runtime`() {
        val strings: Any = arrayListOf("a")
        val numbers: Any = arrayListOf(1)
        assertSame<Class<*>>(strings.javaClass, numbers.javaClass)
        assertEquals(3.0, total(listOf(1.0, 2.0)))
        assertEquals(3, total(listOf(1, 2)))
        assertEquals("java.util.List<? extends java.lang.String>", object : TypeRef<List<String>>() {}.type.toString())
    }

    @Test
    fun `1_2_3 an unchecked cast crashes far from its cause`() {
        val values = mapOf("orderIds" to listOf(7, 8))
        val e = assertFailsWith<ClassCastException> {
            firstOrderLabel(com.androidaccelerator.p01.ch02.s3_erasure.buggy.ScreenArgs(values))
        }
        assertEquals("firstOrderLabel", e.stackTrace.first().methodName)   // not in get()

        val fixed = com.androidaccelerator.p01.ch02.s3_erasure.fixed.ScreenArgs(values)
        val clear = assertFailsWith<IllegalArgumentException> { fixed.stringList("orderIds") }
        assertEquals("orderIds: expected strings, found 7", clear.message)
        assertNull(fixed.stringList("missing"))
    }

    @Test
    fun `1_2_4 reified checks the class, not its type arguments`() {
        assertNull("text".castOrNull<Int>())
        assertEquals(Banner("u"), findBanner(listOf(Post("hi"), Banner("u"))))
        assertIs<List<String>>(listOf(1).castOrNull<List<String>>())       // passes: only List is checked
        assertTrue(typeName<List<String>>().startsWith("java.util.List<java.lang.String>"))
        assertEquals(listOf(Post("hi")), EventLog(listOf(Post("hi"), 3)).ofType<Post>())
    }

    @Test
    fun `1_2_4 calling a reified function without the compiler's help fails`() {
        val method = Class.forName("com.androidaccelerator.p01.ch02.s4_reified.ReifiedKt")
            .getDeclaredMethod("castOrNull", Any::class.java)
        val e = assertFailsWith<InvocationTargetException> { method.invoke(null, "text") }
        assertIs<UnsupportedOperationException>(e.cause)
    }

    @Test
    fun `1_2_5 variance in real APIs`() = runBlocking {
        assertEquals(listOf("Miso", "Luna"), catNames(flowOf(Cat("Miso"), Cat("Luna"))))
        assertEquals(listOf("Luna", "Miso"), sortCats(listOf(Cat("Miso"), Cat("Luna"))).map { it.name })

        val cats = object : EventStream<Cat> {
            override fun observe(observer: Observer<Cat>) = observer.onEvent(Cat("Miso"))
        }
        val seen = mutableListOf<String>()
        val animals: EventStream<Animal> = cats
        animals.observe { seen += it.name }
        assertEquals(listOf("Miso"), seen)
    }

    @Test
    fun `1_2_5 Java sees wildcards`() {
        val methods = Class.forName("com.androidaccelerator.p01.ch02.s5_realapis.ForJavaCallersKt")
            .declaredMethods.associate { it.name to it }
        val animal = Animal::class.java.name
        fun parameter(name: String) = methods.getValue(name).genericParameterTypes.single().toString()
        assertEquals("java.util.List<? extends $animal>", parameter("feedAll"))
        assertEquals("java.util.List<$animal>", parameter("feedAllExact"))
        assertEquals("java.util.List<java.lang.String>", parameter("rename"))       // String is final
        assertEquals("java.util.List<$animal>", parameter("addTo"))                 // invariant
        assertEquals("java.util.List<$animal>", methods.getValue("rescued").genericReturnType.toString())
        assertEquals(1, JavaCaller.feedCats(listOf(Cat("Miso"))))
        assertFailsWith<ArrayStoreException> { JavaCaller.storeADogAmongCats() }
    }
}
