package com.exitcreations.exit.core.testing

import com.exitcreations.exit.core.push.FcmTokenManager

class FakeFcmTokenManager : FcmTokenManager(forTesting = true) {
    var uploadTokenCalled: Boolean = false

    override fun uploadToken() {
        uploadTokenCalled = true
    }
}
