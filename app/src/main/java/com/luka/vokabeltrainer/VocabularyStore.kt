package com.luka.vokabeltrainer

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

object VocabularyStore {

    fun saveVocabs(context: Context, vocabList: List<Vocabulary>) {
        val jsonString = Gson().toJson(vocabList)
        val prefs = context.getSharedPreferences("vocab_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("vocab_key", jsonString).apply()
    }

    fun loadVocabs(context: Context): List<Vocabulary>? {
        val prefs = context.getSharedPreferences("vocab_prefs", Context.MODE_PRIVATE)
        val jsonString = prefs.getString("vocab_key", null) ?: return null
        val type = object : TypeToken<List<Vocabulary>>() {}.type
        return Gson().fromJson(jsonString, type)
    }
}