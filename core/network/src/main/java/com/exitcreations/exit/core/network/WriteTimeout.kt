package com.exitcreations.exit.core.network

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class WriteTimeout(val seconds: Int = 60)
