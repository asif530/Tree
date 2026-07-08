import java.util.LinkedList;
import java.util.Queue;

public class Tree<T> {
    private TreeNode<T> root;

    public Tree() {
        this.root = null;
    }

    public Tree(T rootData) {
        this.root = new TreeNode<>(rootData);
    }

    public TreeNode<T> getRoot() {
        return root;
    }

    public void setRoot(TreeNode<T> root) {
        this.root = root;
    }

    public void setRoot(T rootData) {
        this.root = new TreeNode<>(rootData);
    }

    public boolean isEmpty() {
        return root == null;
    }

    // BFS traversal using recursive approach
    public void bfs() {
        if (root == null) {
            return;
        }
        Queue<TreeNode<T>> queue = new LinkedList<>();
        queue.add(root);
        bfsRecursive(queue);
    }

    // Recursive helper for BFS
    private void bfsRecursive(Queue<TreeNode<T>> queue) {
        if (queue.isEmpty()) {
            return;
        }

        TreeNode<T> current = queue.poll();
        System.out.println(current.getData());

        /*This line adds all child nodes of the current node to the queue.
        It retrieves the children collection from the current node using getChildren()
        and adds them all at once to the queue using addAll().
        This ensures that in BFS (breadth-first search), all nodes at the current level are processed before moving to the next level.*/
        queue.addAll(current.getChildren());

        bfsRecursive(queue);
    }

    // DFS traversal using recursive approach (Pre-order)
    public void dfs() {
        dfsRecursive(root);
    }

    // Recursive helper for DFS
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