package com.example.c001apk.compose.util

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.Locale

/**
 * 系统 TTS 朗读（只用安卓自带引擎，不引第三方库）。
 *
 * 退出帖子不打断朗读，声音会一直读到结束；
 * 进入另一篇帖子再点朗读，会打断旧的，改读新帖子的内容。
 *
 * 用法：TtsSpeaker.toggle(context, 文本, 这篇的标识)；
 *      TtsSpeaker.isSpeaking / currentKey 供 Compose 观察，用来切换菜单文案。
 */
object TtsSpeaker {

    private var engine: TextToSpeech? = null
    private var ready = false
    private var pending: String? = null
    private var pendingKey: String? = null
    private var session = 0

    /** 是否正在朗读 */
    var isSpeaking by mutableStateOf(false)
        private set

    /** 正在朗读的是哪一篇（帖子 id）；没在读就为 null */
    var currentKey by mutableStateOf<String?>(null)
        private set

    /**
     * 同一篇：正在读就停。
     * 不是同一篇（或没在读）：开始读这篇，原来在读的会被打断。
     */
    fun toggle(context: Context, text: String, key: String? = null) {
        if (isSpeaking && key != null && currentKey == key) {
            stop()
        } else {
            speak(context, text, key)
        }
    }

    fun speak(context: Context, text: String, key: String? = null) {
        val content = text.trim()
        if (content.isEmpty()) return
        currentKey = key
        if (engine == null) {
            pending = content
            pendingKey = key
            init(context.applicationContext)
            return
        }
        if (!ready) {
            pending = content
            pendingKey = key
            return
        }
        speakNow(content)
    }

    fun stop() {
        session++
        pending = null
        pendingKey = null
        currentKey = null
        isSpeaking = false
        runCatching { engine?.stop() }
    }

    private fun init(context: Context) {
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ready = true
                runCatching {
                    val result = engine?.setLanguage(Locale.SIMPLIFIED_CHINESE)
                    if (result == TextToSpeech.LANG_MISSING_DATA ||
                        result == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        engine?.setLanguage(Locale.getDefault())
                    }
                    engine?.setSpeechRate(1.0f)
                    engine?.setOnUtteranceProgressListener(
                        object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String) {
                                if (utteranceId == session.toString()) isSpeaking = true
                            }

                            override fun onDone(utteranceId: String) {
                                if (utteranceId == session.toString()) {
                                    isSpeaking = false
                                    currentKey = null
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String) {
                                if (utteranceId == session.toString()) {
                                    isSpeaking = false
                                    currentKey = null
                                }
                            }

                            override fun onStop(utteranceId: String, interrupted: Boolean) {
                                if (utteranceId == session.toString()) {
                                    isSpeaking = false
                                    currentKey = null
                                }
                            }
                        }
                    )
                }
                val queued = pending
                pending = null
                if (queued != null) {
                    currentKey = pendingKey
                    pendingKey = null
                    speakNow(queued)
                }
            } else {
                ready = false
                pending = null
                pendingKey = null
                isSpeaking = false
                currentKey = null
            }
        }
    }

    private fun speakNow(text: String) {
        val id = (++session).toString()
        isSpeaking = true
        val result = runCatching {
            engine?.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
        }.getOrNull()
        if (result != TextToSpeech.SUCCESS) {
            isSpeaking = false
            currentKey = null
        }
    }
}
