package com.dang.dragonboy.ios;

import com.badlogic.gdx.backends.iosrobovm.IOSApplication;
import com.badlogic.gdx.backends.iosrobovm.IOSApplicationConfiguration;
import com.dang.dragonboy.he_thong.Main;
import com.dang.dragonboy.he_thong.PlatformBridge;
import com.dang.dragonboy.network.GoogleLoginCallback;

import org.robovm.apple.foundation.NSAutoreleasePool;
import org.robovm.apple.uikit.UIApplication;

/**
 * Native iOS entry point. Google sign-in is left explicitly unavailable until
 * an iOS-native OAuth flow and URL callback are configured.
 */
public class IOSLauncher extends IOSApplication.Delegate {
    @Override
    protected IOSApplication createApplication() {
        PlatformBridge.googleOAuth = new IOSGoogleOAuthUnavailable();

        IOSApplicationConfiguration configuration = new IOSApplicationConfiguration();
        configuration.orientationLandscape = true;
        configuration.orientationPortrait = false;
        configuration.useAccelerometer = false;
        configuration.useCompass = false;
        return new IOSApplication(new Main(), configuration);
    }

    public static void main(String[] argv) {
        NSAutoreleasePool pool = new NSAutoreleasePool();
        UIApplication.main(argv, null, IOSLauncher.class);
        pool.close();
    }

    private static final class IOSGoogleOAuthUnavailable
            implements com.dang.dragonboy.network.GoogleOAuthProvider {
        @Override
        public void login(GoogleLoginCallback callback) {
            callback.onFailure("Đăng nhập Google trên iOS chưa được cấu hình.");
        }
    }
}
