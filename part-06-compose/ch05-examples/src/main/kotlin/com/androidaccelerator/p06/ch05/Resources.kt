package com.androidaccelerator.p06.ch05

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

@Composable
fun Greeting(name: String, mails: Int) {
    Column(Modifier.padding(start = dimensionResource(R.dimen.page_margin))) {
        Text(stringResource(R.string.hello, name), Modifier.testTag("hello"))
        Text(pluralStringResource(R.plurals.new_mails, mails, mails))      // once to choose, once to print
    }
}
