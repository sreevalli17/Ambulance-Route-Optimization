import javax.swing.*;
import java.awt.*;
import java.util.*;

public class AmbulanceRouteOptimization extends JFrame {

    JTextField sourceField, destinationField;
    JTextArea resultArea;

    static class Edge {
        int destination, weight;

        Edge(int destination, int weight) {
            this.destination = destination;
            this.weight = weight;
        }
    }

    static class Node implements Comparable<Node> {
        int vertex, distance;

        Node(int vertex, int distance) {
            this.vertex = vertex;
            this.distance = distance;
        }

        @Override
        public int compareTo(Node other) {
            return this.distance - other.distance;
        }
    }

    String[] locations = {
            "BITM College",
            "Cowl Bazaar Junction",
            "Gandhi Nagar Circle",
            "Railway Station",
            "Hospet Road Junction",
            "VIMS Hospital",
            "Ballari District Hospital",
            "KIMS Hospital"
    };

    ArrayList<ArrayList<Edge>> graph;

    public AmbulanceRouteOptimization() {

        setTitle("Ambulance Emergency Route Optimization System");
        setSize(800, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(null);

        JLabel title = new JLabel(
                "AMBULANCE EMERGENCY ROUTE OPTIMIZATION SYSTEM");
        title.setFont(new Font("Arial", Font.BOLD, 18));
        title.setBounds(120, 20, 600, 30);
        add(title);

        JLabel sourceLabel = new JLabel("Source Location:");
        sourceLabel.setBounds(80, 80, 150, 30);
        add(sourceLabel);

        sourceField = new JTextField();
        sourceField.setBounds(250, 80, 250, 30);
        add(sourceField);

        JLabel destinationLabel = new JLabel("Destination Location:");
        destinationLabel.setBounds(80, 130, 150, 30);
        add(destinationLabel);

        destinationField = new JTextField();
        destinationField.setBounds(250, 130, 250, 30);
        add(destinationField);

        JButton routeButton = new JButton("Find Shortest Route");
        routeButton.setBounds(250, 190, 180, 35);
        add(routeButton);

        JButton clearButton = new JButton("Clear");
        clearButton.setBounds(450, 190, 100, 35);
        add(clearButton);

        resultArea = new JTextArea();
        resultArea.setEditable(false);
        resultArea.setFont(new Font("Monospaced",
                Font.PLAIN, 14));

        JScrollPane scrollPane =
                new JScrollPane(resultArea);
        scrollPane.setBounds(80, 250, 620, 220);
        add(scrollPane);

        buildGraph();

        routeButton.addActionListener(e -> {

            String sourceName =
                    sourceField.getText().trim();

            String destinationName =
                    destinationField.getText().trim();

            int source =
                    getLocationIndex(sourceName);

            int destination =
                    getLocationIndex(destinationName);

            if (source == -1 || destination == -1) {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid Location!\n\nAvailable Locations:\n\n"
                                + String.join("\n", locations)
                );

                return;
            }

            findShortestPath(source, destination);
        });

        clearButton.addActionListener(e -> {
            sourceField.setText("");
            destinationField.setText("");
            resultArea.setText("");
        });

        setVisible(true);
    }

    private int getLocationIndex(String name) {

        for (int i = 0; i < locations.length; i++) {

            if (locations[i].equalsIgnoreCase(name)) {
                return i;
            }
        }

        return -1;
    }

    private void buildGraph() {

        graph = new ArrayList<>();

        for (int i = 0; i < locations.length; i++) {
            graph.add(new ArrayList<>());
        }

        addEdge(0, 1, 3); // BITM - Cowl Bazaar
        addEdge(1, 2, 2); // Cowl Bazaar - Gandhi Nagar
        addEdge(1, 3, 4); // Cowl Bazaar - Railway Station
        addEdge(2, 5, 2); // Gandhi Nagar - VIMS
        addEdge(2, 6, 3); // Gandhi Nagar - District Hospital
        addEdge(3, 7, 2); // Railway Station - KIMS
        addEdge(4, 7, 3); // Hospet Road - KIMS
        addEdge(0, 4, 6); // BITM - Hospet Road
    }

    private void addEdge(int u, int v, int w) {

        graph.get(u).add(new Edge(v, w));
        graph.get(v).add(new Edge(u, w));
    }

    private void findShortestPath(int source,
                                  int destination) {

        int n = locations.length;

        int[] dist = new int[n];
        int[] parent = new int[n];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);

        PriorityQueue<Node> pq =
                new PriorityQueue<>();

        dist[source] = 0;

        pq.add(new Node(source, 0));

        while (!pq.isEmpty()) {

            Node current = pq.poll();

            for (Edge edge :
                    graph.get(current.vertex)) {

                int newDistance =
                        dist[current.vertex]
                                + edge.weight;

                if (newDistance <
                        dist[edge.destination]) {

                    dist[edge.destination] =
                            newDistance;

                    parent[edge.destination] =
                            current.vertex;

                    pq.add(
                            new Node(
                                    edge.destination,
                                    newDistance
                            )
                    );
                }
            }
        }

        ArrayList<String> path =
                new ArrayList<>();

        int current = destination;

        while (current != -1) {

            path.add(locations[current]);
            current = parent[current];
        }

        Collections.reverse(path);

        resultArea.setText("");

        resultArea.append(
                "===== SHORTEST ROUTE =====\n\n");

        for (String p : path) {

            resultArea.append(p + "\n");
        }

        resultArea.append(
                "\n----------------------------");

        resultArea.append(
                "\nTotal Distance : "
                        + dist[destination]
                        + " km");

        resultArea.append(
                "\nEstimated Time : "
                        + (dist[destination] * 2)
                        + " Minutes");

        resultArea.append(
                "\n\nRoute Generated Successfully");
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                AmbulanceRouteOptimization::new
        );
    }
}