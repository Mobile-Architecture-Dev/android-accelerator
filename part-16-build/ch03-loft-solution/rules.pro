# The entry point. In an app, that's the manifest. Leave it here.
-keep class com.androidaccelerator.p16.loft.Loft { public static java.lang.String run(java.lang.String); }

# The server sends "Card" or "Invoice", and Loft.payment() creates the class by its name.
-keep class * implements com.androidaccelerator.p16.loft.Loft$PaymentMethod { <init>(); }

# Fields.write() reads the names of the fields. The class itself may be renamed.
-keepclassmembers class com.androidaccelerator.p16.loft.Order { <fields>; }

# EventBus looks for the annotation at run time. The names of the methods don't matter to it.
-keepattributes RuntimeVisibleAnnotations
-keep,allowobfuscation @interface com.androidaccelerator.p16.loft.Subscribe
-keepclassmembers,allowobfuscation class * { @com.androidaccelerator.p16.loft.Subscribe <methods>; }

# Readable crash reports: retrace needs the line numbers.
-keepattributes SourceFile,LineNumberTable

# No debug log in the release.
-assumenosideeffects class com.androidaccelerator.p16.loft.DebugLog { public static void verbose(java.lang.String); }
