public class Main {
    public static void main(String[] args) {
        // Create a tree with Integer values
        Tree<Integer> tree = new Tree<>(1);

        // Build tree structure:
        //           1
        //        /  |  \
        //       2   3   4
        //      / \     / \
        //     5   6   7   8

        TreeNode<Integer> root = tree.getRoot();

        TreeNode<Integer> node2 = root.addChild(2);
        TreeNode<Integer> node3 = root.addChild(3);
        TreeNode<Integer> node4 = root.addChild(4);

        node2.addChild(5);
        node2.addChild(6);

        node4.addChild(7);
        node4.addChild(8);

//        System.out.println("Tree created successfully!");
//        System.out.println("Root: " + root.getData());
//        System.out.println("Root's children: " + root.getChildren());
//        System.out.println("Node 2's children: " + node2.getChildren());
//        System.out.println("Node 3 is leaf: " + node3.isLeaf());
//        System.out.println("Node 4's children: " + node4.getChildren());

        System.out.println("\nBFS Traversal:");
        tree.bfs();

//        System.out.println("\nDFS Traversal:");
//        tree.dfs();
    }
}