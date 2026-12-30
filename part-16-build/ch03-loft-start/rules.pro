# The entry point. In an app, that's the manifest. Leave it here.
-keep class com.androidaccelerator.p16.loft.Loft { public static java.lang.String run(java.lang.String); }

# Crashed in the release build. Now it works. Don't touch! (2021)
-keep class com.androidaccelerator.p16.loft.** { *; }
