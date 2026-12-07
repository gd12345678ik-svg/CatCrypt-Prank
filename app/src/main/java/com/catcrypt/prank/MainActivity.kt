
package com.catcrypt.prank

import android.app.Activity
import android.os.Bundle
import android.os.CountDownTimer
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.VideoView
import android.widget.MediaController
import android.widget.Toast
import android.net.Uri

class MainActivity : Activity() {

    private val password = "monet67foid"
    private lateinit var root: LinearLayout
    private var timer: CountDownTimer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK

        showWelcome()
    }

    private fun setupRoot() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
            setBackgroundColor(Color.rgb(12, 12, 12))
        }
        setContentView(root)
    }

    private fun addText(text: String, size: Float, color: Int) {
        root.addView(TextView(this).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(8, 12, 8, 12)
        })
    }

    private fun addExitButton() {
        val button = Button(this).apply {
            text = "Выйти"
            textSize = 11f
            alpha = 0.45f
            setOnClickListener { finish() }
        }

        root.addView(button)
    }

    private fun showWelcome() {
        setupRoot()

        addText("CATCRYPT PRANK", 28f, Color.RED)
        addText(
            "Внимание! Розыгрыш содержит мигающие изображения и громкий звук.",
            17f,
            Color.WHITE
        )

        val agree = Button(this).apply {
            text = "Я СОГЛАСЕН"
            setOnClickListener { showVideo() }
        }

        root.addView(agree)
        addExitButton()
    }

    private fun showVideo() {
        setupRoot()

        val video = VideoView(this)
        root.addView(
            video,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        video.setVideoURI(
            Uri.parse("android.resource://$packageName/${resources.getIdentifier("prank_video", "raw", packageName)}")
        )

        video.setOnCompletionListener {
            showPassword()
        }

        video.setOnErrorListener { _, _, _ ->
            Toast.makeText(this, "Не удалось открыть видео", Toast.LENGTH_LONG).show()
            showPassword()
            true
        }

        video.start()
        addExitButton()
    }

    private fun showPassword() {
        setupRoot()

        addText("CATCRYPT PRANK", 27f, Color.RED)

        addText(
            "Ну привет, ты попался на винлокер! У тебя есть 20 минут, чтобы ввести пароль, иначе телефон заблокируется навсегда.\nТГ: @oggramma7",
            17f,
            Color.WHITE
        )

        val countdown = TextView(this).apply {
            textSize = 25f
            setTextColor(Color.RED)
            gravity = Gravity.CENTER
        }
        root.addView(countdown)

        timer?.cancel()
        timer = object : CountDownTimer(20 * 60 * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = millisUntilFinished / 60000
                val seconds = (millisUntilFinished / 1000) % 60
                countdown.text = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                countdown.text = "Время вышло"
            }
        }.start()

        val input = EditText(this).apply {
            hint = "Введите пароль"
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            gravity = Gravity.CENTER
        }
        root.addView(input)

        val check = Button(this).apply {
            text = "ПРОВЕРИТЬ"
            setOnClickListener {
                if (input.text.toString() == password) {
                    timer?.cancel()
                    showFinal()
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Неверный пароль",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
        root.addView(check)
        addExitButton()
    }

    private fun showFinal() {
        setupRoot()
        addText("ВЫ ПОПАЛИСЬ!", 30f, Color.RED)
        addText(
            "Вы попались на WinLocker! Просим извинения за розыгрыш.\nТГ: @oggramma7",
            19f,
            Color.WHITE
        )
        addExitButton()
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}
