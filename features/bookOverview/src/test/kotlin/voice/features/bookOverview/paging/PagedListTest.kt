package voice.features.bookOverview.paging

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PagedListTest {

  private fun keyOf(value: String): String = value

  @Test
  fun `a full page keeps the list open`() {
    val state = PagedList<String>().append(listOf("a", "b", "c"), key = ::keyOf)

    assertEquals(listOf("a", "b", "c"), state.items)
    assertEquals(1, state.page)
    assertFalse(state.endReached)
  }

  @Test
  fun `a short page keeps the list open`() {
    // 番茄榜单接口每页固定 16 条，而应用请求 limit=30：短一页不等于到底，
    // 否则这类源永远只有一页。真实到底由下一次的空页或全重复页兜底。
    val state = PagedList<String>().append(listOf("a", "b"), key = ::keyOf)

    assertFalse(state.endReached)
  }

  @Test
  fun `an empty page ends the list`() {
    val state = PagedList<String>().append(emptyList(), key = ::keyOf)

    assertEquals(1, state.page)
    assertTrue(state.endReached)
  }

  @Test
  fun `duplicates across pages are dropped before they reach the list`() {
    val first = PagedList<String>().append(listOf("a", "b", "c"), key = ::keyOf)
    val second = first.append(listOf("c", "d", "e"), key = ::keyOf)

    assertEquals(listOf("a", "b", "c", "d", "e"), second.items)
    assertEquals(2, second.page)
    assertFalse(second.endReached)
  }

  @Test
  fun `a page that is entirely duplicate stops the list`() {
    val first = PagedList<String>().append(listOf("a", "b", "c"), key = ::keyOf)
    val second = first.append(listOf("a", "b", "c"), key = ::keyOf)

    assertEquals(listOf("a", "b", "c"), second.items)
    assertTrue(second.endReached)
  }

  @Test
  fun `order of loaded pages is preserved`() {
    var state = PagedList<String>()
    state = state.append(listOf("1", "2"), key = ::keyOf)
    state = state.append(listOf("3", "4"), key = ::keyOf)
    state = state.append(listOf("5"), key = ::keyOf)

    assertEquals(listOf("1", "2", "3", "4", "5"), state.items)
    assertEquals(3, state.page)
    assertFalse(state.endReached)
  }
}
