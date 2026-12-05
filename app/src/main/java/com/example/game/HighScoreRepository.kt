package com.example.game

import android.content.Context
import android.content.SharedPreferences

class HighScoreRepository(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun getHighScore(): Int = prefs.getInt(KEY_HIGH_SCORE, 0)

    fun saveHighScore(score: Int) {
        val current = getHighScore()
        if (score > current) {
            prefs.edit().putInt(KEY_HIGH_SCORE, score).apply()
        }
    }

    fun isMuted(): Boolean = prefs.getBoolean(KEY_MUTED, false)

    fun setMuted(muted: Boolean) {
        prefs.edit().putBoolean(KEY_MUTED, muted).apply()
    }

    companion object {
        private const val PREFS_NAME = "nokia_snake_prefs"
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_MUTED = "sound_muted"
    }
}
