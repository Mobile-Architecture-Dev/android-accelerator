package com.androidaccelerator.p03.ch03;

import com.androidaccelerator.p03.ch03.IBakeryCallback;

interface IBakery {
    int order(String cake, int count);
    oneway void orderLater(String cake, IBakeryCallback callback);
}
