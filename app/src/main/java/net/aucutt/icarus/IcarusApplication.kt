package net.aucutt.icarus

import android.app.Application
import net.aucutt.icarus.tts.TtsSpeaker

class IcarusApplication : Application() {

    lateinit var chatRepository: ChatGPTRepository
        private set
    lateinit var speaker : TtsSpeaker
        private set

    override fun onCreate() {
        super.onCreate()
        chatRepository = ChatGPTRepository()
        speaker = TtsSpeaker(this.baseContext)
    }
}
