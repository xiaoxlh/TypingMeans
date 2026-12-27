# Keep CNWearOverlay compatibility bridge classes
-keep class cc.star0.wear.** { *; }
-keep class com.google.wear.** { *; }

# Keep Shizuku UserService, AIDL interface, and SDK classes
-keep class com.xiaoxlh.typingmeans.core.ShizukuGrantService { *; }
-keep class com.xiaoxlh.typingmeans.core.IShizukuGrantService** { *; }
-keep class rikka.shizuku.** { *; }
