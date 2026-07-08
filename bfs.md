# BFS Implementation Plan

## 1. What is BFS (Breadth-First Search)?

BFS is a tree/graph traversal algorithm that explores nodes **level by level**. It visits all nodes at the current depth before moving to nodes at the next depth level.

### Characteristics:
- **Level-order traversal**: Visits nodes closest to the root first
- **Uses a Queue**: FIFO (First-In-First-Out) data structure
- **Finds shortest path**: In unweighted graphs, BFS finds the shortest path

### Visual Example with our tree:
```
         1          <- Level 0
      /  |  \
     2   3   4      <- Level 1
    / \     / \
   5   6   7   8    <- Level 2

BFS Order: 1 → 2 → 3 → 4 → 5 → 6 → 7 → 8
```

---

## 2. BFS Algorithm (Pseudocode)

### Iterative (Standard) Approach:
```
BFS(root):
    if root is null:
        return

    queue = empty queue
    queue.enqueue(root)

    while queue is not empty:
        node = queue.dequeue()
        visit(node)

        for each child in node.children:
            queue.enqueue(child)
```

### Recursive Approach:
```
BFS(queue):
    if queue is empty:
        return

    node = queue.dequeue()
    visit(node)

    for each child in node.children:
        queue.enqueue(child)

    BFS(queue)  // recursive call with updated queue
```

**Note**: BFS is naturally iterative. The recursive version simulates the queue-based approach by passing the queue as a parameter to each recursive call.

---

## 3. Implementation Plan

### File to Modify:
- `src/Tree.java`

### Changes:
1. Add import for `java.util.LinkedList` and `java.util.Queue`
2. Implement `bfs()` public method that initializes the queue and calls the recursive helper
3. Implement `bfsRecursive(Queue<TreeNode<T>> queue)` private helper method

### Implementation:
```java
import java.util.LinkedList;
import java.util.Queue;

public class Tree<T> {
    // ... existing code ...

    // Public BFS method
    public void bfs() {
        if (root == null) {
            return;
        }
        Queue<TreeNode<T>> queue = new LinkedList<>();
        queue.add(root);
        bfsRecursive(queue);
    }

    // Recursive helper
    private void bfsRecursive(Queue<TreeNode<T>> queue) {
        if (queue.isEmpty()) {
            return;
        }

        TreeNode<T> current = queue.poll();
        System.out.println(current.getData());

        for (TreeNode<T> child : current.getChildren()) {
            queue.add(child);
        }

        bfsRecursive(queue);
    }
}
```

---

## 4. Verification

After implementation, update `Main.java` to call:
```java
System.out.println("\nBFS Traversal:");
tree.bfs();
```

**Expected Output:**
```
BFS Traversal:
1
2
3
4
5
6
7
8
```
