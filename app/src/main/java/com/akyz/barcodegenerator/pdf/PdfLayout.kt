package com.akyz.barcodegenerator.pdf

/** Geometría de la página en puntos PDF (1/72 de pulgada). Tamaño Carta, dos columnas. */
object PdfLayout {
    const val PAGE_WIDTH = 612
    const val PAGE_HEIGHT = 792
    const val MARGIN = 36f
    const val COLUMN_GAP = 18f
    const val COLUMNS = 2
    const val ROWS = 6
    const val PER_PAGE = COLUMNS * ROWS
    const val CELL_WIDTH = (PAGE_WIDTH - 2 * MARGIN - COLUMN_GAP) / COLUMNS
    const val FOOTER_HEIGHT = 24f
    const val CELL_HEIGHT = (PAGE_HEIGHT - 2 * MARGIN - FOOTER_HEIGHT) / ROWS
    const val BAR_TOP = 12f
    const val BAR_HEIGHT = 60f
    const val TEXT_SIZE = 11f
    const val TEXT_BASELINE = BAR_TOP + BAR_HEIGHT + 16f

    /** Módulo máximo (~0.5 mm) para que las series cortas no queden desproporcionadas. */
    const val MAX_MODULE_WIDTH = 1.4f

    data class Cell(val page: Int, val left: Float, val top: Float)

    fun pageCount(items: Int): Int = (items + PER_PAGE - 1) / PER_PAGE

    /** Orden de lectura: izquierda a derecha y de arriba abajo. */
    fun cell(index: Int): Cell {
        val position = index % PER_PAGE
        return Cell(
            page = index / PER_PAGE,
            left = MARGIN + (position % COLUMNS) * (CELL_WIDTH + COLUMN_GAP),
            top = MARGIN + (position / COLUMNS) * CELL_HEIGHT,
        )
    }

    fun moduleWidth(totalModules: Int): Float = minOf(CELL_WIDTH / totalModules, MAX_MODULE_WIDTH)
}
