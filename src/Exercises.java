package com.ub.sololearn;

final class Exercises {
    static final String[] TITLES = {"Create a book ID", "Model books and films"};
    static final String[] FILES = {"BookId.hs", "Medium.hs"};

    static final class Step {
        final String title;
        final String theory;
        final String example;
        final String explanation;
        final String question;
        final String[] answers;
        final int correctAnswer;
        final String prompt;
        final String starter;
        final String answer;
        final String distractor;

        Step(String title, String theory, String example, String explanation, String question, String[] answers,
                int correctAnswer, String prompt, String starter, String answer, String distractor) {
            this.title = title;
            this.theory = theory;
            this.example = example;
            this.explanation = explanation;
            this.question = question;
            this.answers = answers;
            this.correctAnswer = correctAnswer;
            this.prompt = prompt;
            this.starter = starter;
            this.answer = answer;
            this.distractor = distractor;
        }
    }

    static final Step[][] STEPS = {
        {
            new Step("Type alias", "type gives an existing type another name.", "type UserId = Int",
                "UserId is the new name. Int is the existing type. A UserId is still an Int, so you can use a value like 42 directly.",
                "Which keyword makes an alias?", new String[] {"data", "type"}, 1,
                "Make BookId an alias for Int.", "___ BookId = Int", "type", "data")
        },
        {
            new Step("Declare a type", "data declares a new type.", "data Item = Pen",
                "Item names the type. Pen is a constructor: it gives you a value of that type. Read it as “Pen is one kind of Item.”",
                "Which keyword declares a new type?", new String[] {"data", "type"}, 0,
                "Declare the Medium type.", "___ Medium = Buch", "data", "type"),
            new Step("Add an alternative", "Use | to separate alternatives.", "data Item = Pen | Note",
                "Read | as “or.” An Item can be a Pen or a Note. Both choices belong to the same Item type.",
                "What goes between Pen and Note?", new String[] {"=", "|"}, 1,
                "Add Film as another option.", "data Medium = Buch ___ Film", "|", "="),
            new Step("Add fields", "Write a constructor’s fields after its name.", "Pen Int",
                "Int says Pen must carry a whole number. For example, Pen 3 stores the number 3 inside the value.",
                "What follows Pen here?", new String[] {"Another constructor", "Its field type"}, 1,
                "Give Film an Int ID, a String title and an Int duration.", "Film ___",
                "Int String Int", "String Int Int"),
            new Step("Show a value", "deriving (Show) lets Haskell display a value.",
                "data Item = Pen deriving (Show)",
                "With this line, show Pen produces the text \"Pen\". Haskell makes that display code for you.",
                "Which class lets you display a value?",
                new String[] {"Show", "Eq"}, 0, "Make Medium displayable.",
                "data Medium = Buch BookId String String\n            | Film Int String Int\n  ___",
                "deriving (Show)", "deriving (Eq)")
        }
    };

    static String source(int index) {
        if (index == 0) return "module BookId where\n\ntype BookId = Int\n";
        return "module Medium where\n\ntype BookId = Int\n\n"
            + "data Medium = Buch BookId String String | Film Int String Int deriving (Show)\n";
    }

    private Exercises() {}
}
