package org.polyfrost.chattweaks.util;

import java.util.AbstractList;
import java.util.RandomAccess;

// Circular-buffer List with O(1) end insertion/removal, bidirectional middle shifts, and random access.
public final class RingList<E> extends AbstractList<E> implements RandomAccess {

    private static final int MIN_CAPACITY = 16;

    private Object[] elements = new Object[MIN_CAPACITY];
    private int head;
    private int size;

    private int slot(int index) {
        return (head + index) & (elements.length - 1);
    }

    private void checkBounds(int index, int max) {
        if (index < 0 || index >= max) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }

    private void grow() {
        int newCap = elements.length << 1;
        Object[] next = new Object[newCap];
        int first = Math.min(size, elements.length - head);
        System.arraycopy(elements, head, next, 0, first);
        int rest = size - first;
        if (rest > 0) {
            System.arraycopy(elements, 0, next, first, rest);
        }
        elements = next;
        head = 0;
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E get(int index) {
        checkBounds(index, size);
        return (E) elements[slot(index)];
    }

    @Override
    @SuppressWarnings("unchecked")
    public E set(int index, E element) {
        checkBounds(index, size);
        int s = slot(index);
        E old = (E) elements[s];
        elements[s] = element;
        return old;
    }

    @Override
    public void add(int index, E element) {
        checkBounds(index, size + 1);
        if (size == elements.length) {
            grow();
        }
        int mask = elements.length - 1;
        if (index == 0) {
            head = (head - 1) & mask;
            elements[head] = element;
        } else if (index == size) {
            elements[(head + size) & mask] = element;
        } else if (index < (size >>> 1)) {
            int newHead = (head - 1) & mask;
            for (int i = 0; i < index; i++) {
                elements[(newHead + i) & mask] = elements[(head + i) & mask];
            }
            head = newHead;
            elements[(head + index) & mask] = element;
        } else {
            for (int i = size; i > index; i--) {
                elements[(head + i) & mask] = elements[(head + i - 1) & mask];
            }
            elements[(head + index) & mask] = element;
        }
        size++;
        modCount++;
    }

    @Override
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        checkBounds(index, size);
        int mask = elements.length - 1;
        E old = (E) elements[(head + index) & mask];
        if (index == 0) {
            elements[head] = null;
            head = (head + 1) & mask;
        } else if (index == size - 1) {
            elements[(head + size - 1) & mask] = null;
        } else if (index < (size >>> 1)) {
            for (int i = index; i > 0; i--) {
                elements[(head + i) & mask] = elements[(head + i - 1) & mask];
            }
            elements[head] = null;
            head = (head + 1) & mask;
        } else {
            for (int i = index; i < size - 1; i++) {
                elements[(head + i) & mask] = elements[(head + i + 1) & mask];
            }
            elements[(head + size - 1) & mask] = null;
        }
        size--;
        modCount++;
        return old;
    }

    @Override
    public void clear() {
        int mask = elements.length - 1;
        for (int i = 0; i < size; i++) {
            elements[(head + i) & mask] = null;
        }
        head = 0;
        size = 0;
        modCount++;
    }
}
