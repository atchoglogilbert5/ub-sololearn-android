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

    static String definitionSyntax(Files files, String notes) {
        String code=files.definition;
        String extra="";
        for(String line:code.split("\n")) {
            if(line.startsWith("module "))
                extra+=line+" — Declares the named module; where introduces its definitions.\n";
            else if(line.startsWith("import "))
                extra+=line+" — Makes the specified module's exported names available.\n";
        }
        if(code.contains("import Prelude hiding (filter)"))
            extra+="hiding (filter) — Excludes Prelude's filter so this lesson can define its own.\n";
        if(code.contains("=>")&&!notes.contains("=>"))
            extra+="=> — Introduces a type-class constraint, such as Eq for equality or Ord for ordering.\n";
        if(code.contains("::")&&!notes.contains("::"))
            extra+=":: — Declares the type of the function or value.\n";
        if(code.contains("->")&&code.contains("::")&&!notes.contains("type arrow")&&!notes.contains("argument/result types"))
            extra+="Type signature -> — Separates the input type from the remaining function or result type.\n";
        return extra+notes;
    }

    static String definitionVariables(Files files, String notes) {
        String code=files.definition;
        String extra="";
        if(code.contains("data Medium =")&&!notes.contains("BookId, Int, String"))
            extra+="BookId — Integer alias for a book identifier.\nBuch, Film — Constructors with ID, title and author/duration fields.\n";
        if(code.contains("data Baum a =")&&!notes.contains("a — Type variable"))
            extra+="a — Type variable for the stored tree values.\n";
        if(code.contains("fWithX ::"))
            extra+="fWithX — Function returning a function with x supplied by its outer argument.\n";
        if(code.contains("addThree ::")) extra+="addThree — Name of the function.\n";
        if(code.contains("square ::")) extra+="square — Name of the function.\n";
        if(code.contains("nested ::")) extra+="nested — Name of the outer function.\n";
        if(code.contains("rightFold ::")) extra+="rightFold, leftFold — Functions that combine the input list by subtraction.\n";
        if(code.contains("squares ::")) extra+="squares — Named list value.\n";
        if(code.contains("products ::")) extra+="products — Named list value.\n";
        if(code.contains("multiples ::")) extra+="multiples — Named list value.\n";
        if(code.contains("pairs ::")) extra+="pairs — Named list of tuples.\n";
        if(code.contains("filter p (x:xs)")&&!notes.contains("p —"))
            extra+="p — Predicate function.\nx — Current element.\nxs — Remaining elements.\n";
        if(code.contains("::")&&!notes.contains("a — Type variable")&&!notes.contains("a, b —")&&!notes.contains("a — Value")&&
            (code.contains("Eq a =>")||code.contains("Ord a =>")||code.contains("[a]")||code.contains("Baum a")||code.contains("BaumExt a")))
            extra+="Type variable a — The common element type, distinct from any value parameter of the same name.\n";
        return notes+(extra.isEmpty()?"":"\n"+extra.trim());
    }

    static String[] usageBreakdown(Exercises.Step step, Files files) {
        if (!"Main.hs".equals(files.usageName)) return new String[]{"",""};
        String specificSyntax="", specificValues="";
        switch(step.title) {
            case "Type alias": specificSyntax="42 :: BookId — Annotates the integer with the alias type."; specificValues="42 — Example BookId value."; break;
            case "Declare a type": specificSyntax="Film 7 \"Arrival\" 116 — Calls the constructor with its three fields."; specificValues="7 — Film ID.\n\"Arrival\" — Title.\n116 — Duration in minutes."; break;
            case "Add an alternative": specificSyntax="Buch 1 \"Dune\" \"Herbert\" — Constructs a book, not a film."; specificValues="1 — Book ID.\n\"Dune\" — Title.\n\"Herbert\" — Author."; break;
            case "Add fields": specificSyntax="Film 7 \"Arrival\" 116 — Supplies fields in constructor order."; specificValues="7 — Film ID.\n\"Arrival\" — Title.\n116 — Duration in minutes."; break;
            case "Show a value": specificSyntax="show (Film 7 \"Arrival\" 116) — Converts the constructed film to a String; print displays that string with quotes."; specificValues="7 — Film ID.\n\"Arrival\" — Title.\n116 — Duration in minutes."; break;
            case "Return the media title": specificSyntax="titel (Film 7 \"Arrival\" 116) — Passes a complete film value to titel."; specificValues="7 — ID.\n\"Arrival\" — Title that is returned.\n116 — Duration."; break;
            case "Detect long media": specificSyntax="istLang (Film ...) — Tests each film against the duration rule."; specificValues="7, 8 — Film IDs.\n\"Arrival\", \"Dune\" — Titles.\n116, 155 — Durations; only 155 exceeds 120."; break;
            case "Filter long media recursively": specificSyntax="[Film ..., Film ...] — A list containing two film values.\nfilterLang — Receives the entire list."; specificValues="116, 155 — Durations of the two films.\nThe second film passes the length test."; break;
            case "Single parameter": specificSyntax="f 4 — Applies f to a single integer."; specificValues="4 — Argument for x."; break;
            case "Free variable": specificSyntax="fWithX 3 4 — Applies the outer function to 3, then the returned function to 4."; specificValues="3 — Value for x from the surrounding scope.\n4 — Value for y."; break;
            case "Two parameters": specificSyntax="f 2 5 — Applies f to two arguments in order."; specificValues="2 — x.\n5 — y."; break;
            case "Three parameters": specificSyntax="f 2 3 4 — Applies f to three arguments in order."; specificValues="2 — x.\n3 — y.\n4 — z."; break;
            case "Add three": specificSyntax="addThree 5 — Calls the named lambda with one value."; specificValues="5 — Argument for x."; break;
            case "Square three": specificSyntax="square 3 — Calls the named squaring function."; specificValues="3 — Argument for x."; break;
            case "Nested lambda": specificSyntax="nested 5 — Supplies the outer argument; the inner call is in the definition."; specificValues="5 — Argument for y. The definition supplies 3 for x."; break;
            case "addOne": specificSyntax="addOne 6 — Applies addOne to an integer."; specificValues="6 — Argument for x."; break;
            case "sumList signature": specificSyntax="sumList [4,2] — Passes a list of integers; requires an implementation."; specificValues="[4,2] — Input list."; break;
            case "firstElement": specificSyntax="firstElement [\"A\",\"B\"] — Passes a nonempty list of strings."; specificValues="\"A\" — First item, bound to x inside the function.\n\"B\" — Remaining item."; break;
            case "doubleAll signature": specificSyntax="doubleAll [2,3] — Passes a numeric list; requires an implementation."; specificValues="[2,3] — Input list; expected doubled values are 4 and 6."; break;
            case "makePair": specificSyntax="makePair 5 \"Hi\" — Applies a two-argument function to values of different types."; specificValues="5 — x, an integer.\n\"Hi\" — y, a String."; break;
            case "if-then-else": specificSyntax="classifyPoint (5,0) — Passes one tuple argument."; specificValues="5 — x coordinate.\n0 — y coordinate."; break;
            case "Pattern matching": specificSyntax="classifyPoint (0,7) — Passes one tuple argument."; specificValues="0 — x coordinate.\n7 — y coordinate."; break;
            case "Guards": specificSyntax="classifyPoint (3,4) — Passes one tuple to the guarded function."; specificValues="3 — x coordinate.\n4 — y coordinate."; break;
            case "Pattern-only implementation": specificSyntax="xor True False — Applies xor to two Boolean values.\nxor True True — Tests equal inputs."; specificValues="True, False — Concrete Boolean arguments, not variable names."; break;
            case "removeElem": specificSyntax="removeElem 4 [4,2,4,8] — Passes the removal target and then the list."; specificValues="4 — a, value to remove.\n[4,2,4,8] — Input list; x and xs are bound inside the definition."; break;
            case "countEqual": specificSyntax="countEqual [1,8,3] [1,2] — Passes two lists as separate arguments."; specificValues="[1,8,3] — First input list.\n[1,2] — Second input list."; break;
            case "Add the missing base case": specificSyntax="filter even — Passes the predicate even as the first argument.\n[] — Tests the empty-list case."; specificValues="even — Function returning True for even integers.\n[1,2,3,4], [] — Input lists."; break;
            case "Recursive summe": specificSyntax="summe [4,2] — Applies the recursive function to a list."; specificValues="[4,2] — Input list of Int values."; break;
            case "Recursive allPositive": specificSyntax="allPositive [2,5] — Tests an all-positive list.\n-1 — Negative integer literal within a list."; specificValues="[2,5] — List that passes.\n[2,-1] — List that fails."; break;
            case "Fold summe": specificSyntax="summe [4,2] — Supplies the list to the partially applied fold."; specificValues="[4,2] — Input list; 0 is the starting value in the definition."; break;
            case "Fold allPositive": specificSyntax="allPositive [2,7] — Supplies the list to the partially applied fold.\nallPositive [2,-7] — Tests a negative element."; specificValues="[2,7] — Input list that passes.\n[2,-7] — Input list that fails. x and acc are local to the definition."; break;
            case "Right and left fold": specificSyntax="rightFold [2,4] / leftFold [2,4] — Call the two differently associated subtraction folds."; specificValues="[2,4] — Same input list for both functions."; break;
            case "ffilter": specificSyntax="(>5) — Operator section: a function testing whether its argument is greater than 5.\nffilter (>5) [2,8,6] — Passes the predicate first and list second."; specificValues="(>5) — Argument for p.\n[2,8,6] — Input list. x and acc belong to the definition, not Main.hs.\n5 — Comparison threshold."; break;
            case "Construct the given tree": specificSyntax="baum — Refers to the tree value without supplying arguments."; specificValues="baum — Imported tree value."; break;
            case "listeInOrder": specificSyntax="Knoten ... — Constructs a tree using left subtree, value and right subtree.\nlisteInOrder — Traverses the constructed tree."; specificValues="2, 5, 8 — Left node, root, right node values.\nLeer — Empty branches."; break;
            case "Strict ordering": specificSyntax="istSortiert [1,3,8] — Checks strict increase.\nistSortiert [1,3,3] — Tests a repeated value."; specificValues="[1,3,8] — Strictly increasing input.\n[1,3,3] — Failing input."; break;
            case "Composition": specificSyntax="istBST (Knoten ...) — Applies the composed predicate to a tree."; specificValues="2, 5, 8 — Tree values; left, root, right.\nLeer — Empty branches."; break;
            case "Squares": specificSyntax="squares — Evaluates the defined list value."; specificValues="squares — Imported list, no arguments."; break;
            case "Products": specificSyntax="products — Evaluates the generated product list."; specificValues="products — Imported list, no arguments."; break;
            case "Swap generators": specificSyntax="products — Evaluates the product list with the reversed generator order."; specificValues="products — Imported list, no arguments."; break;
            case "Multiples of three": specificSyntax="multiples — Evaluates the defined list."; specificValues="multiples — Imported list of multiples."; break;
            case "Triangular pairs": specificSyntax="pairs — Evaluates the defined list of tuples."; specificValues="pairs — Imported list of integer pairs."; break;
            case "doubleAll": specificSyntax="doubleAll [4,8] — Applies the list transformation."; specificValues="[4,8] — Argument for xs."; break;
            case "oddSquares": specificSyntax="oddSquares — Evaluates the defined list."; specificValues="oddSquares — Imported list of squares, no arguments."; break;
            case "multiplesOfThree": specificSyntax="multiplesOfThree 12 — Finds divisors that satisfy the extra test."; specificValues="12 — Argument for n."; break;
            case "pairsIncreasing": specificSyntax="pairsIncreasing 3 — Generates ordered pairs up to the bound."; specificValues="3 — Argument for n."; break;
            case "position": specificSyntax="'a' — Character literal, unlike a double-quoted string.\nposition 'a' \"aba\" — Searches the list of characters."; specificValues="'a' — Argument for a.\n\"aba\" — Argument for xs."; break;
            case "Use every input exactly once": specificSyntax="solutionsAll [2,3] 5 — Calls the extended lecture solver with a list and target."; specificValues="[2,3] — Argument for ns.\n5 — Argument for target."; break;
            case "Add Pow constructor and Show": specificSyntax="show Pow — Applies the Show method to the power-operation constructor."; specificValues="Pow — Constructor value, not a variable."; break;
            case "Power validity": specificSyntax="valid Pow 2 3 / valid Pow 2 5 — Calls the lecture function with operation, base and exponent."; specificValues="Pow — Operation argument.\n2 — Base x.\n3, 5 — Exponents y."; break;
            case "Apply and combine": specificSyntax="apply Pow 2 3 — Evaluates exponentiation through the lecture function."; specificValues="Pow — Operation argument.\n2 — Base x.\n3 — Exponent y."; break;
            case "Insert descending": specificSyntax="insertDesc 7 [9,5,2] — Inserts one value into an already sorted list."; specificValues="7 — Argument for x.\n[9,5,2] — Sorted input list."; break;
            case "Insertion sort descending": specificSyntax="insertionSortDesc [2,9,5] — Sorts the entire list."; specificValues="[2,9,5] — Unsorted input."; break;
            case "Last-pivot quicksort": specificSyntax="quickSortLastPivot [8,3,6] — Sorts a list using last-element pivots."; specificValues="[8,3,6] — Argument for xs."; break;
            case "Extended tree type": specificSyntax="KnotenExt (BlattExt 3) 5 Leer — Builds a node with a leaf and empty right subtree."; specificValues="3 — Leaf value.\n5 — Root value.\nLeer — Empty right subtree."; break;
            case "Insert into BST": specificSyntax="insertBST 3 (BlattExt 5) — Inserts into a one-value tree."; specificValues="3 — New value x.\nBlattExt 5 — Existing tree with value y = 5."; break;
            case "Traverse extended tree": specificSyntax="inOrder (KnotenExt (BlattExt 2) 5 (BlattExt 7)) — Traverses the constructed tree."; specificValues="2, 5, 7 — Left leaf, root and right leaf."; break;
            case "treeSort": specificSyntax="treeSort [3,1,2,1] — Sorts all elements, including duplicates."; specificValues="[3,1,2,1] — Input list."; break;
            default: break;
        }
        StringBuilder syntax=new StringBuilder("module Main where — Declares the program's entry module.\n");
        for(String line:files.usage.split("\n")) {
            if(line.startsWith("import ")) {
                if(line.contains("hiding (filter)")) syntax.append(line).append(" — Excludes the built-in filter to avoid a name conflict.\n");
                else if(line.contains("(..")) syntax.append(line).append(" — Imports the named type and all its constructors.\n");
                else syntax.append(line).append(" — Makes the definition module's exported names available in Main.hs.\n");
            }
        }
        syntax.append("main :: IO () — Type of the program's entry action; IO permits input/output and () means no meaningful returned value.\n");
        syntax.append("main = — Defines the action to execute.\n");
        if(files.usage.contains("main = do")) syntax.append("do — Groups the print actions; indentation keeps them in order.\n");
        syntax.append("print (...) — Evaluates the expression in parentheses and displays its result. Parentheses group the function call before passing it to print.\n");
        syntax.append(specificSyntax);
        String vars="main — Named entry action, not an ordinary input variable.\nNo local variables — This Main.hs uses imported names and literal inputs.";
        if(!specificValues.isEmpty()) vars+="\n"+specificValues;
        return new String[]{syntax.toString().trim(),vars};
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
