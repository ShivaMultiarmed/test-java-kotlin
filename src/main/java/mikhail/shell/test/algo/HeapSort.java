package mikhail.shell.test.algo;

import module java.base;

public class HeapSort implements Sort {

    @Override
    public Object[] sort(final Object[] array, final Condition<Object> condition) {
        final Object[] arrayCopy = Arrays.copyOf(array, array.length);
        if (arrayCopy.length == 0) {
            return arrayCopy;
        }
        Node heap = convertToTree(arrayCopy, 0);
        buildMaxHeap(heap, condition);
        for (int i = arrayCopy.length - 1; i > -1; i--) {
            heapify(heap, condition);
            final int position = findPosition(arrayCopy, heap.value, 0, arrayCopy.length);
            swapValues(arrayCopy, position, i);
            heap.value = null;
        }
        return arrayCopy;
    }

    private int findPosition(final Object[] array, final Object value, final int start, final int end) {
        for (int i = start; i < end; i++) {
            if (array[i].equals(value)) {
                return i;
            }
        }
        return -1;
    }

    public static class Node {
        Object value;
        Node parent, left, right;
        public Node(final Object value) {
            this.value = value;
        }
    }

    private Node convertToTree(final Object[] array, final int i) {
        if (array.length == 0) {
            return null;
        }
        Node tree = null;
        if (i < array.length) {
            tree = new Node(array[i]);
            tree.left = convertToTree(array, 2 * i + 1);
            if (tree.left != null) {
                tree.left.parent = tree;
            }
            tree.right = convertToTree(array, 2 * i + 2);
            if (tree.right != null) {
                tree.right.parent = tree;
            }
        }
        return tree;
    }

    private void buildMaxHeap(final Node tree, final Condition<Object> condition) {
        if (tree == null || tree.left == null && tree.right == null) {
            return;
        }
        buildMaxHeap(tree.left, condition);
        buildMaxHeap(tree.right, condition);
        heapify(tree, condition);
    }

    private void heapify(final Node tree, final Condition<Object> condition) {
        if (tree == null || tree.left == null && tree.right == null) {
            return;
        }
        Node max = tree;
        if (tree.left != null && (max.value == null || tree.left.value != null && condition.test(tree.left.value, max.value) > 0)) {
            max = tree.left;
        }
        if (tree.right != null && (max.value == null || tree.right.value != null && condition.test(tree.right.value, max.value) > 0)) {
            max = tree.right;
        }
        if (tree != max) {
            swapValues(tree, max);
            heapify(max, condition); // Not already the max, actually
        }
    }

    public void swapValues(final Node first, final Node second) {
        final Object buffer = second.value;
        second.value = first.value;
        first.value = buffer;
    }

    public void swapValues(final Object[] array, final int first, final int second) {
        final Object buffer = array[second];
        array[second] = array[first];
        array[first] = buffer;
    }

    public String getDisplay(final Node tree) {
        if (tree == null) {
            return "";
        }
        final StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append(tree.value.toString()).append(" ");
        if (tree.left != null) {
            stringBuilder.append(getDisplay(tree.left));
        }
        if (tree.right != null) {
            stringBuilder.append(getDisplay(tree.right));
        }
//        if (tree.left != null || tree.right != null) {
//            stringBuilder.append("\n");
//        }
        return stringBuilder.toString();
    }

    static void main() {
        final Float[] a = {76f, -45f, -31f, 765f, -12f, 86f, 23f, 54f, 643f};
        final HeapSort sort = new HeapSort();
        final Object[] maxHeap = sort.sort(
                Arrays.stream(a).toArray(),
                (first, second) -> (int)((Float) first - (Float) second) * (-1)
        );
        for (final Object item : maxHeap) {
            System.out.println(item);
        }
    }
}
