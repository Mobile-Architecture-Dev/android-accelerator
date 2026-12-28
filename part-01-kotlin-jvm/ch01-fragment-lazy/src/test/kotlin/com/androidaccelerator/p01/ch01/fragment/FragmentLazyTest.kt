package com.androidaccelerator.p01.ch01.fragment

import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class FragmentLazyTest {
    /** Opens the fragment, goes forward and comes back, then returns the title that's on screen. */
    private fun titleAfterComingBack(fragment: Fragment): String {
        val activity = Robolectric.buildActivity(FragmentActivity::class.java).setup().get()
        val manager = activity.supportFragmentManager
        manager.beginTransaction().add(android.R.id.content, fragment).commit()
        manager.executePendingTransactions()
        manager.beginTransaction().replace(android.R.id.content, Fragment()).addToBackStack(null).commit()
        manager.executePendingTransactions()
        manager.popBackStackImmediate()
        return fragment.requireView().findViewById<TextView>(R.id.title).text.toString()
    }

    @Test
    fun `lazy view reference updates a view nobody can see`() {
        assertEquals("", titleAfterComingBack(BuggyOrderFragment()))
    }

    @Test
    fun `looking the view up again updates the new view`() {
        assertEquals("Order", titleAfterComingBack(FixedOrderFragment()))
    }
}
