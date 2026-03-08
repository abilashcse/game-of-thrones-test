package com.abilash.gotcharacters.domain.model

/**
 * Result of a single page from a paginated source.
 * @param items Items for this page.
 * @param hasNext Whether more pages are available.
 */
data class PageResult<T>(
    val items: List<T>,
    val hasNext: Boolean,
)
