// Document.java
package dsaa.lab10;

import java.util.Scanner;
import java.util.*;

public class Document implements IWithName {
    public String name;
    public SortedMap<String,Link> link;

    public Document(String name) {
        this.name = name.toLowerCase();
        link = new TreeMap<String,Link>();
    }

    public Document(String name, Scanner scan) {
        this.name = name.toLowerCase();
        link = new TreeMap<String,Link>();
        load(scan);
    }

    public void load(Scanner scan) {
        // read tokens until "eod"
        while (scan.hasNext()) {
            String token = scan.next();
            if (token.equals("eod")) break;
            if (token.startsWith("link=")) {
                String spec = token.substring(5);
                Link l = createLink(spec);
                if (l != null) {
                    link.put(l.ref, l);
                }
            }
        }
    }

    public static boolean isCorrectId(String id) {
        // must start with letter, then letters/digits/underscore
        return id.matches("[a-zA-Z][a-zA-Z0-9_]*");
    }

    // accepted only letters, digits and '_' (not at the beginning)
    static Link createLink(String linkSpec) {
        String id = linkSpec;
        int weight = 1;
        if (linkSpec.contains("(") && linkSpec.endsWith(")")) {
            int idx = linkSpec.indexOf('(');
            id = linkSpec.substring(0, idx);
            String w = linkSpec.substring(idx+1, linkSpec.length()-1);
            try {
                weight = Integer.parseInt(w);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        if (!isCorrectId(id)) return null;
        return new Link(id.toLowerCase(), weight);
    }

    @Override
    public String toString() {
        String retStr = "Document: " + name + "\n";
        retStr += link;
        return retStr;
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String getName() {
        return name;
    }
}
