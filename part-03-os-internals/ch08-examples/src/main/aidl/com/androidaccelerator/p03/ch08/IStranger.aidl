package com.androidaccelerator.p03.ch08;

import com.androidaccelerator.p03.ch08.IDiary;

interface IStranger {
    String whoAreYou();
    String tryToRead(IDiary diary);
    String tryToOpen(String path);
}
