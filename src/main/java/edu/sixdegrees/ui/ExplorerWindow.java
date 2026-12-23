package edu.sixdegrees.ui;

import edu.sixdegrees.data.TsvCreditDataSource;
import edu.sixdegrees.graph.ActorGraph;
import edu.sixdegrees.graph.AdjacencyListActorGraph;
import edu.sixdegrees.model.Actor;
import edu.sixdegrees.model.ChainResult;
import edu.sixdegrees.search.BidirectionalBreadthFirstSearch;
import edu.sixdegrees.search.BreadthFirstSearch;
import edu.sixdegrees.search.DepthFirstSearch;
import edu.sixdegrees.search.PathFinder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.LayoutManager;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JEditorPane;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

//  The window version of the program, like the example in the project slides
public class ExplorerWindow {
    private static final Color NAVY = new Color(31, 41, 80);
    private static final Color LIGHT_BLUE = new Color(108, 180, 228);
    private static final Color GRAY = new Color(190, 190, 190);
    private static final Font BOLD = new Font("Tahoma", Font.BOLD, 15);
    private static final Font PLAIN = new Font("Tahoma", Font.PLAIN, 15);

    private PathFinder[] algorithms = {new DepthFirstSearch(), new BreadthFirstSearch(), new BidirectionalBreadthFirstSearch()};
    private JButton[] algorithmButtons = {new JButton("DFS"), new JButton("BFS"), new JButton("Bidirectional BFS")};
    private int selected = 2; //  Bidirectional BFS is selected at the beginning
    private JTextField fromField = new JTextField("Tom Hanks");
    private JTextField toField = new JTextField("Brad Pitt");
    private JEditorPane resultPane = new JEditorPane("text/html", "");
    private JFrame frame = new JFrame("Six Degrees Explorer");
    private ActorGraph graph;
    private ActorNameIndex names;

    public static void main(String[] args) {
        try {
            //  Load the dataset and create the graph before opening the window
            System.out.println("Loading...");
            AdjacencyListActorGraph graph = new AdjacencyListActorGraph();
            graph.build(new TsvCreditDataSource().load(ConsoleApplication.datasetPath(args)));
            SwingUtilities.invokeLater(() -> new ExplorerWindow(graph));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Cannot start: " + e);
        }
    }

    public ExplorerWindow(ActorGraph graph) {
        this.graph = graph;
        names = new ActorNameIndex(graph.actors());

        JLabel title = new JLabel("Six Degrees Explorer", SwingConstants.CENTER);
        title.setFont(new Font("Tahoma", Font.BOLD, 24));
        title.setForeground(NAVY);

        //  Buttons to select the algorithm
        JPanel buttonPanel = createPanel(new GridLayout(1, 3, 10, 0));
        for (int i = 0; i < algorithmButtons.length; i++) {
            int index = i;
            styleButton(algorithmButtons[i]);
            algorithmButtons[i].addActionListener(event -> selectAlgorithm(index));
            buttonPanel.add(algorithmButtons[i]);
        }
        selectAlgorithm(selected);

        //  Text fields for the actor names and the search button
        JPanel fieldPanel = createPanel(new GridLayout(2, 1, 0, 8));
        fieldPanel.add(createField("From:", fromField));
        fieldPanel.add(createField("To:", toField));

        JButton findButton = new JButton("<html><center>Find<br>chain</center></html>");
        styleButton(findButton);
        findButton.setBackground(NAVY);
        findButton.setForeground(Color.WHITE);
        findButton.setPreferredSize(new Dimension(110, 90));
        findButton.addActionListener(event -> findChain());

        JPanel inputPanel = createPanel(new BorderLayout(10, 0));
        inputPanel.add(fieldPanel, BorderLayout.CENTER);
        inputPanel.add(findButton, BorderLayout.EAST);

        JPanel topPanel = createPanel(new BorderLayout(0, 14));
        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.CENTER);
        topPanel.add(inputPanel, BorderLayout.SOUTH);

        //  Result display area, read-only
        resultPane.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(resultPane);
        scrollPane.setBorder(BorderFactory.createLineBorder(NAVY, 3));
        scrollPane.setPreferredSize(new Dimension(620, 280));

        JPanel mainPanel = createPanel(new BorderLayout(0, 18));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(18, 22, 22, 22));
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        frame.setContentPane(mainPanel);
        frame.getRootPane().setDefaultButton(findButton); //  Pressing Enter also starts the search
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private JPanel createPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(Color.WHITE);
        return panel;
    }

    private void styleButton(JButton button) {
        button.setFont(BOLD);
        button.setForeground(NAVY);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(NAVY, 2), BorderFactory.createEmptyBorder(9, 12, 9, 12)));
    }

    //  Puts the gray label and the text field in the same box
    private JPanel createField(String text, JTextField field) {
        JLabel label = new JLabel(text);
        label.setFont(PLAIN);
        label.setForeground(Color.GRAY);
        field.setFont(PLAIN);
        field.setBorder(null);

        JPanel box = createPanel(new BorderLayout(8, 0));
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GRAY, 2), BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        box.add(label, BorderLayout.WEST);
        box.add(field, BorderLayout.CENTER);
        return box;
    }

    //  Makes the selected button blue and the others white
    private void selectAlgorithm(int index) {
        selected = index;
        for (int i = 0; i < algorithmButtons.length; i++) {
            algorithmButtons[i].setBackground(i == index ? LIGHT_BLUE : Color.WHITE);
        }
    }

    //  Runs the selected algorithm with the two names and shows the result
    private void findChain() {
        Actor source = findActor(fromField.getText());
        if (source == null) {
            return;
        }
        Actor target = findActor(toField.getText());
        if (target == null) {
            return;
        }
        ChainResult result = algorithms[selected].findPath(graph, source.id(), target.id());
        String stats = String.format(Locale.ROOT,
                "<b>Explored actors:</b> %,d &nbsp;&nbsp;&nbsp; <b>Execution time:</b> %.6f seconds",
                result.expandedNodes(), result.elapsedNanos() / 1000000000.0);
        if (result.found()) {
            String word = result.linkCount() == 1 ? "link" : "links";
            show("Chain found (" + result.linkCount() + " " + word + ")", describeChain(result, source), stats);
        } else {
            show("No chain found", "There is no chain between " + bold(source.name()) + " and " + bold(target.name()) + ".", stats);
        }
    }

    //  Finds the actor, if there is more than one with the same name asks which one
    private Actor findActor(String name) {
        Actor[] found = names.find(name);
        if (found.length == 0) {
            show("Actor not found", "No actor named " + bold(name) + " in the dataset.", "");
            return null;
        }
        if (found.length == 1) {
            return found[0];
        }
        String[] options = new String[found.length];
        for (int i = 0; i < found.length; i++) {
            options[i] = found[i].name() + " (ID " + found[i].id() + ", " + graph.neighbors(found[i].id()).size() + " co-stars)";
        }
        Object choice = JOptionPane.showInputDialog(frame, "There are " + found.length + " actors with this name:",
                "Which one?", JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        for (int i = 0; i < options.length; i++) {
            if (options[i].equals(choice)) {
                return found[i];
            }
        }
        return null;
    }

    //  Creates the chain text with the actors in bold and the movies between them
    private String describeChain(ChainResult result, Actor source) {
        int links = result.linkCount();
        String text = bold(source.name());
        for (int i = 0; i < links; i++) {
            //  DFS chains can be very long, so only show the first 10 and last 10
            if (links > 20 && i == 10) {
                text += "<br><i>... " + (links - 20) + " more links ...</i><br>";
                i = links - 10;
            }
            text += " &rarr; " + escape(result.movieTitles().get(i))
                    + " &rarr; " + bold(graph.actor(result.actorIds().get(i + 1)).name());
        }
        return text;
    }

    //  Shows the title, the text in the yellow box and the line at the bottom
    private void show(String title, String text, String stats) {
        resultPane.setText("<html><body style='font-family:Tahoma; font-size:12pt; color:#1f2950; margin:12px'>"
                + "<div style='font-size:15pt'><b>" + title + "</b></div><br>"
                + "<table width='100%' cellpadding='10' bgcolor='#fff2c2'><tr><td>" + text + "</td></tr></table><br>"
                + "<div>" + stats + "</div></body></html>");
        resultPane.setCaretPosition(0); //  Scroll back to the top
    }

    private String bold(String text) {
        return "<b>" + escape(text) + "</b>";
    }

    //  Some movie titles have & in them, which has a special meaning in HTML
    private String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;");
    }
}
