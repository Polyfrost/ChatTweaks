package org.polyfrost.chattweaks.util;

import com.google.common.collect.Lists;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RingListTest {

    @Test
    public void matchesArrayListUnderRandomizedOperations() {
        RingList<Integer> ring = new RingList<>();
        ArrayList<Integer> ref = new ArrayList<>();
        Random rng = new Random(0xC0FFEE);

        for (int step = 0; step < 5000; step++) {
            int op = rng.nextInt(10);
            if (op == 0) {
                ring.addFirst(step);
                ref.addFirst(step);
            } else if (op == 1) {
                ring.addLast(step);
                ref.addLast(step);
            } else if (op == 2) {
                int idx = rng.nextInt(ref.size() + 1);
                ring.add(idx, step);
                ref.add(idx, step);
            } else if (op == 3 && !ref.isEmpty()) {
                assertEquals(ref.removeFirst(), ring.removeFirst());
            } else if (op == 4 && !ref.isEmpty()) {
                assertEquals(ref.removeLast(), ring.removeLast());
            } else if (op == 5 && !ref.isEmpty()) {
                int idx = rng.nextInt(ref.size());
                assertEquals(ref.remove(idx), ring.remove(idx));
            } else if (op == 6 && !ref.isEmpty()) {
                int idx = rng.nextInt(ref.size());
                assertEquals(ref.set(idx, step), ring.set(idx, step));
            } else if (op == 7 && ref.size() >= 2) {
                int a = rng.nextInt(ref.size());
                int b = a + rng.nextInt(ref.size() - a + 1);
                ring.subList(a, b).clear();
                ref.subList(a, b).clear();
            } else if (op == 8 && step % 500 == 0) {
                ring.clear();
                ref.clear();
            } else if (op == 9) {
                List<Integer> batch = List.of(step, step + 1, step + 2);
                ring.addAll(batch);
                ref.addAll(batch);
            }

            assertEquals(ref, ring, "Mismatch at step " + step);
            assertEquals(Lists.reverse(ref), Lists.reverse(ring), "Reverse mismatch at step " + step);
        }
    }

    @Test
    public void throwsOnEmptyEndAccess() {
        RingList<String> empty = new RingList<>();
        assertTrue(empty.isEmpty());
        assertThrows(NoSuchElementException.class, empty::getFirst);
        assertThrows(NoSuchElementException.class, empty::getLast);
        assertThrows(NoSuchElementException.class, empty::removeFirst);
        assertThrows(NoSuchElementException.class, empty::removeLast);
    }
}
