package edu.sixdegrees.ui;

import edu.sixdegrees.analysis.ActorQueryPair;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;


public class ExperimentPairFile {

    //  Reads the actor pairs from the file, O(n), n = number of lines
    public static List<ActorQueryPair> load(Path path) throws IOException {
        if (!Files.exists(path)) {
            return Arrays.asList();
        }

        List<String> lines = Files.readAllLines(path);
        ActorQueryPair[] pairs = new ActorQueryPair[lines.size()];
        int count = 0;

        for (int i = 1; i < lines.size(); i++) { //  Start from 1 to skip the header
            String line = lines.get(i);
                if (line.isBlank()) {
                    continue;
                }
            
            try {
                String[] columns = line.split("\t");
                int source = Integer.parseInt(columns[0].trim());
                int target = Integer.parseInt(columns[1].trim());
                pairs[count] = new ActorQueryPair(source, target);
                count++;
            } 
            catch (IllegalArgumentException | ArrayIndexOutOfBoundsException e) { //  If a line is wrong, show which line it is
                throw new IllegalArgumentException("Wrong actor pair in " + path + " at line " + (i + 1));
            }
        }
        
        return Arrays.asList(Arrays.copyOf(pairs, count));
    }
}
