package com.dang.dragonboy.ios;

import com.badlogic.gdx.backends.iosrobovm.IOSApplication;
import com.badlogic.gdx.backends.iosrobovm.IOSApplicationConfiguration;
import com.dang.dragonboy.he_thong.Main;
import com.dang.dragonboy.he_thong.PlatformBridge;
import com.dang.dragonboy.network.GoogleLoginCallback;
import com.dang.dragonboy.network.GoogleOAuthProvider;

import org.robovm.apple.foundation.NSAutoreleasePool;
import org.robovm.apple.uikit.UIApplication;

/** Native iOS entry point for the offline single-player build. */
public class IOSLauncher extends IOSApplication.Delegate {
    @Override
    protected IOSApplication createApplication() {
        PlatformBridge.googleOAuth = new GoogleOAuthUnavailable();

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

    private static final class GoogleOAuthUnavailable implements GoogleOAuthProvider {
        @Override
        public void login(GoogleLoginCallback callback) {
            callback.onFailure("Đăng nhập Google không dùng trong bản offline.");
        }
    }
}
