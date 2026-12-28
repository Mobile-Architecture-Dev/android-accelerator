package com.androidaccelerator.p03.ch03;

import android.os.SharedMemory;

/** Questions to a process on the other side. Only for the experiments. */
interface IProbe {
    int pid();
    int callingPid();
    int callingUid();
    String thread();
    void sleep(long ms);
    int size(in byte[] data);
    int keep(in byte[] data, long ms);
    byte[] make(int size);
    int sizeOf(in SharedMemory memory);
    void fail(int kind);
    int stockOf(String cake);
    oneway void note(int number, long ms);
    int[] notes();
    int counter();
    int applicationsCreated();
    oneway void die();
}
