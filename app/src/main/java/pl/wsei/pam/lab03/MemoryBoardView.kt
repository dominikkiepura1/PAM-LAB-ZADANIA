package pl.wsei.pam.lab03

import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.ImageButton
import pl.wsei.pam.lab01.R
import java.util.Stack

class MemoryBoardView(
    private val gridLayout: GridLayout,
    private val cols: Int,
    private val rows: Int
) {

    private val tiles: MutableMap<String, Tile> = mutableMapOf()

    private val icons: List<Int> = listOf(
        R.drawable.baseline_add_call_24,
        R.drawable.baseline_air_24,
        R.drawable.baseline_alternate_email_24,
        R.drawable.baseline_back_hand_24,
        R.drawable.baseline_battery_full_24,
        R.drawable.baseline_blender_24,
        R.drawable.baseline_brightness_3_24,
        R.drawable.baseline_drafts_24,
        R.drawable.baseline_star_24,
        R.drawable.baseline_extension_24,
        R.drawable.baseline_android_24,
        R.drawable.baseline_cake_24,
        R.drawable.baseline_face_24,
        R.drawable.baseline_delete_24,
        R.drawable.baseline_electric_scooter_24,
        R.drawable.baseline_build_circle_24,
        R.drawable.baseline_chat_bubble_24,
        R.drawable.baseline_coffee_24
    )

    private val deckResource: Int = R.drawable.deck

    private var onGameChangeStateListener: (MemoryGameEvent) -> Unit = { }

    private val matchedPair: Stack<Tile> = Stack()

    private val logic: MemoryGameLogic =
        MemoryGameLogic(cols * rows / 2)

    init {

        val shuffledIcons: MutableList<Int> = mutableListOf<Int>().also {
            it.addAll(icons.subList(0, cols * rows / 2))
            it.addAll(icons.subList(0, cols * rows / 2))
            it.shuffle()
        }

        gridLayout.columnCount = cols
        gridLayout.rowCount = rows

        for (row in 0 until rows) {

            for (col in 0 until cols) {

                val btn = ImageButton(gridLayout.context).also {

                    it.tag = "${row}x${col}"

                    val layoutParams = GridLayout.LayoutParams()

                    layoutParams.width = 0
                    layoutParams.height = 0

                    layoutParams.setGravity(Gravity.CENTER)

                    layoutParams.columnSpec =
                        GridLayout.spec(col, 1, 1f)

                    layoutParams.rowSpec =
                        GridLayout.spec(row, 1, 1f)

                    it.layoutParams = layoutParams

                    gridLayout.addView(it)
                }

                val resource = shuffledIcons.removeAt(0)

                addTile(btn, resource)
            }
        }
    }

    private fun onClickTile(v: View) {
        val tile = tiles[v.tag] ?: return

        if (tile.revealed) {
            return
        }

        matchedPair.push(tile)

        var matchResult = logic.process {
            tile.tileResource
        }

        if (matchResult == GameStates.Match) {
            val allRevealedAfterThisMove =
                tiles.values.all { it.revealed || matchedPair.contains(it) }

            if (allRevealedAfterThisMove) {
                matchResult = GameStates.Finished
            }
        }

        onGameChangeStateListener(
            MemoryGameEvent(matchedPair.toList(), matchResult)
        )

        if (matchResult != GameStates.Matching) {
            matchedPair.clear()
        }
    }

    fun setOnGameChangeListener(
        listener: (event: MemoryGameEvent) -> Unit
    ) {
        onGameChangeStateListener = listener
    }

    private fun addTile(
        button: ImageButton,
        resourceImage: Int
    ) {

        button.setOnClickListener(::onClickTile)

        val tile = Tile(
            button,
            resourceImage,
            deckResource
        )

        tiles[button.tag.toString()] = tile
    }
    fun getState(): IntArray {

        val state = IntArray(cols * rows)

        tiles.values.forEachIndexed { index, tile ->

            state[index] =
                if (tile.revealed)
                    tile.tileResource
                else
                    -1
        }

        return state
    }
    fun setState(state: IntArray) {

        tiles.values.forEachIndexed { index, tile ->

            if (state[index] != -1) {

                tile.revealed = true
                tile.removeOnClickListener()
            }
        }
    }
}