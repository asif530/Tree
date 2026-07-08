public class GraphMain {
    public static void main(String[] args) {
        // Create a graph with Integer vertices
        Graph<Integer> graph = new Graph<>();

        // Build graph structure:
        //     1 --- 2
        //     |     |
        //     3 --- 4 --- 5
        //           |
        //           6

        graph.addEdge(1, 2);
        graph.addEdge(1, 3);
        graph.addEdge(2, 4);
        graph.addEdge(3, 4);
        graph.addEdge(4, 5);
        graph.addEdge(4, 6);

        graph.printGraph();

        System.out.println();
        graph.bfs(1);

        System.out.println();
        graph.dfs(1);
    }
}
