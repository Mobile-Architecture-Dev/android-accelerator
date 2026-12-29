package com.androidaccelerator.p05.ch04

import android.content.Context
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.FrameLayout
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.random.Random
import kotlin.system.measureNanoTime

/** Every list here is 1000 px high. With rows of 200 px, five are visible. */
@RunWith(AndroidJUnit4::class)
class RecyclerClaimsTest {
    @get:Rule val rule = ActivityScenarioRule(HostActivity::class.java)

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun onMain(block: () -> Unit) {
        var error: Throwable? = null
        rule.scenario.onActivity { error = runCatching(block).exceptionOrNull() }
        error?.let { throw it }
    }

    private fun settle(millis: Long = 150) {
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
        Thread.sleep(millis)
        InstrumentationRegistry.getInstrumentation().waitForIdleSync()
    }

    private fun show(view: View, height: Int = 1000) {
        rule.scenario.onActivity { it.setContentView(FrameLayout(it).apply { addView(view, MATCH_PARENT, height) }) }
        settle()
    }

    private fun list(adapter: RecyclerView.Adapter<*>, prefetch: Boolean = false) = RecyclerView(context).apply {
        layoutManager = LinearLayoutManager(context).apply { isItemPrefetchEnabled = prefetch }
        this.adapter = adapter
    }

    private fun report(text: String) = Log.i("Ch04", text).let { }

    @Test fun aFewViewsAreEnoughForAThousandRows() {
        val adapter = CountingAdapter(rows = 1000, rowHeight = 200)
        val list = list(adapter)
        show(list)
        val first = adapter.created
        repeat(100) { onMain { list.scrollBy(0, 200) } }
        settle()
        report("created: $first at first, ${adapter.created} after 100 rows, binds=${adapter.bound.size}")
        assertEquals(5, first)
        assertTrue(adapter.created <= 10)
    }

    @Test fun twoRowsComeBackWithoutABind() {
        val adapter = CountingAdapter(rows = 100, rowHeight = 200)
        val list = list(adapter)
        show(list)
        onMain { list.scrollBy(0, 400) }              // rows 0 and 1 leave
        adapter.reset()
        onMain { list.scrollBy(0, -400) }
        assertEquals("They were still in mCachedViews", emptyList<Int>(), adapter.bound)

        onMain { repeat(4) { list.scrollBy(0, 200) } }  // rows 0 to 3 leave
        adapter.reset()
        onMain { repeat(4) { list.scrollBy(0, -200) } }
        report("four rows back: bound=${adapter.bound} created=${adapter.created}")
        assertEquals("The last two come from the cache, the others from the pool", listOf(1, 0), adapter.bound)
        assertEquals(0, adapter.created)
    }

    @Test fun notifyDataSetChangedThrowsViewsAway() {
        val adapter = CountingAdapter(rows = 100, rowHeight = 100)       // ten are visible
        val list = list(adapter)
        show(list)
        adapter.reset()
        onMain { adapter.notifyDataSetChanged() }
        settle()
        report("notifyDataSetChanged: created=${adapter.created} bound=${adapter.bound.size}")
        assertEquals("The pool only keeps five per type", 5, adapter.created)
        assertEquals(10, adapter.bound.size)
    }

    @Test fun withStableIdsTheViewsStay() {
        val adapter = CountingAdapter(rows = 100, rowHeight = 100, stableIds = true)
        val list = list(adapter)
        show(list)
        adapter.reset()
        onMain { adapter.notifyDataSetChanged() }
        settle()
        report("with stable IDs: created=${adapter.created} bound=${adapter.bound.size}")
        assertEquals(0, adapter.created)
        assertEquals("They're bound again anyway", 10, adapter.bound.size)
    }

    @Test fun oneChangedItemIsOneBind() {
        val adapter = CountingAdapter(rows = 100, rowHeight = 100)
        val list = list(adapter)
        show(list)
        adapter.reset()
        onMain { adapter.notifyItemChanged(3) }
        settle()
        report("notifyItemChanged: created=${adapter.created} bound=${adapter.bound}")
        // Row 10 is just outside. The list lays it out as well, to be ready for an animation.
        assertEquals(listOf(10, 3), adapter.bound)
        assertEquals("One view for row 10, and one because the old row 3 fades out while the new one fades in", 2, adapter.created)
    }

    private fun showOrders(adapter: OrderAdapter): RecyclerView {
        val list = list(adapter)
        onMain { adapter.submitList(listOf(Order(1, "Soup", 10), Order(2, "Pasta", 12), Order(3, "Cake", 3))) }
        show(list)
        adapter.log.clear()
        return list
    }

    private fun OrderAdapter.submitAndWait(orders: List<Order>) {
        onMain { submitList(orders) }
        settle(400)
    }

    @Test fun aPayloadKeepsTheView() {
        val adapter = OrderAdapter()
        showOrders(adapter)
        adapter.submitAndWait(listOf(Order(1, "Soup", 9), Order(2, "Pasta", 12), Order(3, "Cake", 3)))
        assertEquals(listOf("only the time of 1"), adapter.log)
    }

    @Test fun withoutAPayloadThereIsAFullBind() {
        val adapter = OrderAdapter(object : DiffUtil.ItemCallback<Order>() {
            override fun areItemsTheSame(oldItem: Order, newItem: Order) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Order, newItem: Order) = oldItem == newItem
        })
        showOrders(adapter)
        adapter.submitAndWait(listOf(Order(1, "Soup", 9), Order(2, "Pasta", 12), Order(3, "Cake", 3)))
        assertEquals(listOf("create", "bind 1"), adapter.log)
    }

    @Test fun aMoveIsNoBind() {
        val adapter = OrderAdapter()
        showOrders(adapter)
        adapter.submitAndWait(listOf(Order(3, "Cake", 3), Order(1, "Soup", 10), Order(2, "Pasta", 12)))
        assertEquals(emptyList<String>(), adapter.log)
    }

    @Test fun theSameListAgainDoesNothing() {
        val adapter = OrderAdapter()
        val list = list(adapter)
        val orders = mutableListOf(Order(1, "Soup", 10))
        onMain { adapter.submitList(orders) }
        show(list)
        adapter.log.clear()
        orders += Order(2, "Pasta", 12)
        adapter.submitAndWait(orders)                         // the same object: nothing happens
        report("same list: itemCount=${adapter.itemCount} children=${list.childCount} log=${adapter.log}")
        assertEquals(1, list.childCount)
        assertEquals(emptyList<String>(), adapter.log)
    }

    private class LayoutCounter(context: Context) : FrameLayout(context) {
        var measures = 0
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            measures++
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        }
    }

    @Test fun fixedSizeSavesTheParentFromMeasuring() {
        fun parentMeasures(fixed: Boolean): Int {
            val adapter = CountingAdapter(rows = 100, rowHeight = 100)
            val list = list(adapter).apply { setHasFixedSize(fixed) }
            val parent = LayoutCounter(context).apply { addView(list, MATCH_PARENT, MATCH_PARENT) }
            show(parent)
            parent.measures = 0
            onMain { adapter.notifyItemInserted(0) }
            settle()
            return parent.measures
        }
        val fixed = parentMeasures(true)
        val normal = parentMeasures(false)
        report("parent measures: fixed=$fixed normal=$normal")
        assertEquals(0, fixed)
        assertTrue(normal > 0)
    }

    @Test fun aListInAScrollViewRecyclesNothing() {
        val adapter = CountingAdapter(rows = 300, rowHeight = 100)
        val scroll = NestedScrollView(context).apply { addView(list(adapter), MATCH_PARENT, WRAP_CONTENT) }
        show(scroll)
        report("in a NestedScrollView: created=${adapter.created}")
        assertEquals("All of them", 300, adapter.created)
    }

    @Test fun prefetchBindsTheNextRowEarly() {
        fun lastBound(prefetch: Boolean): Pair<Int, Int> {
            val adapter = CountingAdapter(rows = 100, rowHeight = 200)
            val list = list(adapter, prefetch)
            show(list)
            onMain { list.smoothScrollBy(0, 50) }        // row 5 is visible now
            settle(700)
            return (list.layoutManager as LinearLayoutManager).findLastVisibleItemPosition() to adapter.bound.max()
        }
        report("last visible to last bound: without=${lastBound(false)} with=${lastBound(true)}")
        assertEquals(5 to 5, lastBound(false))
        assertEquals(5 to 6, lastBound(true))
    }

    /** Rows that contain lists themselves. */
    private class ShelfAdapter(private val pool: RecyclerView.RecycledViewPool?) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
        val books = CountingAdapter(rows = 30, rowHeight = 200)
        override fun getItemCount() = 50
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val inner = RecyclerView(parent.context).apply {
                layoutParams = RecyclerView.LayoutParams(MATCH_PARENT, 200)
                layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false).apply { recycleChildrenOnDetach = true }
                pool?.let { setRecycledViewPool(it) }
            }
            return object : RecyclerView.ViewHolder(inner) {}
        }
        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            (holder.itemView as RecyclerView).swapAdapter(Books(books), true)
        }
        private class Books(private val counter: CountingAdapter) : RecyclerView.Adapter<TextHolder>() {
            override fun getItemCount() = counter.itemCount
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
                counter.onCreateViewHolder(parent, viewType).also { it.text.layoutParams = RecyclerView.LayoutParams(300, 200) }
            override fun onBindViewHolder(holder: TextHolder, position: Int) = counter.onBindViewHolder(holder, position)
        }
    }

    @Test fun aSharedPoolSavesInnerViews() {
        fun created(pool: RecyclerView.RecycledViewPool?): Int {
            val adapter = ShelfAdapter(pool)
            val list = list(adapter)
            show(list)
            repeat(20) { onMain { list.scrollBy(0, 200) } }
            settle()
            return adapter.books.created
        }
        val own = created(null)
        val shared = created(RecyclerView.RecycledViewPool().apply { setMaxRecycledViews(0, 20) })
        report("inner views: own pools=$own shared pool=$shared")
        assertTrue(shared < own)
    }

    @Test fun whatADiffCosts() {
        val random = Random(1)
        val old = List(1000) { Order(it.toLong(), "Dish $it", 10) }
        val few = old.toMutableList().apply { repeat(20) { removeAt(random.nextInt(size)) } }
        val shuffled = old.shuffled(random)
        fun millis(new: List<Order>): Double {
            val callback = object : DiffUtil.Callback() {
                override fun getOldListSize() = old.size
                override fun getNewListSize() = new.size
                override fun areItemsTheSame(a: Int, b: Int) = old[a].id == new[b].id
                override fun areContentsTheSame(a: Int, b: Int) = old[a] == new[b]
            }
            repeat(3) { DiffUtil.calculateDiff(callback) }
            return List(5) { measureNanoTime { DiffUtil.calculateDiff(callback) } / 1_000_000.0 }.sorted()[2]
        }
        val a = millis(few)
        val b = millis(shuffled)
        report("diff of 1000: 20 removed=%.1f ms, shuffled=%.1f ms".format(a, b))
        assertTrue(b > a)
    }
}
