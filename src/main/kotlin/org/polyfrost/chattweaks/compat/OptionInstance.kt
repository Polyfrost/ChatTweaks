package org.polyfrost.chattweaks.compat

//? if = 1.8.9 {
/*class OptionInstance<T : Any>(private val getter: () -> T?, private val setter: (T) -> Unit) {
    fun get(): T? = getter()

    fun set(value: T) {
        setter(value)
    }
}
*///?}
