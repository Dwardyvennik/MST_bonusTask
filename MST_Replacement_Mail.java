import java.util.*;

public class MST_Replacement_Mail {

    static class Edge implements Comparable<Edge> {
        int src, dest, weight;

        public Edge(int src, int dest, int weight) {
            this.src = src;
            this.dest = dest;
            this.weight = weight;
        }

        @Override
        public int compareTo(Edge other) {
            return Integer.compare(this.weight, other.weight);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Edge edge = (Edge) obj;
            return src == edge.src && dest == edge.dest && weight == edge.weight;
        }

        @Override
        public int hashCode() {
            return Objects.hash(src, dest, weight);
        }

        @Override
        public String toString() {
            return String.format("(%d-%d: %d)", src, dest, weight);
        }
    }

    static class Graph {
        int vertices;
        List<Edge> edges;
        List<Edge>[] adjacencyList;

        @SuppressWarnings("unchecked")
        public Graph(int vertices) {
            this.vertices = vertices;
            this.edges = new ArrayList<>();
            this.adjacencyList = new ArrayList[vertices];
            for (int i = 0; i < vertices; i++) {
                adjacencyList[i] = new ArrayList<>();
            }
        }

        public void addEdge(int src, int dest, int weight) {
            Edge edge = new Edge(src, dest, weight);
            edges.add(edge);
            adjacencyList[src].add(edge);
            adjacencyList[dest].add(new Edge(dest, src, weight)); // Undirected graph
        }
    }

    static class Subset {
        int parent, rank;

        public Subset(int parent, int rank) {
            this.parent = parent;
            this.rank = rank;
        }
    }

    // Kruskal's algorithm to build MST
    public static List<Edge> buildMST(Graph graph) {
        List<Edge> mst = new ArrayList<>();
        Collections.sort(graph.edges);

        Subset[] subsets = new Subset[graph.vertices];
        for (int i = 0; i < graph.vertices; i++) {
            subsets[i] = new Subset(i, 0);
        }

        int edgesAdded = 0;
        int edgeIndex = 0;

        while (edgesAdded < graph.vertices - 1 && edgeIndex < graph.edges.size()) {
            Edge nextEdge = graph.edges.get(edgeIndex++);

            int x = find(subsets, nextEdge.src);
            int y = find(subsets, nextEdge.dest);

            if (x != y) {
                mst.add(nextEdge);
                union(subsets, x, y);
                edgesAdded++;
            }
        }

        return mst;
    }

    private static int find(Subset[] subsets, int i) {
        if (subsets[i].parent != i) {
            subsets[i].parent = find(subsets, subsets[i].parent);
        }
        return subsets[i].parent;
    }

    private static void union(Subset[] subsets, int x, int y) {
        int rootX = find(subsets, x);
        int rootY = find(subsets, y);

        if (subsets[rootX].rank < subsets[rootY].rank) {
            subsets[rootX].parent = rootY;
        } else if (subsets[rootX].rank > subsets[rootY].rank) {
            subsets[rootY].parent = rootX;
        } else {
            subsets[rootY].parent = rootX;
            subsets[rootX].rank++;
        }
    }

    // Remove an edge from MST and find replacement
    public static Edge findReplacementEdge(Graph graph, List<Edge> mst, Edge edgeToRemove) {
        // Create MST without the removed edge
        List<Edge> mstWithoutEdge = new ArrayList<>();
        for (Edge edge : mst) {
            if (!edge.equals(edgeToRemove)) {
                mstWithoutEdge.add(edge);
            }
        }

        // Find the two components created by removal
        Map<Integer, Integer> componentMap = findComponents(mstWithoutEdge, graph.vertices);

        // Find the minimum weight edge that connects the two components
        Edge replacementEdge = null;
        int minWeight = Integer.MAX_VALUE;

        for (Edge edge : graph.edges) {
            int compSrc = componentMap.get(edge.src);
            int compDest = componentMap.get(edge.dest);

            // If edge connects different components and is not the removed edge
            if (compSrc != compDest && !edge.equals(edgeToRemove)) {
                if (edge.weight < minWeight) {
                    minWeight = edge.weight;
                    replacementEdge = edge;
                }
            }
        }

        return replacementEdge;
    }

    // Find connected components using BFS
    private static Map<Integer, Integer> findComponents(List<Edge> edges, int vertices) {
        Map<Integer, Integer> componentMap = new HashMap<>();
        boolean[] visited = new boolean[vertices];
        int componentId = 0;

        // Build adjacency list from edges
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < vertices; i++) {
            adj.add(new ArrayList<>());
        }

        for (Edge edge : edges) {
            adj.get(edge.src).add(edge.dest);
            adj.get(edge.dest).add(edge.src);
        }

        // Perform BFS to find components
        for (int i = 0; i < vertices; i++) {
            if (!visited[i]) {
                Queue<Integer> queue = new LinkedList<>();
                queue.add(i);
                visited[i] = true;
                componentMap.put(i, componentId);

                while (!queue.isEmpty()) {
                    int current = queue.poll();
                    for (int neighbor : adj.get(current)) {
                        if (!visited[neighbor]) {
                            visited[neighbor] = true;
                            componentMap.put(neighbor, componentId);
                            queue.add(neighbor);
                        }
                    }
                }
                componentId++;
            }
        }

        return componentMap;
    }

    // Display components after edge removal
    public static void displayComponents(Map<Integer, Integer> componentMap) {
        Map<Integer, List<Integer>> components = new HashMap<>();

        for (Map.Entry<Integer, Integer> entry : componentMap.entrySet()) {
            int vertex = entry.getKey();
            int compId = entry.getValue();
            components.computeIfAbsent(compId, k -> new ArrayList<>()).add(vertex);
        }

        System.out.println("Components after edge removal:");
        for (Map.Entry<Integer, List<Integer>> entry : components.entrySet()) {
            Collections.sort(entry.getValue());
            System.out.println("Component " + entry.getKey() + ": " + entry.getValue());
        }
    }

    public static void main(String[] args) {
        // Create a sample graph
        Graph graph = new Graph(6);

        // Add edges (src, dest, weight)
        graph.addEdge(0, 1, 4);
        graph.addEdge(0, 2, 4);
        graph.addEdge(1, 2, 2);
        graph.addEdge(1, 0, 4);
        graph.addEdge(2, 0, 4);
        graph.addEdge(2, 1, 2);
        graph.addEdge(2, 3, 3);
        graph.addEdge(2, 5, 2);
        graph.addEdge(2, 4, 4);
        graph.addEdge(3, 2, 3);
        graph.addEdge(3, 4, 3);
        graph.addEdge(4, 2, 4);
        graph.addEdge(4, 3, 3);
        graph.addEdge(5, 2, 2);
        graph.addEdge(5, 4, 3);

        // Build MST
        System.out.println("Building Minimum Spanning Tree...");
        List<Edge> mst = buildMST(graph);

        // Display original MST
        System.out.println("\nOriginal MST Edges:");
        int totalWeight = 0;
        for (Edge edge : mst) {
            System.out.println(edge);
            totalWeight += edge.weight;
        }
        System.out.println("Total MST Weight: " + totalWeight);

        // Remove an edge from MST (let's remove the first edge for demonstration)
        if (!mst.isEmpty()) {
            Edge edgeToRemove = mst.get(0);
            System.out.println("\nRemoving edge: " + edgeToRemove);

            // Find components after removal
            List<Edge> mstWithoutEdge = new ArrayList<>(mst);
            mstWithoutEdge.remove(edgeToRemove);
            Map<Integer, Integer> componentMap = findComponents(mstWithoutEdge, graph.vertices);
            displayComponents(componentMap);

            // Find replacement edge
            System.out.println("\nFinding replacement edge...");
            Edge replacementEdge = findReplacementEdge(graph, mst, edgeToRemove);

            if (replacementEdge != null) {
                System.out.println("Replacement edge found: " + replacementEdge);

                // Build new MST
                List<Edge> newMST = new ArrayList<>(mstWithoutEdge);
                newMST.add(replacementEdge);

                System.out.println("\nNew MST Edges:");
                int newTotalWeight = 0;
                for (Edge edge : newMST) {
                    System.out.println(edge);
                    newTotalWeight += edge.weight;
                }
                System.out.println("New Total MST Weight: " + newTotalWeight);
            } else {
                System.out.println("No replacement edge found! Graph might be disconnected.");
            }
        }
    }
}