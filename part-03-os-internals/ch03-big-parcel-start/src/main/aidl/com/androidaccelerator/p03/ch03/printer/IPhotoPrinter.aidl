package com.androidaccelerator.p03.ch03.printer;

import android.os.SharedMemory;

interface IPhotoPrinter {
    int pid();
    /** Returns a checksum, so that the caller knows that everything has arrived. */
    long print(in byte[] photo);
    // Step 3: a second method for big photos
    /** Paper jam, with smoke. */
    oneway void catchFire();
}
