package net.aucutt.icarus

import android.app.Application

class IcarusApplication : Application() {

    lateinit var chatRepository: ChatGPTRepository
        private set

    override fun onCreate() {
        super.onCreate()
        chatRepository = ChatGPTRepository()
    }
}
