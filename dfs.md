# DFS Implementation Plan

## 1. What is DFS (Depth-First Search)?

DFS is a tree/graph traversal algorithm that explores as **deep as possible** along each branch before backtracking. It goes down one path until it reaches a leaf node, then backtracks to explore other branches.

### Characteristics:
- **Depth-first traversal**: Visits nodes by going as deep as possible first
- **Uses a Stack**: LIFO (Last-In-First-Out) data structure (or recursion's call stack)
- **Memory efficient**: Uses less memory than BFS for deep trees
- **Three variations**: Pre-order, In-order, Post-order

### Visual Example with our tree:
```
         1          <- Start here
      /  |  \
     2   3   4
    / \     / \
   5   6   7   8

DFS Pre-order: 1 → 2 → 5 → 6 → 3 → 4 → 7 → 8
(Visit node, then recursively visit children left to right)
```

---

## 2. DFS Algorithm (Pseudocode)

### Recursive Approach (Natural for DFS):
```
DFS(node):
    if node is null:
        return

    visit(node)  // Pre-order: visit before children

    for each child in node.children:
        DFS(child)

    // Post-order would visit here: visit(node)
```

### Iterative Approach (Using Stack):
```
DFS(root):
    if root is null:
        return

    stack = empty stack
    stack.push(root)

    while stack is not empty:
        node = stack.pop()
        visit(node)

        // Push children in reverse order for left-to-right traversal
        for each child in node.children (reversed):
            stack.push(child)
```

**Note**: DFS is naturally recursive. The iterative version uses an explicit stack to simulate the call stack.

---

## 3. DFS Variations

### Pre-order (Root → Children)
```
visit(node)
for each child: DFS(child)
```
Output: `1 → 2 → 5 → 6 → 3 → 4 → 7 → 8`

### Post-order (Children → Root)
```
for each child: DFS(child)
visit(node)
```
Output: `5 → 6 → 2 → 3 → 7 → 8 → 4 → 1`

---

## 4. Implementation Plan

### File to Modify:
- `src/Tree.java`

### Changes:
1. Implement `dfs()` public method that calls the recursive helper with the root
2. Implement `dfsRecursive(TreeNode<T> node)` private helper method

### Implementation:
```java
public class Tree<T> {
    // ... existing code ...

    // Public DFS method (Pre-order traversal)
    public void dfs() {
        dfsRecursive(root);
    }

    // Recursive helper
    private void dfsRecursive(TreeNode<T> node) {
        if (node == null) {
            return;
        }

        // Pre-order: visit node first
        System.out.println(node.getData());

        // Then recursively visit all children
        for (TreeNode<T> child : node.getChildren()) {
            dfsRecursive(child);
        }
    }
}
```

---

## 5. Use Cases of DFS

### 1. **File System Traversal**
- Exploring directory structures recursively
- Finding all files in nested folders
- Calculating total size of a directory and its subdirectories

### 2. **Maze Solving**
- Finding a path from start to end
- Exploring all possible routes
- Backtracking when hitting dead ends

### 3. **Topological Sorting**
- Ordering tasks with dependencies
- Build systems (compile order)
- Course prerequisite scheduling

### 4. **Cycle Detection**
- Detecting cycles in graphs
- Finding circular dependencies
- Deadlock detection in operating systems

### 5. **Path Finding**
- Finding if a path exists between two nodes
- Generating all possible paths
- Solving puzzles (Sudoku, N-Queens)

### 6. **Tree Operations**
- Calculating tree height/depth
- Finding lowest common ancestor
- Serializing/deserializing trees

### 7. **Expression Evaluation**
- Parsing mathematical expressions (expression trees)
- Compiler syntax tree traversal
- Evaluating nested operations

### 8. **Web Crawling**
- Following links deeply before breadth
- Scraping nested pages
- Site mapping

### 9. **Game AI**
- Decision trees
- Minimax algorithm for games (Chess, Tic-tac-toe)
- Exploring game states

### 10. **Connected Components**
- Finding all connected nodes in a graph
- Image segmentation (flood fill)
- Social network analysis

---

## 6. BFS vs DFS Comparison

| Aspect | DFS | BFS |
|--------|-----|-----|
| Data Structure | Stack (LIFO) | Queue (FIFO) |
| Memory | O(h) - height | O(w) - width |
| Shortest Path | No guarantee | Yes (unweighted) |
| Complete | No (infinite paths) | Yes |
| Best for | Deep trees, path existence | Shallow trees, shortest path |

---

## 7. Verification

After implementation, update `Main.java` to call:
```java
System.out.println("\nDFS Traversal:");
tree.dfs();
```

**Expected Output:**
```
DFS Traversal:
1
2
5
6
3
4
7
8
```
