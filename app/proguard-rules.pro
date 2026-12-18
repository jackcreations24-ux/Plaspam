# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
-keepattributes SourceFile,LineNumberTable
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*

# Keep Firestore and domain models for reflection / deserialization
-keep class com.zoutiw.plaspam.** { *; }
-keep class com.zoutiw.plaspam.data.remote.** { *; }
-keep class com.zoutiw.plaspam.data.model.** { *; }
-keep class com.zoutiw.plaspam.data.local.** { *; }
-keepclassmembers class * {
    @com.google.firebase.firestore.DocumentId <fields>;
    @com.google.firebase.firestore.ServerTimestamp <fields>;
}

# Keep Media3 views inflated by XML (plaspam_texture_player_view.xml) and ExoPlayer internals
-keep class androidx.media3.ui.** { *; }
-keep class androidx.media3.exoplayer.** { *; }
-keep class androidx.media3.common.** { *; }

# Keep Biometric & Fragment subclasses restored by FragmentManager on real devices
-keep class androidx.biometric.** { *; }
-keep class * extends androidx.fragment.app.Fragment {
    public <init>();
}

# Keep Credential Manager & Google Identity Services (Google Sign-In)
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }

# Keep Lottie animation models & compose runtime
-keep class com.airbnb.lottie.** { *; }

# Keep Firebase Auth, Firestore & gRPC OkHttp service providers
-keep class com.google.firebase.** { *; }
-keep class io.grpc.okhttp.OkHttpChannelProvider { *; }
-keep class io.grpc.internal.DnsNameResolverProvider { *; }
-keep class io.grpc.internal.PickFirstLoadBalancerProvider { *; }
-keep class * extends io.grpc.ManagedChannelProvider { *; }
-keep class * extends io.grpc.NameResolverProvider { *; }
-keep class * extends io.grpc.LoadBalancerProvider { *; }
-dontwarn com.squareup.okhttp.**

# Keep Room database implementations
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }


