package com.ub.sololearn;

final class Exercises {
    static final String[] TITLES = {"Create a book ID", "Model books and films"};
    static final String[] FILES = {"BookId.hs", "Medium.hs"};
    static final String[] PROMPTS = {
        "Create the BookId alias used by the catalogue.",
        "Define Medium with Buch (ID, title, author) and Film (ID, title, minutes)."
    };
    static final String[] PREFIXES = {"", "data Medium ="};
    static final String[] THEORY = {
        "Use type to give an existing type another name. A BookId is still an Int.",
        "Use data to define a type. A | separates its constructors, and each constructor lists its fields. deriving (Show) lets Haskell display the value."
    };
    static final String[] EXAMPLES = {
        "type BookId = Int",
        "data Item = Pen Int | Note String\n  deriving (Show)"
    };
    static final String[] QUESTIONS = {
        "Which definition makes ProductId an alias for Int?",
        "Which type can hold either a Pen with an Int or a Note with text?"
    };
    static final String[][] OPTIONS = {
        {"data ProductId = Int", "type ProductId = Int", "ProductId :: Int", "type Int = ProductId"},
        {"Item", "Pen", "Note", "Show"}
    };
    static final int[] ANSWERS = {1, 0};
    static final String[][] BLOCKS = {
        {"type", "BookId", "=", "Int", "data", "String"},
        {"Buch BookId String String", "|", "Film Int String Int", "deriving (Show)",
            "Film String Int", "deriving (Eq)"}
    };

    static String source(int index) {
        String definition = String.join(" ", java.util.Arrays.copyOf(BLOCKS[index], 4));
        if (index == 0) return "module BookId where\n\n" + definition + "\n";
        return "module Medium where\n\ntype BookId = Int\n\n" + PREFIXES[index] + " " + definition + "\n";
    }

    private Exercises() {}
}
