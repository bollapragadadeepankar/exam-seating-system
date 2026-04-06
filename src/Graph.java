import java.util.*;

public class Graph {
    private int V; // Number of Vertices in Graph
    private LinkedList<Integer>[] adj; //Adjacency List

    @SuppressWarnings("unchecked")
    Graph(int v) {
        V = v;
        adj = new LinkedList[v]; // Creating adjacency list of size V
        for (int i = 0; i < v; ++i)
            adj[i] = new LinkedList(); // adj[i] stores neighbors of vertex i
    }
    /*
    *  Adds an undirected conflict edge between two students in the adjacency list.
    *  This represents that student1 and student2 cannot be assigned to the same room.
    */
    void addConflict(int student1, int student2) {
        adj[student1].add(student2);
        adj[student2].add(student1);
    }

    /*
    *  Performs greedy graph coloring on the conflict graph using the first-fit strategy.
    *  Assigns the smallest possible color (room) to each student that doesn't conflict
       with already colored neighbors.
     */
    public void greedyColoring(int[] result) {
        // Initialize all vertices as uncolored (-1)
        Arrays.fill(result, -1);
        //Assigning color 0 to 1st vertex as starting point
        result[0] = 0;
        boolean[] available = new boolean[V];
        for (int u = 1; u < V; u++) {
            Arrays.fill(available, true);
            // Mark colors used by already-colored neighbors as unavailable
            for (int neighbor : adj[u]) {
                // Skipping uncolored neighbors
                if (result[neighbor] != -1)
                    available[result[neighbor]] = false;
            }
            // Finding first available color
            int color;
            for (color = 0; color < V; color++) {
                if (available[color]) break;
            }
            // Assigning the found color to current vertex
            result[u] = color;
        }
    }

    // Checking if color 'c' is safe to assign to vertex 'v'
    boolean isSafe(int v, int color[], int c) {
        for (int neighbor : adj[v]) {
            // If any neighbor has the same color 'c'
            if (color[neighbor] == c) return false;
        }
        // No conflicts found, color is safe
        return true;
    }

    // Tries to color vertices 0 to V-1 using at most 'm' colors
    boolean graphColoringUtil(int[] color, int v, int m) {
        //Base Case
        if (v == V) return true;

        // Trying all possible colors (0 to m-1) for current vertex v
        for (int c = 0; c < m; c++) {
            if (isSafe(v, color, c)) {
                color[v] = c;
                // Recursively trying to color next vertex
                if (graphColoringUtil(color, v + 1, m))
                    return true;
                // Backtracking to remove the color if it doesn't lead to solution
                color[v] = -1;
            }
        }
        // No valid coloring possible with current choices
        return false;
    }

    boolean canColorWithM(int[] color, int m) {
        // Initialize all vertices as uncolored (-1)
        Arrays.fill(color, -1);

        // Started coloring from vertex 0 with m colors
        return graphColoringUtil(color, 0, m);
    }
}
