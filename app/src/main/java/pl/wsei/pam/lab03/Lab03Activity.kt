package pl.wsei.pam.lab03

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.Gravity
import android.widget.ImageButton
import pl.wsei.pam.lab01.R
import android.widget.GridLayout
import android.widget.Toast
import android.animation.Animator
import android.animation.Animator.AnimatorListener
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.view.animation.DecelerateInterpolator
import java.util.Random
import android.media.MediaPlayer
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import androidx.appcompat.widget.Toolbar

class Lab03Activity : AppCompatActivity() {

    private lateinit var completionPlayer: MediaPlayer
    private lateinit var negativePlayer: MediaPlayer

    private lateinit var mBoard: GridLayout

    private lateinit var mBoardModel: MemoryBoardView

    private var isBoardLocked = false

    private var isSound = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lab03)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        mBoard = findViewById(R.id.board)

        val size = intent.getIntArrayExtra("size") ?: intArrayOf(3, 3)

        val cols = size[0]
        val rows = size[1]

        mBoardModel = MemoryBoardView(
            mBoard,
            cols,
            rows
        )
        if (savedInstanceState != null) {

            val state =
                savedInstanceState.getIntArray("board_state")

            if (state != null) {
                mBoardModel.setState(state)
            }
        }

        mBoardModel.setOnGameChangeListener { e ->

            if (isBoardLocked) {
                return@setOnGameChangeListener
            }

            when (e.state) {
                GameStates.Matching -> {
                    e.tiles.forEach {
                        it.revealed = true
                    }
                }

                GameStates.Match -> {

                    if (isSound) {
                        completionPlayer.start()
                    }

                    isBoardLocked = true

                    e.tiles.forEachIndexed { index, tile ->
                        tile.revealed = true
                        tile.removeOnClickListener()

                        animatePairedButton(tile.button, Runnable {
                            if (index == e.tiles.lastIndex) {
                                isBoardLocked = false
                            }
                        })
                    }
                }

                GameStates.NoMatch -> {

                    if (isSound) {
                        negativePlayer.start()
                    }

                    isBoardLocked = true

                    e.tiles.forEachIndexed { index, tile ->
                        tile.revealed = true

                        animateWrongPair(tile.button, Runnable {
                            tile.revealed = false

                            if (index == e.tiles.lastIndex) {
                                isBoardLocked = false
                            }
                        })
                    }
                }

                GameStates.Finished -> {
                    isBoardLocked = true

                    e.tiles.forEach {
                        it.revealed = true
                        it.removeOnClickListener()

                        animatePairedButton(it.button, Runnable {
                            // koniec gry
                        })
                    }

                    Toast.makeText(this, "Game finished", Toast.LENGTH_SHORT).show()
                }
            }
        }

    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        Toast.makeText(this, "Menu created", Toast.LENGTH_SHORT).show()

        menuInflater.inflate(R.menu.board_activity_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        when (item.itemId) {

            R.id.board_activity_sound -> {

                if (isSound) {

                    Toast.makeText(
                        this,
                        "Sound turn off",
                        Toast.LENGTH_SHORT
                    ).show()

                    item.setIcon(R.drawable.baseline_volume_off_24)

                    isSound = false

                } else {

                    Toast.makeText(
                        this,
                        "Sound turn on",
                        Toast.LENGTH_SHORT
                    ).show()

                    item.setIcon(R.drawable.baseline_volume_up_24)

                    isSound = true
                }
            }
        }

        return true
    }

    override fun onResume() {
        super.onResume()

        completionPlayer = MediaPlayer.create(
            applicationContext,
            R.raw.completion
        )

        negativePlayer = MediaPlayer.create(
            applicationContext,
            R.raw.negative_guitar
        )
    }

    override fun onPause() {
        super.onPause()

        completionPlayer.release()
        negativePlayer.release()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)

        outState.putIntArray(
            "board_state",
            mBoardModel.getState()
        )
    }

    private fun animatePairedButton(button: ImageButton, action: Runnable) {
        val set = AnimatorSet()
        val random = Random()

        button.pivotX = random.nextFloat() * 200f
        button.pivotY = random.nextFloat() * 200f

        val rotation = ObjectAnimator.ofFloat(button, "rotation", 1080f)
        val scalingX = ObjectAnimator.ofFloat(button, "scaleX", 1f, 4f)
        val scalingY = ObjectAnimator.ofFloat(button, "scaleY", 1f, 4f)
        val fade = ObjectAnimator.ofFloat(button, "alpha", 1f, 0f)

        set.startDelay = 500
        set.duration = 2000
        set.interpolator = DecelerateInterpolator()
        set.playTogether(rotation, scalingX, scalingY, fade)

        set.addListener(object : AnimatorListener {
            override fun onAnimationStart(animation: Animator) {
            }

            override fun onAnimationEnd(animation: Animator) {
                button.scaleX = 1f
                button.scaleY = 1f
                button.alpha = 0.0f
                button.rotation = 0f

                action.run()
            }

            override fun onAnimationCancel(animation: Animator) {
            }

            override fun onAnimationRepeat(animation: Animator) {
            }
        })

        set.start()
    }

    private fun animateWrongPair(button: ImageButton, action: Runnable) {
        val set = AnimatorSet()

        val rotateLeft = ObjectAnimator.ofFloat(button, "rotation", 0f, -15f)
        val rotateRight = ObjectAnimator.ofFloat(button, "rotation", -15f, 15f)
        val rotateCenter = ObjectAnimator.ofFloat(button, "rotation", 15f, 0f)

        set.duration = 120
        set.playSequentially(rotateLeft, rotateRight, rotateCenter)

        set.addListener(object : AnimatorListener {
            override fun onAnimationStart(animation: Animator) {
            }

            override fun onAnimationEnd(animation: Animator) {
                button.rotation = 0f
                action.run()
            }

            override fun onAnimationCancel(animation: Animator) {
            }

            override fun onAnimationRepeat(animation: Animator) {
            }
        })

        set.start()
    }

}