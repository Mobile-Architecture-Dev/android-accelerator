package com.androidaccelerator.p01.ch02.s5_realapis;

import com.androidaccelerator.p01.ch02.s2_variance.Animal;
import com.androidaccelerator.p01.ch02.s2_variance.Cat;
import java.util.List;

public final class JavaCaller {
    public static int feedCats(List<Cat> cats) {
        // List<Cat> fits because feedAll takes List<? extends Animal>.
        // ForJavaCallersKt.feedAllExact(cats) would not compile: it takes List<Animal>.
        return ForJavaCallersKt.feedAll(cats);
    }

    public static void storeADogAmongCats() {
        Animal[] animals = new Cat[1];           // legal in Java
        animals[0] = new Animal("Rex");          // ArrayStoreException at runtime
    }
}
