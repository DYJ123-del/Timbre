package voice.features.bookOverview.paging

/**
 * 追加式分页状态：只做「把新一页并进来」和「判断是否已经到底」，
 * 不发起请求、不持有页面的生命周期。
 *
 * 去重必须发生在写进状态之前：LazyColumn 的 key 一旦重复，Compose 会直接
 * 抛 IllegalArgumentException 崩溃，不能指望渲染层过滤。接口返回重复条目
 * （老源忽略 page、榜单数据有重复集）时，这里把重复项丢掉。
 */
internal data class PagedList<T>(
  val items: List<T> = emptyList(),
  /** 已并入的页数；0 表示还没加载过任何一页。 */
  val page: Int = 0,
  val endReached: Boolean = false,
) {

  val isStarted: Boolean get() = page > 0

  /**
   * 并入一页。
   *
   * 两种情况算到底：
   * - 返回空列表；
   * - 整页都是已存在的条目（服务端忽略 offset，再请求也只会拿到同一批）。
   *
   * 返回条数少于请求的 limit **不算**到底：源的服务端可能把每页条数压到
   * 请求的 limit 之下（番茄畅听的榜单接口每页固定 16 条，无论 limit=30），
   * 短一页就终止会让这类源永远只有一页。真实到底由下一次触底的空页或
   * 全重复页兜底判定，代价是到底后多一次探测请求。
   */
  fun append(
    pageItems: List<T>,
    key: (T) -> String,
  ): PagedList<T> {
    val known = items.mapTo(HashSet(items.size), key)
    val fresh = ArrayList<T>(pageItems.size)
    for (item in pageItems) {
      if (!known.add(key(item))) continue
      fresh += item
    }
    val end = pageItems.isEmpty() || fresh.isEmpty()
    val merged = ArrayList<T>(items.size + fresh.size)
    merged.addAll(items)
    merged.addAll(fresh)
    return PagedList(items = merged, page = page + 1, endReached = end)
  }
}
