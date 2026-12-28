package com.androidaccelerator.p03.ch05

import dalvik.system.DexClassLoader
import kotlin.reflect.full.memberProperties
import kotlin.reflect.full.primaryConstructor

data class Cake(val name: String, val layers: Int)

fun direct() = Cake("plum", 2)

/** Only names. The runtime has to look everything up. */
fun withJavaReflection(): Any =
    Class.forName("com.androidaccelerator.p03.ch05.Cake")
        .getConstructor(String::class.java, Int::class.java)
        .newInstance("plum", 2)

/** Knows about Kotlin: nullability, default values, properties. So it has to unpack @Metadata first. */
fun withKotlinReflection(): Cake {
    val create = Cake::class.primaryConstructor!!
    return create.callBy(create.parameters.associateWith { if (it.name == "name") "plum" else 2 })
}

fun propertyNames() = Cake::class.memberProperties.map { it.name }

/** The same class from the same APK, loaded a second time. */
fun cakeFromAnotherLoader(apk: String): Class<*> =
    DexClassLoader(apk, null, null, Any::class.java.classLoader).loadClass("com.androidaccelerator.p03.ch05.Cake")
