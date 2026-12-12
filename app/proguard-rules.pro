# R8 rules for the CLEAN Words release build.
#
# Content loaders: puzzle banks, word lists and notices are read from assets/
# by file name (AssetManager.open) and parsed by hand-written Kotlin code. No
# reflection, JSON binding or serialization library is involved, so R8 needs no
# class keep rules for the loaders themselves. assets/ is never removed by
# resource shrinking. Several JVM unit tests run the same parsers on the real
# asset files; they run unshrunk, so a shrunk-build check needs a device/emulator.
#
# Saved data: enum constants are written to disk by name (Enum.name) and read
# back with valueOf / name comparison (LibraryCodec, AppPreferences, crossword
# input state). Keep every app enum's constant names, values() and valueOf()
# so saves stay readable across release builds and from older debug builds.
-keepclassmembers enum dev.clean.words.** {
    <fields>;
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Readable crash stack traces without shipping source file names.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
