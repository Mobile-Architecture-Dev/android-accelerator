package com.androidaccelerator.p04.ch04

import android.os.Bundle
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.commit
import androidx.fragment.app.commitNow
import androidx.lifecycle.MutableLiveData
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

class HostActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(androidx.appcompat.R.style.Theme_AppCompat)
        factory?.let { supportFragmentManager.fragmentFactory = it }
        super.onCreate(savedInstanceState)
    }
    companion object { var factory: ShopFragmentFactory? = null }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FragmentClaimsTest {
    private val controller = Robolectric.buildActivity(HostActivity::class.java).setup()
    private val manager = controller.get().supportFragmentManager
    private fun idle() = shadowOf(Looper.getMainLooper()).idle()
    private fun show(fragment: Fragment, back: Boolean = false) {
        manager.commit { setReorderingAllowed(true); replace(android.R.id.content, fragment); if (back) addToBackStack(null) }; idle()
    }
    private fun goBack() { manager.popBackStack(); idle() }

    @Test fun `in the back stack, the view dies and the fragment lives`() {
        val diary = TwoLivesFragment.diary.apply { clear() }
        show(TwoLivesFragment())
        assertEquals(listOf("onAttach", "onCreate", "fragment ON_CREATE", "onCreateView", "onViewCreated", "view ON_CREATE"), diary)
        diary.clear(); show(Fragment(), back = true)
        assertEquals(listOf("view ON_DESTROY", "onDestroyView"), diary)
        diary.clear(); goBack()
        assertEquals(listOf("onCreateView", "onViewCreated", "view ON_CREATE"), diary)
        diary.clear(); show(Fragment())
        assertEquals(listOf("view ON_DESTROY", "onDestroyView", "fragment ON_DESTROY", "onDestroy", "onDetach"), diary)
    }

    private fun updatesAfterThreeVisits(cart: CartFragment, count: MutableLiveData<Int>): Int {
        show(cart); repeat(2) { show(Fragment(), back = true); goBack() }
        val before = cart.updates; count.value = 5; idle()
        return cart.updates - before
    }
    @Test fun `observing with this - one change, three calls`() { val c = MutableLiveData(1); assertEquals(3, updatesAfterThreeVisits(BuggyCartFragment(c), c)) }
    @Test fun `observing with the view - one change, one call`() { val c = MutableLiveData(1); assertEquals(1, updatesAfterThreeVisits(FixedCartFragment(c), c)) }

    @Test fun `the binding keeps dead views`() {
        val leaky = LeakyProfileFragment(); show(leaky); show(Fragment(), back = true)
        assertNull(leaky.view); assertNotNull(leaky.binding.root)
        val clean = CleanProfileFragment(); show(clean); show(Fragment(), back = true)
        assertFalse(clean.holdsViews())
    }

    @Test fun `a view scoped value goes with the view`() {
        val fragment = CleanProfileFragment(); show(fragment)
        val scoped = ViewScoped { it }
        assertSame(fragment.requireView(), scoped.getValue(fragment, ::controller))
        show(Fragment(), back = true); assertTrue(scoped.isEmpty())
    }

    @Test fun `commit waits, commitNow doesn't`() {
        val later = Fragment(); manager.commit { add(later, "later") }
        assertFalse(later.isAdded); idle(); assertTrue(later.isAdded)
        val now = Fragment(); manager.commitNow { add(now, "now") }; assertTrue(now.isAdded)
        val error = assertThrows(IllegalStateException::class.java) { manager.commitNow { add(Fragment(), "x"); addToBackStack(null) } }
        println("commitNow with the back stack: ${error.message}")
    }

    @Test fun `commit after the state was saved`() {
        val state = Bundle(); controller.pause().stop().saveInstanceState(state)
        val error = assertThrows(IllegalStateException::class.java) { manager.commit { add(Fragment(), "late") } }
        assertEquals("Can not perform this action after onSaveInstanceState", error.message)
        manager.commit(allowStateLoss = true) { add(Fragment(), "lost") }; idle()
        assertNotNull(manager.findFragmentByTag("lost"))
        val next = Robolectric.buildActivity(HostActivity::class.java).setup(state)
        assertNull("nobody remembers it after process death", next.get().supportFragmentManager.findFragmentByTag("lost"))
    }

    @Test fun `a result finds the new fragment after a rebuild`() {
        manager.commitNow { add(ProductFragment(), "product"); add(SizePickerFragment(), "picker") }
        controller.recreate()
        val rebuilt = controller.get().supportFragmentManager
        (rebuilt.findFragmentByTag("picker") as SizePickerFragment).pick("M"); idle()
        assertEquals("M", (rebuilt.findFragmentByTag("product") as ProductFragment).size)
    }

    @Test fun `a constructor with parameters needs a factory`() {
        manager.commitNow { add(PriceFragment(PriceFormatter("$")), "price") }
        val state = Bundle(); controller.pause().stop().saveInstanceState(state)
        val error = assertThrows(RuntimeException::class.java) { Robolectric.buildActivity(HostActivity::class.java).setup(state.deepCopy()) }
        println("without a factory: ${generateSequence<Throwable>(error) { it.cause }.map { it.toString() }.toList()}")
        HostActivity.factory = ShopFragmentFactory(PriceFormatter("€"))
        try {
            val next = Robolectric.buildActivity(HostActivity::class.java).setup(state).get()
            assertEquals("€", (next.supportFragmentManager.findFragmentByTag("price") as PriceFragment).formatter.symbol)
        } finally { HostActivity.factory = null }
    }
}
