package com.ub.sololearn;

/** One coherent code example, sourced from the original exercise wherever possible. */
final class TheoryCode {
    private TheoryCode() {}

    static String complete(int feature, Exercises.Step step) {
        String target=step.starter.replace("___",step.answer);
        String source=Exercises.source(feature);
        // Haskell source files contain the actual signatures and complete implementations.
        // Leave out only the module declaration; keep dependencies and all definitions.
        if (source.startsWith("module ")) {
            int newline=source.indexOf('\n');
            if(newline>=0) return source.substring(newline+1).trim();
        }
        // Some questions are mathematical traces, not compilable declarations.
        // Do not invent a signature for a non-code answer. For expressions, show
        // a single typed example instead of isolated pieces or unrelated examples.
        switch(step.title) {
            case "Single parameter":
                return "f :: Int -> Int\nf = " + target;
            case "Free variable":
                return "-- x is supplied by the surrounding scope\n" +
                       "fWithX :: Int -> (Int -> Int)\nfWithX x = " + target;
            case "Two parameters":
                return "f :: Int -> Int -> Int\nf = " + target;
            case "Three parameters":
                return "f :: Int -> Int -> Int -> Int\nf = " + target;
            case "Squares":
                return "squares :: [Int]\nsquares = [x^2 | x <- [1..5]]";
            case "Products":
                return "products :: [Int]\nproducts = [x*y | x <- [1..3], y <- [1..2]]";
            case "Swap generators":
                return "products :: [Int]\nproducts = [x*y | y <- [1..2], x <- [1..3]]";
            case "Multiples of three":
                return "multiples :: [Int]\nmultiples = " + target;
            case "Triangular pairs":
                return "pairs :: [(Int,Int)]\npairs = " + target;
            case "Use every input exactly once":
                return "-- Extend the lecture solver; Expr, exprs and eval are provided.\n" +
                    "import Data.List (permutations)\n\nsolutionsAll :: [Int] -> Int -> [Expr]\n" + target;
            case "Power validity":
                return "-- Add this equation to the existing valid function.\n-- valid :: Op -> Int -> Int -> Bool\n" + target;
            case "Apply and combine":
                return "-- Add this equation to the existing apply function.\n-- apply :: Op -> Int -> Int -> Int\n" + target;
            default:
                return target;
        }
    }

    // GHCi-style calls are comments, preserving copyable definitions.
    static String usage(Exercises.Step step, String example) {
        switch(step.title) {
            case "Type alias": return "-- >>> (42 :: BookId)\n-- 42";
            case "Declare a type": return "-- >>> Film 7 \"Arrival\" 116\n-- Film 7 \"Arrival\" 116";
            case "Add an alternative": return "-- >>> Buch 1 \"Dune\" \"Herbert\"\n-- Buch 1 \"Dune\" \"Herbert\"";
            case "Add fields": return "-- >>> Film 7 \"Arrival\" 116\n-- Film 7 \"Arrival\" 116";
            case "Show a value": return "-- >>> show (Film 7 \"Arrival\" 116)\n-- \"Film 7 \\\"Arrival\\\" 116\"";
            case "Return the media title": return "-- >>> titel (Film 7 \"Arrival\" 116)\n-- \"Arrival\"";
            case "Detect long media": return "-- >>> istLang (Film 7 \"Arrival\" 116)\n-- False\n-- >>> istLang (Film 8 \"Dune\" 155)\n-- True";
            case "Filter long media recursively": return "-- >>> filterLang [Film 7 \"Arrival\" 116, Film 8 \"Dune\" 155]\n-- [Film 8 \"Dune\" 155]";
            case "Single parameter": return "-- >>> f 4\n-- 6";
            case "Free variable": return "-- >>> fWithX 3 4\n-- 13";
            case "Two parameters": return "-- >>> f 2 5\n-- 11";
            case "Three parameters": return "-- >>> f 2 3 4\n-- 10";
            case "Add three": return "-- >>> (\\x -> x+3) 5\n-- 8";
            case "Square three": return "-- >>> (\\x -> x^2) 3\n-- 9";
            case "Nested lambda": return "-- >>> (\\y -> (\\x -> x^2+y) 3) 5\n-- 14";
            case "addOne": return "-- >>> addOne 6\n-- 7";
            case "sumList signature": return "-- >>> sumList [4,2]\n-- 6 (expected once implemented)";
            case "firstElement": return "-- >>> firstElement [\"A\",\"B\"]\n-- \"A\"";
            case "doubleAll signature": return "-- >>> doubleAll [2,3]\n-- [4,6] (expected once implemented)";
            case "makePair": return "-- >>> makePair 5 \"Hi\"\n-- (5,\"Hi\")";
            case "if-then-else": return "-- >>> classifyPoint (5,0)\n-- \"x-Achse\"";
            case "Pattern matching": return "-- >>> classifyPoint (0,7)\n-- \"y-Achse\"";
            case "Guards": return "-- >>> classifyPoint (3,4)\n-- \"Sonstiges\"";
            case "Pattern-only implementation": return "-- >>> xor True False\n-- True\n-- >>> xor True True\n-- False";
            case "removeElem": return "-- >>> removeElem 4 [4,2,4,8]\n-- [2,8]";
            case "countEqual": return "-- >>> countEqual [1,8,3] [1,2]\n-- 1";
            case "Add the missing base case": return "-- >>> filter even [1,2,3,4]\n-- [2,4]\n-- >>> filter even []\n-- []";
            case "Recursive summe": return "-- >>> summe [4,2]\n-- 6";
            case "Recursive allPositive": return "-- >>> allPositive [2,5]\n-- True\n-- >>> allPositive [2,-1]\n-- False";
            case "Fold summe": return "-- >>> summe [4,2]\n-- 6";
            case "Fold allPositive": return "-- >>> allPositive [2,7]\n-- True\n-- >>> allPositive [2,-7]\n-- False";
            case "Right and left fold": return "-- >>> foldr (-) 0 [2,4]\n-- -2\n-- >>> foldl (-) 0 [2,4]\n-- -6";
            case "ffilter": return "-- >>> ffilter (>5) [2,8,6]\n-- [8,6]";
            case "Construct the given tree": return "-- >>> baum\n-- Knoten (Knoten (Knoten Leer 1 Leer) 2 (Knoten Leer 3 Leer)) 4 (Knoten Leer 7 Leer)";
            case "listeInOrder": return "-- >>> listeInOrder (Knoten (Knoten Leer 2 Leer) 5 (Knoten Leer 8 Leer))\n-- [2,5,8]";
            case "Strict ordering": return "-- >>> istSortiert [1,3,8]\n-- True\n-- >>> istSortiert [1,3,3]\n-- False";
            case "Composition": return "-- >>> istBST (Knoten (Knoten Leer 2 Leer) 5 (Knoten Leer 8 Leer))\n-- True";
            case "Squares": return "-- >>> squares\n-- [1,4,9,16,25]";
            case "Products": return "-- >>> products\n-- [1,2,2,4,3,6]";
            case "Swap generators": return "-- >>> products\n-- [1,2,3,2,4,6]";
            case "Multiples of three": return "-- >>> multiples\n-- [3,6,9,12,15,18,21,24,27,30]";
            case "Triangular pairs": return "-- >>> pairs\n-- [(1,1),(1,2),(1,3),(2,2),(2,3),(3,3)]";
            case "doubleAll": return "-- >>> doubleAll [4,8]\n-- [8,16]";
            case "oddSquares": return "-- >>> oddSquares\n-- [1,9,25,49,81,121,169,225,289,361,441,529,625,729,841,961]";
            case "multiplesOfThree": return "-- >>> multiplesOfThree 12\n-- [3,6,12]";
            case "pairsIncreasing": return "-- >>> pairsIncreasing 3\n-- [(1,2),(1,3),(2,3)]";
            case "position": return "-- >>> position 'a' \"aba\"\n-- [0,2]";
            case "Use every input exactly once": return "-- >>> solutionsAll [2,3] 5\n-- [(2+3),(3+2)] (expected with lecture solver)";
            case "Add Pow constructor and Show": return "-- >>> show Pow\n-- \"^\" (with extended Show instance)";
            case "Power validity": return "-- >>> valid Pow 2 3\n-- True\n-- >>> valid Pow 2 5\n-- False";
            case "Apply and combine": return "-- >>> apply Pow 2 3\n-- 8";
            case "Insert descending": return "-- >>> insertDesc 7 [9,5,2]\n-- [9,7,5,2]";
            case "Insertion sort descending": return "-- >>> insertionSortDesc [2,9,5]\n-- [9,5,2]";
            case "Last-pivot quicksort": return "-- >>> quickSortLastPivot [8,3,6]\n-- [3,6,8]";
            case "Extended tree type": return "-- >>> KnotenExt (BlattExt 3) 5 Leer\n-- KnotenExt (BlattExt 3) 5 Leer";
            case "Insert into BST": return "-- >>> insertBST 3 (BlattExt 5)\n-- KnotenExt (BlattExt 3) 5 Leer";
            case "Traverse extended tree": return "-- >>> inOrder (KnotenExt (BlattExt 2) 5 (BlattExt 7))\n-- [2,5,7]";
            case "treeSort": return "-- >>> treeSort [3,1,2,1]\n-- [1,1,2,3]";
            default:
                return example.trim().isEmpty() ? "" : "-- Example:\n-- " + example.trim().replace("\n","\n-- ");
        }
    }

    static final class Files {
        final String definitionName, definition, usageName, usage, output, notice;
        Files(String definitionName, String definition, String usageName, String usage, String output, String notice) {
            this.definitionName=definitionName;
            this.definition=definition;
            this.usageName=usageName;
            this.usage=usage;
            this.output=output;
            this.notice=notice;
        }
    }

    /** Keep the actual source module, and place executable calls in a separate Main.hs. */
    static Files files(int feature, Exercises.Step step, String example) {
        String definition=Exercises.source(feature).trim();
        String calls=usage(step,example);
        String module=null, notice="";
        if (definition.startsWith("module ")) {
            module=definition.substring(7,definition.indexOf(' ',7));
            if (feature==1 && !"Show a value".equals(step.title))
                notice="Complete Medium definition, including the fields used in the example.";
        } else {
            definition=complete(feature,step);
            switch(step.title) {
                case "Single parameter":
                case "Free variable":
                case "Two parameters":
                case "Three parameters":
                case "Squares":
                case "Products":
                case "Swap generators":
                case "Multiples of three":
                case "Triangular pairs":
                    module="LessonDefinition";
                    break;
                case "Add three":
                    module="LessonDefinition";
                    definition="addThree :: Int -> Int\naddThree = \\x -> x+3";
                    calls="-- >>> addThree 5\n-- 8";
                    break;
                case "Square three":
                    module="LessonDefinition";
                    definition="square :: Int -> Int\nsquare = \\x -> x^2";
                    calls="-- >>> square 3\n-- 9";
                    break;
                case "Nested lambda":
                    module="LessonDefinition";
                    definition="nested :: Int -> Int\nnested = \\y -> (\\x -> x^2+y) 3";
                    calls="-- >>> nested 5\n-- 14";
                    break;
                case "Right and left fold":
                    module="FoldComparison";
                    definition="rightFold :: [Int] -> Int\nrightFold = foldr (-) 0\n\nleftFold :: [Int] -> Int\nleftFold = foldl (-) 0";
                    calls="-- >>> rightFold [2,4]\n-- -2\n-- >>> leftFold [2,4]\n-- -6";
                    break;
                case "sumList signature":
                case "doubleAll signature":
                    module="LessonDefinition";
                    notice="Signature exercise only. Supply the implementation before running Main.hs.";
                    break;
                case "Use every input exactly once":
                case "Add Pow constructor and Show":
                case "Power validity":
                case "Apply and combine":
                    // The lecture solver itself is not included in the exercise sources.
                    // Display the extension, not a purported complete replacement module.
                    module="Countdown";
                    notice="Add this extension to the existing lecture solver. Countdown is an example module name; match the actual module name in your lecture file.";
                    break;
                default:
                    return new Files("Worked solution",definition,"Example",example,"","");
            }
            if (!"Countdown".equals(module))
                definition="module "+module+" where\n\n"+definition;
        }
        java.util.ArrayList<String> expressions=new java.util.ArrayList<>();
        java.util.ArrayList<String> results=new java.util.ArrayList<>();
        for (String line:calls.split("\n")) {
            if (line.startsWith("-- >>> ")) expressions.add(line.substring(7));
            else if (line.startsWith("-- ") && !expressions.isEmpty() && results.size()<expressions.size())
                results.add(line.substring(3));
        }
        if (expressions.isEmpty()) return new Files(module+".hs",definition,"Example",example,"",notice);
        StringBuilder main=new StringBuilder("module Main where\n\n");
        if ("TotalFilter".equals(module)) main.append("import Prelude hiding (filter)\n");
        main.append("import ").append(module).append("\n");
        // Imports are not automatically re-exported by a Haskell module.
        if ("LibraryTitle".equals(module)||"LibraryLength".equals(module)||"LibraryFilter".equals(module))
            main.append("import Medium (Medium(..))\n");
        if ("TreeInOrder".equals(module)||"CheckBST".equals(module))
            main.append("import SearchTree (Baum(..))\n");
        if ("TreeInsert".equals(module)||"ExtendedInOrder".equals(module))
            main.append("import ExtendedTree (BaumExt(..))\n");
        main.append("\nmain :: IO ()\n");
        if(expressions.size()==1)
            main.append("main = print (").append(expressions.get(0)).append(")");
        else {
            main.append("main = do\n");
            for (String expression:expressions) main.append("    print (").append(expression).append(")\n");
        }
        return new Files("Countdown".equals(module)?"Countdown.hs — extension":module+".hs",
            definition,"Main.hs",main.toString().trim(),String.join("\n",results),notice);
    }

    static String syntax(String code,String notes) {
        if (!code.contains("::")) return notes;
        String extra="";
        if (!notes.contains("::")) extra+=":: — Declares the type of the function or value.\n";
        if (code.contains("->") && !notes.contains("type arrow") && !notes.contains("argument/result types"))
            extra+="Type signature -> — Separates input types from the result type.\n";
        return extra+notes;
    }
}
