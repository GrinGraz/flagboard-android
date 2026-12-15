package cl.gringraz.flagboard_android.data.models

@JvmInline
internal value class Key(val value: String)

internal data class Param<T>(val key: Key, val value: T)

internal sealed interface FeatureFlag {
    val param: Param<*>

    @JvmInline
    value class NumberFlag(override val param: Param<Number>) : FeatureFlag

    @JvmInline
    value class JsonFlag(override val param: Param<Any>) : FeatureFlag

    @JvmInline
    value class StringFlag(override val param: Param<String>) : FeatureFlag

    @JvmInline
    value class BooleanFlag(override val param: Param<Boolean>) : FeatureFlag

    @JvmInline
    value class UnknownFlag(override val param: Param<Class<*>>) : FeatureFlag
}
