# Proguard rules for WhatsApp Chat Viewer
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Keep data classes used for state
-keep class com.swaroop.whatsappviewer.data.ChatMessage { *; }
