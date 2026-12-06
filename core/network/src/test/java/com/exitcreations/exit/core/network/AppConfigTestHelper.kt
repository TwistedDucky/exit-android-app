package com.exitcreations.exit.core.network

import java.lang.reflect.Field
import java.lang.reflect.Modifier

object AppConfigTestHelper {
    private var originalApiBaseUrl: String? = null
    
    fun setApiBaseUrl(url: String) {
        val field = AppConfig::class.java.getDeclaredField("apiBaseUrl")
        field.isAccessible = true
        // remove final modifier
        val modifiersField = Field::class.java.getDeclaredField("modifiers")
        modifiersField.isAccessible = true
        modifiersField.setInt(field, field.modifiers and Modifier.FINAL.inv())
        
        originalApiBaseUrl = field.get(AppConfig) as String
        field.set(AppConfig, url)
    }
    
    fun reset() {
        if (originalApiBaseUrl != null) {
            val field = AppConfig::class.java.getDeclaredField("apiBaseUrl")
            field.isAccessible = true
            val modifiersField = Field::class.java.getDeclaredField("modifiers")
            modifiersField.isAccessible = true
            modifiersField.setInt(field, field.modifiers and Modifier.FINAL.inv())
            field.set(AppConfig, originalApiBaseUrl)
        }
    }
}
