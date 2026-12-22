package org.polyfrost.chattweaks.util

import java.util.AbstractList

private const val MIN_CAPACITY = 16

// Circular-buffer List with O(1) end insertion/removal, bidirectional middle shifts, and random access.
class RingList<E> : AbstractList<E>(), RandomAccess {
    private var elements = arrayOfNulls<Any>(MIN_CAPACITY)
    private var head = 0
    private var count = 0

    override val size: Int
        get() = count

    private fun slot(index: Int): Int = (head + index) and (elements.size - 1)

    // only add and set write to the array, and both take an E
    @Suppress("UNCHECKED_CAST")
    private fun elementAt(slot: Int): E = elements[slot] as E

    private fun checkBounds(index: Int, max: Int) {
        if (index < 0 || index >= max) {
            throw IndexOutOfBoundsException("Index: $index, Size: $count")
        }
    }

    private fun grow() {
        val next = arrayOfNulls<Any>(elements.size shl 1)
        val first = minOf(count, elements.size - head)
        System.arraycopy(elements, head, next, 0, first)
        val rest = count - first
        if (rest > 0) {
            System.arraycopy(elements, 0, next, first, rest)
        }
        elements = next
        head = 0
    }

    override fun get(index: Int): E {
        checkBounds(index, count)
        return elementAt(slot(index))
    }

    override fun set(index: Int, element: E): E {
        checkBounds(index, count)
        val slot = slot(index)
        val old = elementAt(slot)
        elements[slot] = element
        return old
    }

    override fun add(index: Int, element: E) {
        checkBounds(index, count + 1)
        if (count == elements.size) {
            grow()
        }
        val mask = elements.size - 1
        if (index == 0) {
            head = (head - 1) and mask
            elements[head] = element
        } else if (index == count) {
            elements[(head + count) and mask] = element
        } else if (index < (count ushr 1)) {
            val newHead = (head - 1) and mask
            for (i in 0 until index) {
                elements[(newHead + i) and mask] = elements[(head + i) and mask]
            }
            head = newHead
            elements[(head + index) and mask] = element
        } else {
            for (i in count downTo index + 1) {
                elements[(head + i) and mask] = elements[(head + i - 1) and mask]
            }
            elements[(head + index) and mask] = element
        }
        count++
        modCount++
    }

    override fun removeAt(index: Int): E {
        checkBounds(index, count)
        val mask = elements.size - 1
        val old = elementAt((head + index) and mask)
        if (index == 0) {
            elements[head] = null
            head = (head + 1) and mask
        } else if (index == count - 1) {
            elements[(head + count - 1) and mask] = null
        } else if (index < (count ushr 1)) {
            for (i in index downTo 1) {
                elements[(head + i) and mask] = elements[(head + i - 1) and mask]
            }
            elements[head] = null
            head = (head + 1) and mask
        } else {
            for (i in index until count - 1) {
                elements[(head + i) and mask] = elements[(head + i + 1) and mask]
            }
            elements[(head + count - 1) and mask] = null
        }
        count--
        modCount++
        return old
    }

    override fun clear() {
        val mask = elements.size - 1
        for (i in 0 until count) {
            elements[(head + i) and mask] = null
        }
        head = 0
        count = 0
        modCount++
    }
}
