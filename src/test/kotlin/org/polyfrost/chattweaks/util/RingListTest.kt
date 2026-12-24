package org.polyfrost.chattweaks.util

import com.google.common.collect.Lists
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.Random

class RingListTest {
    @Test
    fun matchesArrayListUnderRandomizedOperations() {
        val ring = RingList<Int>()
        val ref = ArrayList<Int>()
        val rng = Random(0xC0FFEE)

        for (step in 0 until 5000) {
            val op = rng.nextInt(10)
            if (op == 0) {
                ring.addFirst(step)
                ref.addFirst(step)
            } else if (op == 1) {
                ring.addLast(step)
                ref.addLast(step)
            } else if (op == 2) {
                val index = rng.nextInt(ref.size + 1)
                ring.add(index, step)
                ref.add(index, step)
            } else if (op == 3 && ref.isNotEmpty()) {
                assertEquals(ref.removeFirst(), ring.removeFirst())
            } else if (op == 4 && ref.isNotEmpty()) {
                assertEquals(ref.removeLast(), ring.removeLast())
            } else if (op == 5 && ref.isNotEmpty()) {
                val index = rng.nextInt(ref.size)
                assertEquals(ref.removeAt(index), ring.removeAt(index))
            } else if (op == 6 && ref.isNotEmpty()) {
                val index = rng.nextInt(ref.size)
                assertEquals(ref.set(index, step), ring.set(index, step))
            } else if (op == 7 && ref.size >= 2) {
                val from = rng.nextInt(ref.size)
                val to = from + rng.nextInt(ref.size - from + 1)
                ring.subList(from, to).clear()
                ref.subList(from, to).clear()
            } else if (op == 8 && step % 500 == 0) {
                ring.clear()
                ref.clear()
            } else if (op == 9) {
                val batch = listOf(step, step + 1, step + 2)
                ring.addAll(batch)
                ref.addAll(batch)
            }

            assertEquals(ref, ring, "Mismatch at step $step")
            assertEquals(Lists.reverse(ref), Lists.reverse(ring), "Reverse mismatch at step $step")
        }
    }

    @Test
    fun throwsOnEmptyEndAccess() {
        val empty = RingList<String>()
        assertTrue(empty.isEmpty())
        assertThrows(NoSuchElementException::class.java) { val _ = empty.first() }
        assertThrows(NoSuchElementException::class.java) { val _ = empty.last() }
        assertThrows(NoSuchElementException::class.java) { empty.removeFirst() }
        assertThrows(NoSuchElementException::class.java) { empty.removeLast() }
    }
}
