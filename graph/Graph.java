import java.util.*;

public class Graph<T> {
    private Map<T, List<T>> adjacencyList;

    public Graph() {
        this.adjacencyList = new HashMap<>();
    }

    // Add a vertex to the graph
    public void addVertex(T vertex) {
        adjacencyList.putIfAbsent(vertex, new ArrayList<>());
    }

    // Add an edge between two vertices (undirected)
    public void addEdge(T source, T destination) {
        addVertex(source);
        addVertex(destination);
        adjacencyList.get(source).add(destination);
        adjacencyList.get(destination).add(source);
    }

    // Add a directed edge
    public void addDirectedEdge(T source, T destination) {
        addVertex(source);
        addVertex(destination);
        adjacencyList.get(source).add(destination);
    }

    // Get neighbors of a vertex
    public List<T> getNeighbors(T vertex) {
        return adjacencyList.getOrDefault(vertex, new ArrayList<>());
    }

    // BFS traversal starting from a given vertex
    public void bfs(T start) {
        if (!adjacencyList.containsKey(start)) {
            System.out.println("Vertex not found in graph");
            return;
        }

        Set<T> visited = new HashSet<>();
        Queue<T> queue = new LinkedList<>();

        visited.add(start);
        queue.add(start);

        System.out.println("BFS Traversal:");
        while (!queue.isEmpty()) {
            T current = queue.poll();
            System.out.println(current);

            for (T neighbor : getNeighbors(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    queue.add(neighbor);
                }
            }
        }
    }

    // DFS traversal starting from a given vertex
    public void dfs(T start) {
        if (!adjacencyList.containsKey(start)) {
            System.out.println("Vertex not found in graph");
            return;
        }

        Set<T> visited = new HashSet<>();
        System.out.println("DFS Traversal:");
        dfsRecursive(start, visited);
    }

    // Recursive helper for DFS
    private void dfsRecursive(T vertex, Set<T> visited) {
        visited.add(vertex);
        System.out.println(vertex);

        for (T neighbor : getNeighbors(vertex)) {
            if (!visited.contains(neighbor)) {
                dfsRecursive(neighbor, visited);
            }
        }
    }

    // Print the graph structure
    public void printGraph() {
        System.out.println("Graph Structure:");
        for (T vertex : adjacencyList.keySet()) {
            System.out.println(vertex + " -> " + adjacencyList.get(vertex));
        }
    }
}
