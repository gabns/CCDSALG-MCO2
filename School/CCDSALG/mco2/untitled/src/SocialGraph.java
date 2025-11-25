import java.io.*;
import java.util.*;

public class SocialGraph {

    // Adjacency List to represent the graph: index = user ID, value = list of friends
    // We use ArrayList because the graph is dynamic and sparse.
    private ArrayList<ArrayList<Integer>> adjList;
    private int numAccounts;
    private boolean isLoaded = false;

    public static void main(String[] args) {
        SocialGraph app = new SocialGraph();
        app.run();
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);

        // Loop for the Main Menu [cite: 74]
        while (true) {
            System.out.println("\nMAIN MENU");
            System.out.println("[1] Load Graph / Read File"); // Added explicit option to load
            System.out.println("[2] Get friend list");
            System.out.println("[3] Get connection");
            System.out.println("[4] Exit");
            System.out.print("Enter your choice: ");

            String input = scanner.nextLine();

            switch (input) {
                case "1":
                    System.out.print("Input file path: ");
                    String filename = scanner.nextLine();
                    loadGraph(filename);
                    break;
                case "2":
                    if (!isLoaded) {
                        System.out.println("Error: Please load a graph first (Option 1).");
                    } else {
                        getFriendList(scanner);
                    }
                    break;
                case "3":
                    if (!isLoaded) {
                        System.out.println("Error: Please load a graph first (Option 1).");
                    } else {
                        getConnection(scanner);
                    }
                    break;
                case "4":
                    System.out.println("Exiting program...");
                    scanner.close();
                    return; // Terminates program
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    /**
     * PART 1: LOADING THE GRAPH [cite: 67]
     * Reads the file format: first line "n e", following lines "u v".
     * Stores data in an Adjacency List.
     */
    private void loadGraph(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line = br.readLine();
            if (line == null) {
                System.out.println("Error: File is empty.");
                return;
            }

            // Parse first line: n (accounts) and e (friendships) [cite: 39]
            String[] parts = line.trim().split("\\s+");
            numAccounts = Integer.parseInt(parts[0]);
            int numFriendships = Integer.parseInt(parts[1]);

            // Initialize Adjacency List with empty lists for each user 0 to n-1 [cite: 38]
            adjList = new ArrayList<>(numAccounts);
            for (int i = 0; i < numAccounts; i++) {
                adjList.add(new ArrayList<>());
            }

            // Read the edges
            for (int i = 0; i < numFriendships; i++) {
                line = br.readLine();
                if (line != null) {
                    String[] edge = line.trim().split("\\s+");
                    int u = Integer.parseInt(edge[0]);
                    int v = Integer.parseInt(edge[1]);

                    // Add edges bi-directionally [cite: 45]
                    adjList.get(u).add(v);
                    adjList.get(v).add(u);
                }
            }

            // Sort lists for cleaner output (optional but good for display)
            for(ArrayList<Integer> friends : adjList) {
                Collections.sort(friends);
            }

            isLoaded = true;
            System.out.println("Graph loaded successfully!");

        } catch (FileNotFoundException e) {
            System.out.println("Error: File not found. Please check the path and try again.");
        } catch (IOException | NumberFormatException | ArrayIndexOutOfBoundsException e) {
            System.out.println("Error reading file: " + e.getMessage());
            isLoaded = false;
        }
    }

    /**
     * PART 2: DISPLAY FRIEND LIST [cite: 75]
     * Displays total friends and the list of friends for a given ID.
     */
    private void getFriendList(Scanner scanner) {
        System.out.print("Enter ID of person: ");
        try {
            int id = Integer.parseInt(scanner.nextLine());

            // Validation: Check if ID exists [cite: 77]
            if (id < 0 || id >= numAccounts) {
                System.out.println("Error: ID " + id + " does not exist in the dataset.");
                return;
            }

            ArrayList<Integer> friends = adjList.get(id);
            System.out.println("Person " + id + " has " + friends.size() + " friends!");

            System.out.print("List of friends: ");
            for (int friend : friends) {
                System.out.print(friend + " ");
            }
            System.out.println(); // New line

        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter a valid integer ID.");
        }
    }

    /**
     * PART 3: DISPLAY CONNECTIONS [cite: 79]
     * Uses Breadth-First Search (BFS) to find the shortest path.
     */
    private void getConnection(Scanner scanner) {
        try {
            System.out.print("Enter ID of first person: ");
            int start = Integer.parseInt(scanner.nextLine());

            System.out.print("Enter ID of second person: ");
            int end = Integer.parseInt(scanner.nextLine());

            // Validation [cite: 81]
            if (start < 0 || start >= numAccounts || end < 0 || end >= numAccounts) {
                System.out.println("Error: One or both IDs do not exist in the dataset.");
                return;
            }

            if (start == end) {
                System.out.println("You are looking for a connection to the same person.");
                return;
            }

            // BFS Initialization
            boolean[] visited = new boolean[numAccounts];
            int[] parent = new int[numAccounts]; // To reconstruct the path
            Arrays.fill(parent, -1);

            Queue<Integer> queue = new LinkedList<>();

            visited[start] = true;
            queue.add(start);

            boolean found = false;

            // BFS Loop
            while (!queue.isEmpty()) {
                int u = queue.poll();

                if (u == end) {
                    found = true;
                    break;
                }

                for (int v : adjList.get(u)) {
                    if (!visited[v]) {
                        visited[v] = true;
                        parent[v] = u; // Keep track of who introduced us to v
                        queue.add(v);
                    }
                }
            }

            if (found) {
                System.out.println("There is a connection from " + start + " to " + end + "!");
                printPath(parent, start, end);
            } else {
                // Connection not found [cite: 85]
                System.out.println("Cannot find a connection between " + start + " and " + end);
            }

        } catch (NumberFormatException e) {
            System.out.println("Error: Please enter valid integer IDs.");
        }
    }

    // Helper method to reconstruct and print the path from source to destination
    private void printPath(int[] parent, int start, int end) {
        Stack<Integer> pathStack = new Stack<>();
        int curr = end;

        // Backtrack from end to start using the parent array
        while (curr != -1) {
            pathStack.push(curr);
            curr = parent[curr];
        }

        // The stack now has [Start, ..., End]. Pop to print in order.
        int from = pathStack.pop();
        while (!pathStack.isEmpty()) {
            int to = pathStack.pop();
            // Format: "a is friends with b" [cite: 148]
            System.out.println(from + " is friends with " + to);
            from = to;
        }
    }
}