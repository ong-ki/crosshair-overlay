# Strip coroutine debug metadata and Kotlin null-check intrinsics messages.
-assumenosideeffects class kotlin.jvm.internal.Intrinsics {
    public static void checkNotNull*(...);
    public static void checkParameterIsNotNull(...);
}
