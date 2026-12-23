package edu.sixdegrees.ui;

import edu.sixdegrees.collections.CustomHashTable;
import edu.sixdegrees.model.Actor;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;



class ActorNameIndex {

    //  Actors with the same hash code are connected like a linked list
    private static class Node {
        String name;
        Actor actor;
        Node next;

        Node(String name, Actor actor, Node next) {
            this.name = name;
            this.actor = actor;
            this.next = next;
    }
}

        private CustomHashTable<Node> table; //  The key is the hash code of the name

        //  Adds all actors to the hash table, O(n), n = number of actors
        ActorNameIndex(List<Actor> actors) {
            table = new CustomHashTable<>(16);
            for (Actor actor : actors) {
                String name = simplify(actor.name());
                int key = name.hashCode();
                Node oldHead = table.get(key);
                table.put(key, new Node(name, actor, oldHead));
    }
}

        //  Finds all actors with this name, average O(1)
        Actor[] find(String text) {
            String name = simplify(text);
            Node head = table.get(name.hashCode());

                //  First count the matches to know the size of the array
                int count = 0;
                for (Node node = head; node != null; node = node.next) {
                    if (node.name.equals(name)) {
                        count++;
    }
}

        Actor[] result = new Actor[count];
        for (Node node = head; node != null; node = node.next) {
            if (node.name.equals(name)) {
                count--;
                    result[count] = node.actor;
    }
}
            return result;
    }

    //  Removes accents, upper case and extra spaces, so "penelope cruz" also works
    static String simplify(String name) {
        String result = Normalizer.normalize(name, Normalizer.Form.NFD);
        result = result.replaceAll("\\p{M}", "");
        result = result.toLowerCase(Locale.ROOT); //  Locale.ROOT is needed for Turkish computers, because of the letter I
        result = result.replace('ı', 'i');
    
        return result.trim().replaceAll("\\s+", " ");
    }
}
