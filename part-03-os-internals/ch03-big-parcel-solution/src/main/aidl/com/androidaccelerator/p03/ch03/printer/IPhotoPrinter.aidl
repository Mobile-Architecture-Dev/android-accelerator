package com.androidaccelerator.p03.ch03.printer;

import android.os.SharedMemory;

interface IPhotoPrinter {
    int pid();
    /** Returns a checksum, so that the caller knows that everything has arrived. */
    long print(in byte[] photo);
    long printShared(in SharedMemory photo);
    /** Paper jam, with smoke. */
    oneway void catchFire();
}
