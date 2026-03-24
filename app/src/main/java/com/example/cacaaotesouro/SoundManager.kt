package com.example.cacaaotesouro

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool

class SoundManager(context: Context) {

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(audioAttributes)
        .build()

    private val corretoSound = soundPool.load(context, R.raw.correto, 1)
    private val incorretoSound = soundPool.load(context, R.raw.incorreto, 1)
    private val ganhouSound = soundPool.load(context, R.raw.ganhou, 1)

    fun playCorreto() {
        soundPool.play(corretoSound, 1f, 1f, 1, 0, 1f)
    }

    fun playIncorreto() {
        soundPool.play(incorretoSound, 1f, 1f, 1, 0, 1f)
    }

    fun playGanhou() {
        soundPool.play(ganhouSound, 1f, 1f, 1, 0, 1f)
    }

    fun release() {
        soundPool.release()
    }
}