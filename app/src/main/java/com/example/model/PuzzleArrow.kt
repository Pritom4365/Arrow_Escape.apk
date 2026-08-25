package com.example.model

data class PuzzleArrow(
    val id: Int,
    val path: List<GridCell>, // Ordered from tail to head
    val direction: Direction  // Exit / pointing direction from head
) {
    val head: GridCell get() = path.last()
    val tail: GridCell get() = path.first()
    val length: Int get() = path.size

    init {
        require(path.size >= 2) { "An arrow path must contain at least 2 cells" }
    }
}
