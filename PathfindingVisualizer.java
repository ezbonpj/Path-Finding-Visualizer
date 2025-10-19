
/*
Features:

4 Algorithms: A*, Dijkstra, BFS, and DFS
Interactive Controls: Draw walls with left-click, erase with right-click
Start/End Points: Shift+click to move them around
Visual Animation: Watch the algorithms explore in real-time
Random Maze Generator: Quick way to create obstacles
Color Coding:

Green = Start, Red = End
Black = Walls
Light blue = Visited cells
Light green = Frontier (cells being explored)
Gold = Final path

User Instructions:
Shift + Left Click = Move start point (green) 
Shift + Right Click = Move end point (red) 
Left Click = Draw walls
Right Click = Erase walls
 */

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class PathfindingVisualizer extends JFrame {
    private static final int ROWS = 30;
    private static final int COLS = 50;
    private static final int CELL_SIZE = 20;
    
    private Cell[][] grid;
    private Cell startCell;
    private Cell endCell;
    private boolean isDrawingWalls = false;
    private boolean isErasingWalls = false;
    private String currentAlgorithm = "A*";
    private JLabel statusLabel;
    
    // Cell types
    private static final int EMPTY = 0;
    private static final int WALL = 1;
    private static final int START = 2;
    private static final int END = 3;
    private static final int VISITED = 4;
    private static final int PATH = 5;
    private static final int FRONTIER = 6;
    
    public PathfindingVisualizer() {
        setTitle("Pathfinding Visualizer");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        
        // Initialize grid
        grid = new Cell[ROWS][COLS];
        GridPanel gridPanel = new GridPanel();
        
        // Control panel
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new FlowLayout());
        
        String[] algorithms = {"A*", "Dijkstra", "BFS", "DFS"};
        JComboBox<String> algoSelector = new JComboBox<>(algorithms);
        algoSelector.addActionListener(e -> currentAlgorithm = (String) algoSelector.getSelectedItem());
        
        JButton startBtn = new JButton("Start");
        startBtn.addActionListener(e -> startPathfinding());
        
        JButton clearPathBtn = new JButton("Clear Path");
        clearPathBtn.addActionListener(e -> clearPath());
        
        JButton clearAllBtn = new JButton("Clear All");
        clearAllBtn.addActionListener(e -> clearAll());
        
        JButton randomMazeBtn = new JButton("Random Maze");
        randomMazeBtn.addActionListener(e -> generateRandomMaze());
        
        statusLabel = new JLabel("Left-click: Draw walls | Right-click: Erase | Shift+Left: Set start | Shift+Right: Set end");
        
        controlPanel.add(new JLabel("Algorithm:"));
        controlPanel.add(algoSelector);
        controlPanel.add(startBtn);
        controlPanel.add(clearPathBtn);
        controlPanel.add(clearAllBtn);
        controlPanel.add(randomMazeBtn);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(controlPanel, BorderLayout.NORTH);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);
        
        add(gridPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
        
        pack();
        setLocationRelativeTo(null);
        
        // Set default start and end
        startCell = grid[ROWS/2][5];
        startCell.type = START;
        endCell = grid[ROWS/2][COLS-6];
        endCell.type = END;
        gridPanel.repaint();
    }
    
    class GridPanel extends JPanel {
        public GridPanel() {
            setPreferredSize(new Dimension(COLS * CELL_SIZE, ROWS * CELL_SIZE));
            setBackground(Color.WHITE);
            
            // Initialize cells
            for (int i = 0; i < ROWS; i++) {
                for (int j = 0; j < COLS; j++) {
                    grid[i][j] = new Cell(i, j);
                }
            }
            
            MouseAdapter mouseAdapter = new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    handleMouseEvent(e);
                }
                
                @Override
                public void mouseDragged(MouseEvent e) {
                    handleMouseEvent(e);
                }
            };
            
            addMouseListener(mouseAdapter);
            addMouseMotionListener(mouseAdapter);
        }
        
        private void handleMouseEvent(MouseEvent e) {
            int col = e.getX() / CELL_SIZE;
            int row = e.getY() / CELL_SIZE;
            
            if (row >= 0 && row < ROWS && col >= 0 && col < COLS) {
                Cell cell = grid[row][col];
                
                if (e.isShiftDown() && SwingUtilities.isLeftMouseButton(e)) {
                    // Set start point with Shift + Left Click
                    if (cell != startCell && cell != endCell) {
                        startCell.type = EMPTY;
                        startCell = cell;
                        startCell.type = START;
                    }
                } else if (e.isShiftDown() && SwingUtilities.isRightMouseButton(e)) {
                    // Set end point with Shift + Right Click
                    if (cell != startCell && cell != endCell) {
                        endCell.type = EMPTY;
                        endCell = cell;
                        endCell.type = END;
                    }
                } else if (SwingUtilities.isLeftMouseButton(e)) {
                    // Draw walls
                    if (cell != startCell && cell != endCell) {
                        cell.type = WALL;
                    }
                } else if (SwingUtilities.isRightMouseButton(e)) {
                    // Erase walls
                    if (cell.type == WALL) {
                        cell.type = EMPTY;
                    }
                }
                repaint();
            }
        }
        
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            
            for (int i = 0; i < ROWS; i++) {
                for (int j = 0; j < COLS; j++) {
                    Cell cell = grid[i][j];
                    
                    switch (cell.type) {
                        case WALL:
                            g.setColor(new Color(40, 40, 40));
                            break;
                        case START:
                            g.setColor(new Color(0, 200, 0));
                            break;
                        case END:
                            g.setColor(new Color(200, 0, 0));
                            break;
                        case VISITED:
                            g.setColor(new Color(135, 206, 250));
                            break;
                        case PATH:
                            g.setColor(new Color(255, 215, 0));
                            break;
                        case FRONTIER:
                            g.setColor(new Color(144, 238, 144));
                            break;
                        default:
                            g.setColor(Color.WHITE);
                    }
                    
                    g.fillRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                    g.setColor(new Color(200, 200, 200));
                    g.drawRect(j * CELL_SIZE, i * CELL_SIZE, CELL_SIZE, CELL_SIZE);
                }
            }
        }
    }
    
    class Cell {
        int row, col, type;
        double g, h, f;
        Cell parent;
        
        Cell(int row, int col) {
            this.row = row;
            this.col = col;
            this.type = EMPTY;
            this.g = Double.MAX_VALUE;
            this.h = 0;
            this.f = Double.MAX_VALUE;
        }
        
        void reset() {
            g = Double.MAX_VALUE;
            h = 0;
            f = Double.MAX_VALUE;
            parent = null;
        }
    }
    
    private void startPathfinding() {
        clearPath();
        statusLabel.setText("Running " + currentAlgorithm + "...");
        
        new Thread(() -> {
            boolean found = false;
            switch (currentAlgorithm) {
                case "A*":
                    found = aStar();
                    break;
                case "Dijkstra":
                    found = dijkstra();
                    break;
                case "BFS":
                    found = bfs();
                    break;
                case "DFS":
                    found = dfs();
                    break;
            }
            
            String result = found ? "Path found!" : "No path exists!";
            SwingUtilities.invokeLater(() -> statusLabel.setText(result));
        }).start();
    }
    
    private boolean aStar() {
        PriorityQueue<Cell> openSet = new PriorityQueue<>(Comparator.comparingDouble(c -> c.f));
        Set<Cell> closedSet = new HashSet<>();
        
        startCell.g = 0;
        startCell.h = heuristic(startCell, endCell);
        startCell.f = startCell.h;
        openSet.add(startCell);
        
        while (!openSet.isEmpty()) {
            Cell current = openSet.poll();
            
            if (current == endCell) {
                reconstructPath(current);
                return true;
            }
            
            closedSet.add(current);
            if (current != startCell && current != endCell) {
                current.type = VISITED;
                repaint();
                sleep(10);
            }
            
            for (Cell neighbor : getNeighbors(current)) {
                if (closedSet.contains(neighbor) || neighbor.type == WALL) continue;
                
                double tentativeG = current.g + 1;
                
                if (tentativeG < neighbor.g) {
                    neighbor.parent = current;
                    neighbor.g = tentativeG;
                    neighbor.h = heuristic(neighbor, endCell);
                    neighbor.f = neighbor.g + neighbor.h;
                    
                    if (!openSet.contains(neighbor)) {
                        openSet.add(neighbor);
                        if (neighbor != endCell) {
                            neighbor.type = FRONTIER;
                            repaint();
                        }
                    }
                }
            }
        }
        return false;
    }
    
    private boolean dijkstra() {
        PriorityQueue<Cell> pq = new PriorityQueue<>(Comparator.comparingDouble(c -> c.g));
        Set<Cell> visited = new HashSet<>();
        
        startCell.g = 0;
        pq.add(startCell);
        
        while (!pq.isEmpty()) {
            Cell current = pq.poll();
            
            if (visited.contains(current)) continue;
            visited.add(current);
            
            if (current == endCell) {
                reconstructPath(current);
                return true;
            }
            
            if (current != startCell && current != endCell) {
                current.type = VISITED;
                repaint();
                sleep(10);
            }
            
            for (Cell neighbor : getNeighbors(current)) {
                if (visited.contains(neighbor) || neighbor.type == WALL) continue;
                
                double newDist = current.g + 1;
                if (newDist < neighbor.g) {
                    neighbor.g = newDist;
                    neighbor.parent = current;
                    pq.add(neighbor);
                    if (neighbor != endCell) {
                        neighbor.type = FRONTIER;
                        repaint();
                    }
                }
            }
        }
        return false;
    }
    
    private boolean bfs() {
        Queue<Cell> queue = new LinkedList<>();
        Set<Cell> visited = new HashSet<>();
        
        queue.add(startCell);
        visited.add(startCell);
        
        while (!queue.isEmpty()) {
            Cell current = queue.poll();
            
            if (current == endCell) {
                reconstructPath(current);
                return true;
            }
            
            if (current != startCell && current != endCell) {
                current.type = VISITED;
                repaint();
                sleep(10);
            }
            
            for (Cell neighbor : getNeighbors(current)) {
                if (!visited.contains(neighbor) && neighbor.type != WALL) {
                    visited.add(neighbor);
                    neighbor.parent = current;
                    queue.add(neighbor);
                    if (neighbor != endCell) {
                        neighbor.type = FRONTIER;
                        repaint();
                    }
                }
            }
        }
        return false;
    }
    
    private boolean dfs() {
        Stack<Cell> stack = new Stack<>();
        Set<Cell> visited = new HashSet<>();
        
        stack.push(startCell);
        visited.add(startCell);
        
        while (!stack.isEmpty()) {
            Cell current = stack.pop();
            
            if (current == endCell) {
                reconstructPath(current);
                return true;
            }
            
            if (current != startCell && current != endCell) {
                current.type = VISITED;
                repaint();
                sleep(10);
            }
            
            for (Cell neighbor : getNeighbors(current)) {
                if (!visited.contains(neighbor) && neighbor.type != WALL) {
                    visited.add(neighbor);
                    neighbor.parent = current;
                    stack.push(neighbor);
                    if (neighbor != endCell) {
                        neighbor.type = FRONTIER;
                        repaint();
                    }
                }
            }
        }
        return false;
    }
    
    private List<Cell> getNeighbors(Cell cell) {
        List<Cell> neighbors = new ArrayList<>();
        int[][] directions = {{-1,0}, {1,0}, {0,-1}, {0,1}};
        
        for (int[] dir : directions) {
            int newRow = cell.row + dir[0];
            int newCol = cell.col + dir[1];
            
            if (newRow >= 0 && newRow < ROWS && newCol >= 0 && newCol < COLS) {
                neighbors.add(grid[newRow][newCol]);
            }
        }
        return neighbors;
    }
    
    private double heuristic(Cell a, Cell b) {
        return Math.abs(a.row - b.row) + Math.abs(a.col - b.col);
    }
    
    private void reconstructPath(Cell cell) {
        List<Cell> path = new ArrayList<>();
        while (cell != null && cell != startCell) {
            path.add(cell);
            cell = cell.parent;
        }
        
        for (int i = path.size() - 1; i >= 0; i--) {
            Cell c = path.get(i);
            if (c != endCell) {
                c.type = PATH;
                repaint();
                sleep(30);
            }
        }
    }
    
    private void clearPath() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                Cell cell = grid[i][j];
                if (cell.type == VISITED || cell.type == PATH || cell.type == FRONTIER) {
                    cell.type = EMPTY;
                }
                cell.reset();
            }
        }
        repaint();
        statusLabel.setText("Ready to visualize pathfinding");
    }
    
    private void clearAll() {
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                Cell cell = grid[i][j];
                if (cell != startCell && cell != endCell) {
                    cell.type = EMPTY;
                }
                cell.reset();
            }
        }
        repaint();
        statusLabel.setText("Grid cleared");
    }
    
    private void generateRandomMaze() {
        Random rand = new Random();
        for (int i = 0; i < ROWS; i++) {
            for (int j = 0; j < COLS; j++) {
                Cell cell = grid[i][j];
                if (cell != startCell && cell != endCell && rand.nextDouble() < 0.3) {
                    cell.type = WALL;
                } else if (cell != startCell && cell != endCell) {
                    cell.type = EMPTY;
                }
            }
        }
        repaint();
        statusLabel.setText("Random maze generated");
    }
    
    private void sleep(int ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            PathfindingVisualizer visualizer = new PathfindingVisualizer();
            visualizer.setVisible(true);
        });
    }
}