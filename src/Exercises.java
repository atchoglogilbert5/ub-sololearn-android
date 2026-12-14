package com.ub.sololearn;

final class Exercises {
    private static final String[] OLD_TITLES = {"Create a book ID", "Model books and films"};
    private static final String[] OLD_FILES = {"BookId.hs", "Medium.hs"};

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

    private static final Step[][] OLD_STEPS = {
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

    static final class Project {
        final String id, title, repositoryName;
        final int[] features;
        Project(String id, String title, String repositoryName, int[] features) {
            this.id=id; this.title=title; this.repositoryName=repositoryName; this.features=features;
        }
        String sheet() { return "FP · Sheet " + Integer.parseInt(id.substring(2,4)) + " · Exercise " + Integer.parseInt(id.substring(5,7)); }
    }
    static final Project[] PROJECTS = {
        new Project("FP03A01","Library Management","pdp-library-management-fp03a01",new int[]{0,1,2,3,4}),
        new Project("FP01A01","Number Relations Explorer","pdp-number-relations-explorer-fp01a01",new int[]{5,6,7,8,9,10}),
        new Project("FP01A02","Formula Builder","pdp-formula-builder-fp01a02",new int[]{11,12,13,14}),
        new Project("FP01A03","Expression Evaluator","pdp-expression-evaluator-fp01a03",new int[]{15,16,17,18}),
        new Project("FP01A04","Typed Utility Toolkit","pdp-typed-utility-toolkit-fp01a04",new int[]{19,20,21,22,23}),
        new Project("FP01A05","Coordinate Classifier","pdp-coordinate-classifier-fp01a05",new int[]{24,25,26}),
        new Project("FP01A06","Digital Logic Switch","pdp-digital-logic-switch-fp01a06",new int[]{27,28}),
        new Project("FP02A01","Factorial Calculator","pdp-factorial-calculator-fp02a01",new int[]{29,30,31}),
        new Project("FP02A02","List Cleaner and Comparator","pdp-list-cleaner-and-comparator-fp02a02",new int[]{32,33}),
        new Project("FP02A03","Safe Data Filter","pdp-safe-data-filter-fp02a03",new int[]{34,35}),
        new Project("FP02A04","List Analytics Engine","pdp-list-analytics-engine-fp02a04",new int[]{36,37,38,39,40,41}),
        new Project("FP03A02","Search Tree Engine","pdp-search-tree-engine-fp03a02",new int[]{42,43,44,45,46}),
        new Project("FP03A03","Number and Pair Generator","pdp-number-and-pair-generator-fp03a03",new int[]{47,48,49,50,51}),
        new Project("FP03A04","List Query Toolkit","pdp-list-query-toolkit-fp03a04",new int[]{52,53,54,55,56}),
        new Project("FP04A01","Countdown Game Solver","pdp-countdown-game-solver-fp04a01",new int[]{57,58,59,60,61}),
        new Project("FP04A02","Sorting Simulator","pdp-sorting-simulator-fp04a02",new int[]{62,63,64}),
        new Project("FP04A03","Custom Sorting Toolkit","pdp-custom-sorting-toolkit-fp04a03",new int[]{65,66,67}),
        new Project("FP04A04","Tree-Based Sorting Engine","pdp-tree-based-sorting-engine-fp04a04",new int[]{68,69,70,71}),
        new Project("FP01A07","Haskell Number Toolkit","pdp-haskell-number-toolkit",new int[]{72,73,74,75,76,77,78,79,80,81,82,83,84,85,86,87,88,89,90}),
        new Project("FP02A05","Data Pipeline Utilities","pdp-data-pipeline-utilities",new int[]{91,92,93,94,95,96,97,98}),
        new Project("FP03A05","Catalogue Index Toolkit","pdp-catalogue-index-toolkit",new int[]{99,100,101,102,103,104,105,106,107}),
        new Project("FP04A05","Expression Engine Toolkit","pdp-expression-engine-toolkit",new int[]{108,109,110,111,112,113,114,115,116,117,118,119,120})
    };
    private static final String[] BASE_TITLES = join(OLD_TITLES, new String[]{"Return the media title",
        "Detect long media",
        "Filter long media recursively",
        "Dice outcomes",
        "Square numbers",
        "Integer pairs",
        "Transitivity of ≤",
        "Transitivity of ≠",
        "Transitivity of divisibility",
        "Single parameter",
        "Free variable",
        "Two parameters",
        "Three parameters",
        "Add three",
        "Square three",
        "Nested lambda",
        "Avoid capture",
        "addOne",
        "sumList signature",
        "firstElement",
        "doubleAll signature",
        "makePair",
        "if-then-else",
        "Pattern matching",
        "Guards",
        "Truth table",
        "Pattern-only implementation",
        "First application",
        "Second application",
        "Third application",
        "removeElem",
        "countEqual",
        "Trace the failure",
        "Add the missing base case",
        "Recursive summe",
        "Recursive allPositive",
        "Fold summe",
        "Fold allPositive",
        "Right and left fold",
        "ffilter",
        "Construct the given tree",
        "Three traversals",
        "listeInOrder",
        "Strict ordering",
        "Composition",
        "Squares",
        "Products",
        "Swap generators",
        "Multiples of three",
        "Triangular pairs",
        "doubleAll",
        "oddSquares",
        "multiplesOfThree",
        "pairsIncreasing",
        "position",
        "Use every input exactly once",
        "Add Pow constructor and Show",
        "Power validity",
        "Apply and combine",
        "Check the examples",
        "Insertion trace",
        "Quicksort partitions",
        "Best and worst inputs",
        "Insert descending",
        "Insertion sort descending",
        "Last-pivot quicksort",
        "Extended tree type",
        "Insert into BST",
        "Traverse extended tree",
        "treeSort"});
    private static final String[] BASE_FILES = join(OLD_FILES, new String[]{"LibraryTitle.hs",
        "LibraryLength.hs",
        "LibraryFilter.hs",
        "FP01A01_1.txt",
        "FP01A01_2.txt",
        "FP01A01_3.txt",
        "FP01A01_4.txt",
        "FP01A01_5.txt",
        "FP01A01_6.txt",
        "FP01A02_1.txt",
        "FP01A02_2.txt",
        "FP01A02_3.txt",
        "FP01A02_4.txt",
        "FP01A03_1.txt",
        "FP01A03_2.txt",
        "FP01A03_3.txt",
        "FP01A03_4.txt",
        "AddOne.hs",
        "FP01A04_2.txt",
        "FirstElement.hs",
        "FP01A04_4.txt",
        "MakePair.hs",
        "PointIf.hs",
        "PointPatterns.hs",
        "PointGuards.hs",
        "FP01A06_1.txt",
        "BooleanXor.hs",
        "FP02A01_1.txt",
        "FP02A01_2.txt",
        "FP02A01_3.txt",
        "RemoveElem.hs",
        "CountEqual.hs",
        "FP02A03_1.txt",
        "TotalFilter.hs",
        "RecursiveSum.hs",
        "RecursivePositive.hs",
        "FoldSum.hs",
        "FoldPositive.hs",
        "FP02A04_5.txt",
        "FoldFilter.hs",
        "SearchTree.hs",
        "FP03A02_2.txt",
        "TreeInOrder.hs",
        "StrictOrder.hs",
        "CheckBST.hs",
        "FP03A03_1.txt",
        "FP03A03_2.txt",
        "FP03A03_3.txt",
        "FP03A03_4.txt",
        "FP03A03_5.txt",
        "DoubleAll.hs",
        "OddSquares.hs",
        "DivisibleByThree.hs",
        "IncreasingPairs.hs",
        "Positions.hs",
        "FP04A01_1.txt",
        "FP04A01_2.txt",
        "FP04A01_3.txt",
        "FP04A01_4.txt",
        "FP04A01_5.txt",
        "FP04A02_1.txt",
        "FP04A02_2.txt",
        "FP04A02_3.txt",
        "InsertDesc.hs",
        "InsertionDesc.hs",
        "QuickSortLast.hs",
        "ExtendedTree.hs",
        "TreeInsert.hs",
        "ExtendedInOrder.hs",
        "TreeSort.hs"});
    private static final Step[][] BASE_STEPS = join(OLD_STEPS, new Step[][]{
        {new Step("Return the media title", "A book and a film both have a title. We want one function that gets that title, whichever kind of media we give it.", "name (Person _ n) = n", "Imagine a Person holding an ID and a name. The underscore means we do not need the ID. We keep the name in n and return it.", "Implement titel :: Medium -> String for both Buch and Film.", new String[]{"titel (Buch _ t _) = t\ntitel (Film _ t _) = t", "titel (Buch _ t _) = t"}, 0, "Implement titel :: Medium -> String for both Buch and Film.", "___", "titel (Buch _ t _) = t\ntitel (Film _ t _) = t", "titel (Buch _ t _) = t")},
        {new Step("Detect long media", "A function can answer a yes-or-no question. Here we want to know whether a book title or a film is longer than a certain limit.", "length \"Hello\" > 3\n90 > 120", "Hello has 5 characters, so the first answer is True. The second answer is False. The > sign means strictly greater, not equal.", "Books are long when the title has more than 20 characters; films when duration exceeds 120 minutes.", new String[]{"istLang (Buch _ t _) = length t >= 20\nistLang (Film _ _ m) = m >= 120", "istLang (Buch _ t _) = length t > 20\nistLang (Film _ _ m) = m > 120"}, 1, "Books are long when the title has more than 20 characters; films when duration exceeds 120 minutes.", "___", "istLang (Buch _ t _) = length t > 20\nistLang (Film _ _ m) = m > 120", "istLang (Buch _ t _) = length t >= 20\nistLang (Film _ _ m) = m >= 120")},
        {new Step("Filter long media recursively", "Filtering means keeping only the items that pass a test. Recursion means solving a problem by repeating the same process on a smaller list.", "keep [] = []\nkeep (x:xs)\n  | x > 0 = x : keep xs\n  | otherwise = keep xs", "x is the first item and xs is everything after it. Keep a positive x, skip a negative or zero x, and repeat until the list is empty.", "Define filterLang without using filter.", new String[]{"filterLang [] = []\nfilterLang (m:ms)\n  | istLang m = m : filterLang ms\n  | otherwise = filterLang ms", "filterLang = filter istLang"}, 0, "Define filterLang without using filter.", "___", "filterLang [] = []\nfilterLang (m:ms)\n  | istLang m = m : filterLang ms\n  | otherwise = filterLang ms", "filterLang = filter istLang")},
        {new Step("Dice outcomes", "A set is a collection of distinct things. You write its members inside curly brackets.", "{red, blue, green}", "The set contains three possible colours. Order does not matter, and writing a colour twice does not add a new member.", "Write the set of possible dice outcomes.", new String[]{"{0,1,2,3,4,5}", "{1,2,3,4,5,6}"}, 1, "Write the set of possible dice outcomes.", "___", "{1,2,3,4,5,6}", "{0,1,2,3,4,5}")},
        {new Step("Square numbers", "A square number comes from multiplying a whole number by itself. A set can describe infinitely many numbers using a rule.", "{n² | n ∈ ℤ}\n0, 1, 4, 9, 16, ...", "Read the vertical line as 'such that'. ℤ means the integers, including negative numbers and zero. Both -3 and 3 give the square 9.", "Express all square numbers in set notation.", new String[]{"{n² | n ∈ ℤ}", "{2n | n ∈ ℤ}"}, 0, "Express all square numbers in set notation.", "___", "{n² | n ∈ ℤ}", "{2n | n ∈ ℤ}")},
        {new Step("Integer pairs", "A pair contains two values. Absolute difference tells you how far apart the two numbers are, regardless of which comes first.", "|7 - 5| = 2\n|5 - 7| = 2", "The bars turn the difference into a nonnegative distance. Both (7,5) and (5,7) are two units apart.", "Express all integer pairs that differ by exactly 3.", new String[]{"{(x,y) ∈ ℤ² | x-y = 3}", "{(x,y) ∈ ℤ² | |x-y| = 3}"}, 1, "Express all integer pairs that differ by exactly 3.", "___", "{(x,y) ∈ ℤ² | |x-y| = 3}", "{(x,y) ∈ ℤ² | x-y = 3}")},
        {new Step("Transitivity of ≤", "Transitivity means that a relationship can be followed through a middle value.", "2 ≤ 4, 4 ≤ 9\nTherefore 2 ≤ 9", "If the first number is no bigger than the second and the second is no bigger than the third, the first is no bigger than the third.", "Is x ≤ y transitive? Justify.", new String[]{"Yes: x ≤ y and y ≤ z imply x ≤ z.", "No: x ≤ y does not imply y ≤ x."}, 0, "Is x ≤ y transitive? Justify.", "___", "Yes: x ≤ y and y ≤ z imply x ≤ z.", "No: x ≤ y does not imply y ≤ x.")},
        {new Step("Transitivity of ≠", "Not every relationship can be followed through a middle value. To disprove transitivity, one example that breaks the rule is enough.", "Red ≠ Blue\nBlue ≠ Red\nRed = Red", "The first and second colours differ, and so do the second and third. But the first and third are the same.", "Is x ≠ y transitive? Give a counterexample.", new String[]{"Yes: distinct values must stay distinct.", "No: 1 ≠ 2 and 2 ≠ 1, but 1 = 1."}, 1, "Is x ≠ y transitive? Give a counterexample.", "___", "No: 1 ≠ 2 and 2 ≠ 1, but 1 = 1.", "Yes: distinct values must stay distinct.")},
        {new Step("Transitivity of divisibility", "A number is divisible by another if it can be divided with no remainder. You can chain exact divisions.", "20 = 2 × 10\n10 = 5 × 2\n20 = 10 × 2", "If 20 is a multiple of 10, and 10 is a multiple of 2, then 20 is also a multiple of 2.", "Is x divisible by y transitive?", new String[]{"Yes: x = ky and y = lz imply x = klz.", "No: 12 is divisible by 6 and 6 by 3, but not 12 by 3."}, 0, "Is x divisible by y transitive?", "___", "Yes: x = ky and y = lz imply x = klz.", "No: 12 is divisible by 6 and 6 by 3, but not 12 by 3.")},
        {new Step("Single parameter", "A lambda is an anonymous function (also called an unnamed function). In Haskell, a backslash introduces its input and an arrow points to what it returns. You can assign a lambda to a name or use it directly.", "\\n -> n * 2", "Give this function 4 and it returns 8. The letter n is just a name for the input.", "Express f(x) = x + 2 as a lambda.", new String[]{"\\x -> x * 2", "\\x -> x + 2"}, 1, "Express f(x) = x + 2 as a lambda.", "___", "\\x -> x + 2", "\\x -> x * 2")},
        {new Step("Free variable", "A function can use a value that was defined outside it. Such a value is called a free variable in that function.", "\\n -> n + bonus", "Only n is an input to this lambda. The value bonus must come from the surrounding code.", "Express f(y) = y + x²; x is free.", new String[]{"\\y -> y + x^2", "\\x -> y + x^2"}, 0, "Express f(y) = y + x²; x is free.", "___", "\\y -> y + x^2", "\\x -> y + x^2")},
        {new Step("Two parameters", "An anonymous function (lambda) can take more than one input. List their names before the arrow, then write the precise calculation from the formula. For example, f(a,b)=a-b becomes a lambda with body a-b.", "\\a b -> a - b", "Giving the function 8 and 3 produces 5. The order of the inputs matters.", "Express f(x,y) = y + 3x.", new String[]{"\\x y -> x + 3*y", "\\x y -> y + 3*x"}, 1, "Express f(x,y) = y + 3x.", "___", "\\x y -> y + 3*x", "\\x y -> x + 3*y")},
        {new Step("Three parameters", "A lambda can combine several inputs in a calculation. Brackets tell Haskell which parts to calculate together.", "\\a b c -> (a+b)*c", "With 2, 3 and 4, first add 2+3, then multiply by 4. The result is 20.", "Express f(x,y,z) = (x+y)(z-x).", new String[]{"\\x y z -> (x+y)*(z-x)", "\\x y z -> (x+y)*(x-z)"}, 0, "Express f(x,y,z) = (x+y)(z-x).", "___", "\\x y z -> (x+y)*(z-x)", "\\x y z -> (x+y)*(x-z)")},
        {new Step("Add three", "Applying a function means giving it a value. Replace its input name with that value and calculate the result.", "(\\n -> n+1) 4\n= 4+1\n= 5", "The 4 after the brackets is the input. Wherever n appears in the function body, put 4 instead.", "Reduce (λx → x+3) 5.", new String[]{"(λx → x+3) 5 → 3+3 → 6", "(λx → x+3) 5 → 5+3 → 8"}, 1, "Reduce (λx → x+3) 5.", "___", "(λx → x+3) 5 → 5+3 → 8", "(λx → x+3) 5 → 3+3 → 6")},
        {new Step("Square three", "The symbol ^ raises a number to a power. A power of 2 means multiplying the number by itself.", "(\\n -> n^2) 4\n= 4^2\n= 16", "Replace n with 4, then multiply 4 by 4. Do not confuse squaring with multiplying by 2.", "Reduce (λx → x²) 3.", new String[]{"(λx → x²) 3 → 3² → 9", "(λx → x²) 3 → 2*3 → 6"}, 0, "Reduce (λx → x²) 3.", "___", "(λx → x²) 3 → 3² → 9", "(λx → x²) 3 → 2*3 → 6")},
        {new Step("Nested lambda", "A function can contain another function. Work through the inputs one at a time, keeping track of which name each value belongs to.", "(\\a -> (\\b -> a+b) 2) 7\n= (\\b -> 7+b) 2\n= 9", "First replace a with 7. Then give the inner function its input, 2.", "Reduce (λy → (λx → x²+y) 3) 5.", new String[]{"(λy → (λx → x²+y) 3) 5 → 3²+3 → 12", "(λy → (λx → x²+y) 3) 5 → (λx → x²+5) 3 → 3²+5 → 14"}, 1, "Reduce (λy → (λx → x²+y) 3) 5.", "___", "(λy → (λx → x²+y) 3) 5 → (λx → x²+5) 3 → 3²+5 → 14", "(λy → (λx → x²+y) 3) 5 → 3²+3 → 12")},
        {new Step("Avoid capture", "When a function inside another function uses the same variable name as an outside value, substitution can accidentally change its meaning. Rename the inner input first.", "(\\a -> \\b -> a+b) b\n= (\\a -> \\c -> a+c) b\n= \\c -> b+c", "The outside b must stay outside. Renaming the inner b to c prevents them from being confused. Changing a bound input name like this is called alpha-renaming.", "Reduce (λy → (λx → x+y)) x without capturing free x.", new String[]{"(λy → (λz → z+y)) x → λz → z+x", "λx → x+x"}, 0, "Reduce (λy → (λx → x+y)) x without capturing free x.", "___", "(λy → (λz → z+y)) x → λz → z+x", "λx → x+x")},
        {new Step("addOne", "A type signature tells us what kind of input a function expects and what kind of result it gives.", "triple :: Int -> Int\ntriple n = n*3", "Int means a whole number. This function takes a whole number and gives another whole number back.", "Give an integer signature and implement addOne.", new String[]{"addOne :: Int -> Bool\naddOne x = x > 1", "addOne :: Int -> Int\naddOne x = x + 1"}, 1, "Give an integer signature and implement addOne.", "___", "addOne :: Int -> Int\naddOne x = x + 1", "addOne :: Int -> Bool\naddOne x = x > 1")},
        {new Step("sumList signature", "Square brackets around a type mean a list of values of that type. An arrow separates the input type from the result type.", "count :: [Int] -> Int", "The input could be [8,4,2]. The result is a single integer, not another list.", "Give the type of a function taking a list of integers and returning their sum.", new String[]{"sumList :: [Int] -> Int", "sumList :: Int -> [Int]"}, 0, "Give the type of a function taking a list of integers and returning their sum.", "___", "sumList :: [Int] -> Int", "sumList :: Int -> [Int]")},
        {new Step("firstElement", "A list has a first item and a remaining part. A lowercase type letter such as a means the function works with many kinds of values.", "headValue :: [a] -> a\nheadValue (x:xs) = x", "For [\"A\",\"B\"], x is \"A\" and xs is [\"B\"]. There is no first item in an empty list, so this definition needs a nonempty input.", "Give the polymorphic signature and implement firstElement.", new String[]{"firstElement :: [a] -> [a]\nfirstElement (_:xs) = xs", "firstElement :: [a] -> a\nfirstElement (x:_) = x"}, 1, "Give the polymorphic signature and implement firstElement.", "___", "firstElement :: [a] -> a\nfirstElement (x:_) = x", "firstElement :: [a] -> [a]\nfirstElement (_:xs) = xs")},
        {new Step("doubleAll signature", "When we multiply numbers, Haskell needs to know that their type supports arithmetic. Num is the name for types that support ordinary numeric operations.", "square :: Num a => a -> a\nsquare n = n*n", "The a stands for a numeric type. The part before => puts a requirement on that type.", "Give a suitable type for doubling every element of a numeric list.", new String[]{"doubleAll :: Num a => [a] -> [a]", "doubleAll :: [a] -> a"}, 0, "Give a suitable type for doubling every element of a numeric list.", "___", "doubleAll :: Num a => [a] -> [a]", "doubleAll :: [a] -> a")},
        {new Step("makePair", "A pair stores two values together. The two values do not have to be the same kind.", "combine :: a -> b -> (a,b)\ncombine x y = (x,y)", "Calling combine 5 \"Hi\" returns (5,\"Hi\"). The two type letters allow the inputs to be different.", "Implement a polymorphic pair constructor.", new String[]{"makePair :: a -> a -> a\nmakePair x y = x", "makePair :: a -> b -> (a,b)\nmakePair x y = (x,y)"}, 1, "Implement a polymorphic pair constructor.", "___", "makePair :: a -> b -> (a,b)\nmakePair x y = (x,y)", "makePair :: a -> a -> a\nmakePair x y = x")},
        {new Step("if-then-else", "Use if to ask a yes-or-no question. Haskell returns the value after then if the answer is True, otherwise the value after else.", "if n == 0 then \"Zero\" else \"Other\"", "== tests equality. When several conditions are possible, check the most specific one first.", "Implement classifyPoint with if-then-else, returning Ursprung, x-Achse, y-Achse or Sonstiges.", new String[]{"classifyPoint (x,y) = if x == 0 && y == 0 then \"Ursprung\" else if y == 0 then \"x-Achse\" else if x == 0 then \"y-Achse\" else \"Sonstiges\"", "classifyPoint (x,y) = if x == 0 then \"x-Achse\" else \"Sonstiges\""}, 0, "Implement classifyPoint with if-then-else, returning Ursprung, x-Achse, y-Achse or Sonstiges.", "___", "classifyPoint (x,y) = if x == 0 && y == 0 then \"Ursprung\" else if y == 0 then \"x-Achse\" else if x == 0 then \"y-Achse\" else \"Sonstiges\"", "classifyPoint (x,y) = if x == 0 then \"x-Achse\" else \"Sonstiges\"")},
        {new Step("Pattern matching", "Pattern matching lets you write a separate rule for different shapes or values of input. Haskell tries the rules from top to bottom.", "describe (0,0) = \"Both zero\"\ndescribe (_,0) = \"Second zero\"\ndescribe _ = \"Other\"", "The underscore matches anything. The exact pair (0,0) goes first because it also matches the second rule.", "Implement classifyPoint with patterns only.", new String[]{"classifyPoint _ = \"Sonstiges\"\nclassifyPoint (0,0) = \"Ursprung\"", "classifyPoint (0,0) = \"Ursprung\"\nclassifyPoint (_,0) = \"x-Achse\"\nclassifyPoint (0,_) = \"y-Achse\"\nclassifyPoint _ = \"Sonstiges\""}, 1, "Implement classifyPoint with patterns only.", "___", "classifyPoint (0,0) = \"Ursprung\"\nclassifyPoint (_,0) = \"x-Achse\"\nclassifyPoint (0,_) = \"y-Achse\"\nclassifyPoint _ = \"Sonstiges\"", "classifyPoint _ = \"Sonstiges\"\nclassifyPoint (0,0) = \"Ursprung\"")},
        {new Step("Guards", "Guards are another way to choose between several conditions. Each line starts with |, and otherwise is the final fallback.", "label n\n  | n > 0 = \"Positive\"\n  | n < 0 = \"Negative\"\n  | otherwise = \"Zero\"", "Haskell checks each condition in order and uses the first one that is true.", "Implement classifyPoint with guards.", new String[]{"classifyPoint (x,y)\n  | x == 0 && y == 0 = \"Ursprung\"\n  | y == 0 = \"x-Achse\"\n  | x == 0 = \"y-Achse\"\n  | otherwise = \"Sonstiges\"", "classifyPoint (x,y)\n  | otherwise = \"Sonstiges\"\n  | x == 0 && y == 0 = \"Ursprung\""}, 0, "Implement classifyPoint with guards.", "___", "classifyPoint (x,y)\n  | x == 0 && y == 0 = \"Ursprung\"\n  | y == 0 = \"x-Achse\"\n  | x == 0 = \"y-Achse\"\n  | otherwise = \"Sonstiges\"", "classifyPoint (x,y)\n  | otherwise = \"Sonstiges\"\n  | x == 0 && y == 0 = \"Ursprung\"")},
        {new Step("Truth table", "XOR means exclusive OR. Imagine two switches: the output is on only when exactly one switch is on.", "Off, On → On\nOn, On → Off", "Two equal inputs give False. Two different inputs give True.", "What are XOR outputs for TT, TF, FT, FF?", new String[]{"True, True, True, False", "False, True, True, False"}, 1, "What are XOR outputs for TT, TF, FT, FF?", "___", "False, True, True, False", "True, True, True, False")},
        {new Step("Pattern-only implementation", "Boolean values have two possible shapes: True and False. You can give a function separate pattern rules for them.", "same True True = True\nsame False False = True\nsame _ _ = False", "This example checks whether two inputs agree without using an if or an equality operator. For XOR, you want the opposite behaviour.", "Implement xor exclusively with pattern matching.", new String[]{"xor True False = True\nxor False True = True\nxor _ _ = False", "xor a b = a /= b"}, 0, "Implement xor exclusively with pattern matching.", "___", "xor True False = True\nxor False True = True\nxor _ _ = False", "xor a b = a /= b")},
        {new Step("First application", "A factorial multiplies a positive whole number by the factorial of the number just below it. The special starting rule is f(0)=1.", "f(3) = 3*f(2)", "Replace the input in the rule with 3. The next call is f(2), which is a smaller version of the same problem.", "Apply (λn → n*f(n-1)) 5 once.", new String[]{"5*f(5)", "5*f(4)"}, 1, "Apply (λn → n*f(n-1)) 5 once.", "___", "5*f(4)", "5*f(5)")},
        {new Step("Second application", "To expand a recursive function, replace one of its remaining calls using the same function rule again.", "3*f(2)\n= 3*(2*f(1))", "Only the inner call changes. The factor 3 stays outside the brackets.", "Replace f(4) with the lambda and apply it.", new String[]{"5*((λn → n*f(n-1)) 4) → 5*(4*f(3))", "5*(4*f(4))"}, 0, "Replace f(4) with the lambda and apply it.", "___", "5*((λn → n*f(n-1)) 4) → 5*(4*f(3))", "5*(4*f(4))")},
        {new Step("Third application", "Repeated expansion reveals the multiplication one factor at a time. Stop expanding when the question asks you to stop.", "3*(2*f(1))\n= 3*(2*(1*f(0)))", "The new factor is 1 and the next call is f(0). Each application decreases the argument by one.", "Replace f(3) with the lambda and apply it.", new String[]{"5*(4*(3*f(3)))", "5*(4*((λn → n*f(n-1)) 3)) → 5*(4*(3*f(2)))"}, 1, "Replace f(3) with the lambda and apply it.", "___", "5*(4*((λn → n*f(n-1)) 3)) → 5*(4*(3*f(2)))", "5*(4*(3*f(3)))")},
        {new Step("removeElem", "To remove a value from a list, inspect the first item, decide whether to keep it, and do the same with the rest of the list.", "Remove 4 from [4,2,4,8]\n→ [2,8]", "Skip both copies of 4. In Haskell, x:xs splits a nonempty list into its first item and remaining items.", "Remove all occurrences using recursion and pattern matching.", new String[]{"removeElem _ [] = []\nremoveElem a (x:xs)\n  | a == x = removeElem a xs\n  | otherwise = x : removeElem a xs", "removeElem a (x:xs) = xs"}, 0, "Remove all occurrences using recursion and pattern matching.", "___", "removeElem _ [] = []\nremoveElem a (x:xs)\n  | a == x = removeElem a xs\n  | otherwise = x : removeElem a xs", "removeElem a (x:xs) = xs")},
        {new Step("countEqual", "Compare the two lists side by side, one position at a time. Count a point whenever both values at that position match.", "[1,8,3]\n[1,2]\nMatches: first position only → 1", "Stop as soon as either list runs out. Do not count extra items from the longer list.", "Count equal elements at corresponding positions, ignoring extra elements.", new String[]{"countEqual (x:xs) (y:ys) = 1 + countEqual xs ys", "countEqual [] _ = 0\ncountEqual _ [] = 0\ncountEqual (x:xs) (y:ys) = (if x == y then 1 else 0) + countEqual xs ys"}, 1, "Count equal elements at corresponding positions, ignoring extra elements.", "___", "countEqual [] _ = 0\ncountEqual _ [] = 0\ncountEqual (x:xs) (y:ys) = (if x == y then 1 else 0) + countEqual xs ys", "countEqual (x:xs) (y:ys) = 1 + countEqual xs ys")},
        {new Step("Trace the failure", "A recursive list function needs a rule for the empty list. If it only knows how to handle a first item and a rest, it gets stuck when there are no items left.", "go (x:xs) = x : go xs\ngo [7] → 7 : go []", "The second call has an empty list, which cannot match x:xs. Haskell may show the beginning of a result before reaching the error.", "Evaluate the supplied filter even [1,2,3,4,5,6], which has no [] equation.", new String[]{"filter even [2,3,4,5,6] → 2:filter even [3,4,5,6] → 2:filter even [4,5,6] → 2:4:filter even [5,6] → 2:4:filter even [6] → 2:4:6:filter even [] → error", "filter even [1,2,3,4,5,6] → [2,4,6] without error"}, 0, "Evaluate the supplied filter even [1,2,3,4,5,6], which has no [] equation.", "___", "filter even [2,3,4,5,6] → 2:filter even [3,4,5,6] → 2:filter even [4,5,6] → 2:4:filter even [5,6] → 2:4:filter even [6] → 2:4:6:filter even [] → error", "filter even [1,2,3,4,5,6] → [2,4,6] without error")},
        {new Step("Add the missing base case", "A base case is the stopping rule for recursion. A filter that receives no items should return no items.", "keep _ [] = []", "The underscore ignores the test function, because there are no items to test.", "Repair the supplied filter definition.", new String[]{"filter _ [] = error \"empty\"", "filter _ [] = []"}, 1, "Repair the supplied filter definition.", "___", "filter _ [] = []", "filter _ [] = error \"empty\"")},
        {new Step("Recursive summe", "To add a list, take its first number and add the sum of everything after it. An empty list adds up to zero.", "sum [4,2] = 4 + sum [2]\n= 4 + 2 + sum []\n= 6", "Zero is the starting value, and + is the operation that joins each item to the answer for the rest.", "Implement summe using f [] = v and f (x:xs) = op x (f xs).", new String[]{"summe [] = 0\nsumme (x:xs) = x + summe xs", "summe [] = 1\nsumme (x:xs) = x * summe xs"}, 0, "Implement summe using f [] = v and f (x:xs) = op x (f xs).", "___", "summe [] = 0\nsumme (x:xs) = x + summe xs", "summe [] = 1\nsumme (x:xs) = x * summe xs")},
        {new Step("Recursive allPositive", "To check that every item passes a test, combine the test for the first item with the answer for the rest.", "2 > 0 && 5 > 0 && True\n= True", "&& means both sides must be true. An empty list returns True because it contains no item that breaks the rule.", "Implement allPositive using the structural recursion pattern.", new String[]{"allPositive [] = False\nallPositive (x:xs) = x > 0 || allPositive xs", "allPositive [] = True\nallPositive (x:xs) = x > 0 && allPositive xs"}, 1, "Implement allPositive using the structural recursion pattern.", "___", "allPositive [] = True\nallPositive (x:xs) = x > 0 && allPositive xs", "allPositive [] = False\nallPositive (x:xs) = x > 0 || allPositive xs")},
        {new Step("Fold summe", "foldr is a ready-made way to combine the items of a list. Give it an operation, a starting value and a list.", "foldr (*) 1 [2,3,4]\n= 2*(3*(4*1))\n= 24", "Here the operation is multiplication and the starting value is 1. To sum a list, use addition and 0 instead.", "Reimplement summe with foldr.", new String[]{"summe = foldr (+) 0", "summe = foldr (*) 1"}, 0, "Reimplement summe with foldr.", "___", "summe = foldr (+) 0", "summe = foldr (*) 1")},
        {new Step("Fold allPositive", "A fold can combine yes-or-no tests, not just numbers. Its second input is the result already calculated for the rest of the list.", "foldr (\\x rest -> x < 10 && rest) True [2,7]\n= True", "Every number must be smaller than 10. Starting with True makes the empty-list case work.", "Reimplement allPositive with foldr.", new String[]{"allPositive = foldr (\\x acc -> x > 0 || acc) False", "allPositive = foldr (\\x acc -> x > 0 && acc) True"}, 1, "Reimplement allPositive with foldr.", "___", "allPositive = foldr (\\x acc -> x > 0 && acc) True", "allPositive = foldr (\\x acc -> x > 0 || acc) False")},
        {new Step("Right and left fold", "foldr puts the brackets starting from the right, while foldl starts with the left. Some operations care about that order.", "foldr (-) 0 [2,4] = 2-(4-0) = -2\nfoldl (-) 0 [2,4] = (0-2)-4 = -6", "Subtraction gives different results because of the brackets. Ordinary integer addition gives the same total whichever way we group it.", "Evaluate foldr (+) 0 [1,2,3] and foldl (+) 0 [1,2,3]; explain equality and give a counterexample.", new String[]{"foldr: 1+(2+(3+0))=6; foldl: ((0+1)+2)+3=6. Addition is associative with identity 0. Subtraction: foldr (-) 0 [1,2,3]=2; foldl (-) 0 [1,2,3]=-6.", "Both folds always give identical results for every operator."}, 0, "Evaluate foldr (+) 0 [1,2,3] and foldl (+) 0 [1,2,3]; explain equality and give a counterexample.", "___", "foldr: 1+(2+(3+0))=6; foldl: ((0+1)+2)+3=6. Addition is associative with identity 0. Subtraction: foldr (-) 0 [1,2,3]=2; foldl (-) 0 [1,2,3]=-6.", "Both folds always give identical results for every operator.")},
        {new Step("ffilter", "A fold can build a new list. Decide whether to put each item in front of the result for the remaining items.", "foldr (\\x rest -> if x > 5 then x:rest else rest) [] [2,8,6]\n= [8,6]", "Use : to add an item to the front of a list. If the test fails, simply return the rest unchanged.", "Implement ffilter :: (a -> Bool) -> [a] -> [a] using foldr.", new String[]{"ffilter p = foldr (\\x acc -> if p x then acc else x:acc) []", "ffilter p = foldr (\\x acc -> if p x then x:acc else acc) []"}, 1, "Implement ffilter :: (a -> Bool) -> [a] -> [a] using foldr.", "___", "ffilter p = foldr (\\x acc -> if p x then x:acc else acc) []", "ffilter p = foldr (\\x acc -> if p x then acc else x:acc) []")},
        {new Step("Construct the given tree", "A tree is made of nodes with a value and two possible branches. An empty branch is represented by Leer.", "Knoten (Knoten Leer 2 Leer) 5 Leer", "The root value is 5. Its left branch contains 2 and its right branch is empty.", "Build Baum Int with root 4, left node 2 with leaves 1 and 3, right node 7.", new String[]{"baum = Knoten (Knoten (Knoten Leer 1 Leer) 2 (Knoten Leer 3 Leer)) 4 (Knoten Leer 7 Leer)", "baum = Knoten (Knoten Leer 7 Leer) 4 (Knoten Leer 2 Leer)"}, 0, "Build Baum Int with root 4, left node 2 with leaves 1 and 3, right node 7.", "___", "baum = Knoten (Knoten (Knoten Leer 1 Leer) 2 (Knoten Leer 3 Leer)) 4 (Knoten Leer 7 Leer)", "baum = Knoten (Knoten Leer 7 Leer) 4 (Knoten Leer 2 Leer)")},
        {new Step("Three traversals", "A traversal is a recipe for visiting every value in a tree. The names tell you when to visit the root: before, between or after its branches.", "  5\n / \\\n2   8\nPre: [5,2,8]\nIn: [2,5,8]\nPost: [2,8,5]", "Preorder visits the root first, inorder between left and right, and postorder last. A search tree has smaller values on the left and larger values on the right.", "Give preorder, inorder, postorder and decide whether this tree is a BST.", new String[]{"Pre: [1,2,3,4,7]; In: [4,2,1,3,7]; Post: [4,7,2,3,1]. No.", "Pre: [4,2,1,3,7]; In: [1,2,3,4,7]; Post: [1,3,2,7,4]. Yes: each left subtree is smaller and right subtree larger."}, 1, "Give preorder, inorder, postorder and decide whether this tree is a BST.", "___", "Pre: [4,2,1,3,7]; In: [1,2,3,4,7]; Post: [1,3,2,7,4]. Yes: each left subtree is smaller and right subtree larger.", "Pre: [1,2,3,4,7]; In: [4,2,1,3,7]; Post: [4,7,2,3,1]. No.")},
        {new Step("listeInOrder", "To turn a tree into a list in inorder, collect the left branch, then the current value, then the right branch.", "[2] ++ [5] ++ [8]\n= [2,5,8]", "++ joins lists together. Wrap a single root value in square brackets before joining it. An empty branch contributes [].", "Implement listeInOrder :: Baum a -> [a].", new String[]{"listeInOrder Leer = []\nlisteInOrder (Knoten l x r) = listeInOrder l ++ [x] ++ listeInOrder r", "listeInOrder (Knoten l x r) = [x] ++ listeInOrder l ++ listeInOrder r"}, 0, "Implement listeInOrder :: Baum a -> [a].", "___", "listeInOrder Leer = []\nlisteInOrder (Knoten l x r) = listeInOrder l ++ [x] ++ listeInOrder r", "listeInOrder (Knoten l x r) = [x] ++ listeInOrder l ++ listeInOrder r")},
        {new Step("Strict ordering", "A strictly increasing list has every next value larger than the previous one. Equal neighbours are not allowed.", "[1,3,8] → True\n[1,3,3] → False", "Compare adjacent values using <, not <=. A list of zero or one item has no pair that could break the rule.", "Implement istSortiert :: Ord a => [a] -> Bool.", new String[]{"istSortiert (x:y:xs) = x <= y && istSortiert (y:xs)", "istSortiert [] = True\nistSortiert [_] = True\nistSortiert (x:y:xs) = x < y && istSortiert (y:xs)"}, 1, "Implement istSortiert :: Ord a => [a] -> Bool.", "___", "istSortiert [] = True\nistSortiert [_] = True\nistSortiert (x:y:xs) = x < y && istSortiert (y:xs)", "istSortiert (x:y:xs) = x <= y && istSortiert (y:xs)")},
        {new Step("Composition", "Composition means connecting two functions so the output of one becomes the input of the next. In Haskell, use a dot between them.", "(length . words) \"Hello world\"\n= length [\"Hello\",\"world\"]\n= 2", "The function on the right runs first. words makes a list, then length counts its items.", "Implement istBST using (.) and the preceding two functions.", new String[]{"istBST = istSortiert . listeInOrder", "istBST = listeInOrder . istSortiert"}, 0, "Implement istBST using (.) and the preceding two functions.", "___", "istBST = istSortiert . listeInOrder", "istBST = listeInOrder . istSortiert")},
        {new Step("Squares", "A list comprehension builds a new list from an existing collection. The expression before | says what to produce.", "[n*2 | n <- [1..4]]\n= [2,4,6,8]", "The generator n <- [1..4] tries each number in order. The expression n*2 calculates the new item.", "Evaluate [x^2 | x <- [1..5]].", new String[]{"[2,4,6,8,10]", "[1,4,9,16,25]"}, 1, "Evaluate [x^2 | x <- [1..5]].", "___", "[1,4,9,16,25]", "[2,4,6,8,10]")},
        {new Step("Products", "A comprehension can use two generators. For every value from the first generator, it tries all values from the second.", "[(x,y) | x <- [1,2], y <- [7,8]]\n= [(1,7),(1,8),(2,7),(2,8)]", "The first generator is the outside loop. The second starts over for each new x.", "Evaluate [x*y | x <- [1..3], y <- [1..2]].", new String[]{"[1,2,2,4,3,6]", "[1,2,3,2,4,6]"}, 0, "Evaluate [x*y | x <- [1..3], y <- [1..2]].", "___", "[1,2,2,4,3,6]", "[1,2,3,2,4,6]")},
        {new Step("Swap generators", "Swapping two generators changes which value stays fixed while the other one changes.", "[(x,y) | y <- [7,8], x <- [1,2]]\n= [(1,7),(2,7),(1,8),(2,8)]", "The pairs are the same as before, but their order changes because y now controls the outside loop.", "Evaluate the product list when the generator order is reversed and explain.", new String[]{"[1,2,2,4,3,6]; generators never change order.", "[1,2,3,2,4,6]; y is now the outer loop, so the order changes."}, 1, "Evaluate the product list when the generator order is reversed and explain.", "___", "[1,2,3,2,4,6]; y is now the outer loop, so the order changes.", "[1,2,2,4,3,6]; generators never change order.")},
        {new Step("Multiples of three", "A comprehension can keep only the numbers that pass a condition. mod tells us the remainder after division.", "[n | n <- [1..8], n `mod` 2 == 0]\n= [2,4,6,8]", "The comma introduces an extra test. A remainder of zero means the number is exactly divisible.", "Produce numbers 1 to 30 divisible by 3 using a comprehension.", new String[]{"[x | x <- [1..30], x `mod` 3 == 0]", "[x | x <- [1..30], x `mod` 3 /= 0]"}, 0, "Produce numbers 1 to 30 divisible by 3 using a comprehension.", "___", "[x | x <- [1..30], x `mod` 3 == 0]", "[x | x <- [1..30], x `mod` 3 /= 0]")},
        {new Step("Triangular pairs", "The range of the second generator can depend on the first generator. This avoids creating pairs that do not meet a requirement.", "[(x,y) | x <- [1..2], y <- [x..2]]\n= [(1,1),(1,2),(2,2)]", "When x is 2, the second range starts at 2 rather than 1. This keeps y at least as large as x.", "Generate [(1,1),(1,2),(1,3),(2,2),(2,3),(3,3)].", new String[]{"[(x,y) | x <- [1..3], y <- [1..x]]", "[(x,y) | x <- [1..3], y <- [x..3]]"}, 1, "Generate [(1,1),(1,2),(1,3),(2,2),(2,3),(3,3)].", "___", "[(x,y) | x <- [1..3], y <- [x..3]]", "[(x,y) | x <- [1..3], y <- [1..x]]")},
        {new Step("doubleAll", "A comprehension can transform every item in a list. You do not need to write a separate recursive function.", "[x+1 | x <- [4,8]]\n= [5,9]", "Take x from the original list and calculate the expression on the left for each x.", "Implement doubleAll :: [Int] -> [Int] solely with a comprehension.", new String[]{"doubleAll xs = [2*x | x <- xs]", "doubleAll xs = [x^2 | x <- xs]"}, 0, "Implement doubleAll :: [Int] -> [Int] solely with a comprehension.", "___", "doubleAll xs = [2*x | x <- xs]", "doubleAll xs = [x^2 | x <- xs]")},
        {new Step("oddSquares", "An odd square comes from squaring an odd number. To limit the number of digits, stop before the square reaches the next power of ten.", "[n^2 | n <- [1..9], odd n]\n= [1,9,25,49,81]", "odd checks whether a number is odd. For squares with at most three digits, use roots whose squares are less than 1000.", "Generate all odd square numbers with at most three digits.", new String[]{"oddSquares = [x^2 | x <- [1..99], odd x]", "oddSquares = [x^2 | x <- [1..31], odd x]"}, 1, "Generate all odd square numbers with at most three digits.", "___", "oddSquares = [x^2 | x <- [1..31], odd x]", "oddSquares = [x^2 | x <- [1..99], odd x]")},
        {new Step("multiplesOfThree", "A divisor of n is a positive number that divides n exactly. You can require a divisor to pass a second divisibility test too.", "[d | d <- [1..8], 8 `mod` d == 0]\n= [1,2,4,8]", "Start with all possible positive divisors. Keep only values with zero remainder; add another condition if required.", "Return the positive divisors of positive n which are divisible by 3.", new String[]{"multiplesOfThree n = [d | d <- [1..n], n `mod` d == 0, d `mod` 3 == 0]", "multiplesOfThree n = [d | d <- [1..n], d `mod` 3 == 0]"}, 0, "Return the positive divisors of positive n which are divisible by 3.", "___", "multiplesOfThree n = [d | d <- [1..n], n `mod` d == 0, d `mod` 3 == 0]", "multiplesOfThree n = [d | d <- [1..n], d `mod` 3 == 0]")},
        {new Step("pairsIncreasing", "To generate pairs where the second number must be larger than the first, start the second range one above the first number.", "[(x,y) | x <- [1..2], y <- [x+1..3]]\n= [(1,2),(1,3),(2,3)]", "x+1 rules out pairs with two equal numbers.", "Generate pairs 1 <= x < y <= n.", new String[]{"pairsIncreasing n = [(x,y) | x <- [1..n], y <- [x..n]]", "pairsIncreasing n = [(x,y) | x <- [1..n], y <- [x+1..n]]"}, 1, "Generate pairs 1 <= x < y <= n.", "___", "pairsIncreasing n = [(x,y) | x <- [1..n], y <- [x+1..n]]", "pairsIncreasing n = [(x,y) | x <- [1..n], y <- [x..n]]")},
        {new Step("position", "An index is the position of an item in a list. Haskell usually counts from zero. zip can attach an index to each item.", "zip [0..] [\"a\",\"b\",\"a\"]\n= [(0,\"a\"),(1,\"b\"),(2,\"a\")]", "Find the pairs whose value matches what you want and return only their index.", "Return all zero-based indices where an element occurs.", new String[]{"position a xs = [i | (i,x) <- zip [0..] xs, x == a]", "position a xs = [i | (i,x) <- zip [1..] xs, x == a]"}, 0, "Return all zero-based indices where an element occurs.", "___", "position a xs = [i | (i,x) <- zip [0..] xs, x == a]", "position a xs = [i | (i,x) <- zip [1..] xs, x == a]")},
        {new Step("Use every input exactly once", "A Countdown solver tries different arrangements of numbers to reach a target. To require every number, rearrange the full list without dropping any items.", "permutations [2,7]\n= [[2,7],[7,2]]", "Each arrangement contains every original number. Build expressions from each arrangement and keep the ones that evaluate to the target.", "Extend the lecture solver without changing its helpers. Define solutionsAll :: [Int] -> Int -> [Expr]. Assume the lecture provides exprs and eval.", new String[]{"solutionsAll ns target = solutions ns target", "solutionsAll ns target = [e | ns' <- permutations ns, e <- exprs ns', eval e == [target]]"}, 1, "Extend the lecture solver without changing its helpers. Define solutionsAll :: [Int] -> Int -> [Expr]. Assume the lecture provides exprs and eval.", "___", "solutionsAll ns target = [e | ns' <- permutations ns, e <- exprs ns', eval e == [target]]", "solutionsAll ns target = solutions ns target")},
        {new Step("Add Pow constructor and Show", "A new operation needs a name in the data type and a way to display it. Show controls how Haskell prints a value.", "data Op = Add | Mul\ninstance Show Op where\n  show Add = \"+\"\n  show Mul = \"*\"", "Op lists the available operations. Each Show rule gives a printable symbol for one operation. Add a new choice and its symbol.", "Extend Op and its Show instance, keeping the previous constructors and their symbols.", new String[]{"data Op = Add | Sub | Mul | Div | Pow\n-- in instance Show Op:\nshow Pow = \"^\"", "data Op = Add | Sub | Mul | Div\n-- in instance Show Op:\nshow Mul = \"^\""}, 0, "Extend Op and its Show instance, keeping the previous constructors and their symbols.", "___", "data Op = Add | Sub | Mul | Div | Pow\n-- in instance Show Op:\nshow Pow = \"^\"", "data Op = Add | Sub | Mul | Div\n-- in instance Show Op:\nshow Mul = \"^\"")},
        {new Step("Power validity", "Before trying an operation, the solver checks whether the inputs meet its rules. An exponent is the number of times a base is multiplied by itself.", "2^3 = 2*2*2 = 8\n2^4 = 16", "The task restricts the base and exponent. Use comparisons joined with && so all conditions must be satisfied.", "Add the Pow case to valid with base >1 and exponent in [2,4].", new String[]{"valid Pow x y = x >= 1 && y >= 1 && y <= 4", "valid Pow x y = x > 1 && y >= 2 && y <= 4"}, 1, "Add the Pow case to valid with base >1 and exponent in [2,4].", "___", "valid Pow x y = x > 1 && y >= 2 && y <= 4", "valid Pow x y = x >= 1 && y >= 1 && y <= 4")},
        {new Step("Apply and combine", "The solver needs two things for an operation: a way to calculate its result and a way to include it among possible expressions.", "apply Add x y = x+y\nops = [Add, Sub, Mul, Div]", "apply does the calculation. The operation list tells the solver what to try when combining two expressions. Update both parts for a new operation.", "Extend apply and combine so exponentiation is evaluated and generated.", new String[]{"apply Pow x y = x ^ y\n-- extend the operation list used by combine:\nops = [Add, Sub, Mul, Div, Pow]", "apply Pow x y = x * y\nops = [Add, Sub, Mul, Div]"}, 0, "Extend apply and combine so exponentiation is evaluated and generated.", "___", "apply Pow x y = x ^ y\n-- extend the operation list used by combine:\nops = [Add, Sub, Mul, Div, Pow]", "apply Pow x y = x * y\nops = [Add, Sub, Mul, Div]")},
        {new Step("Check the examples", "Test a solver with small inputs where you can work out the possible answers by hand. This helps check whether it follows the rules.", "Input [2,3], target 6\n2*3 reaches 6 using both inputs.", "Check the target, whether all required numbers are used, and whether the operation is allowed. Different orders can give different expressions.", "Evaluate eval (App Pow (Val 2) (Val 3)), solutions [2,3] 8, solutionsAll [2,3] 2 and solutionsAll [2,3] 5 under the stated examples.", new String[]{"[6]; []; [2]; [(2+3)]", "[8]; [(2^3)]; []; [(2+3),(3+2)]"}, 1, "Evaluate eval (App Pow (Val 2) (Val 3)), solutions [2,3] 8, solutionsAll [2,3] 2 and solutionsAll [2,3] 5 under the stated examples.", "___", "[8]; [(2^3)]; []; [(2+3),(3+2)]", "[6]; []; [2]; [(2+3)]")},
        {new Step("Insertion trace", "Insertion sort works like arranging playing cards. Pick up one new value and put it in the right place among the values already sorted.", "Start []\nInsert 7 → [7]\nInsert 2 → [2,7]\nInsert 5 → [2,5,7]", "Read the input from left to right. After every insertion, the growing list is still sorted.", "Insert [5,2,4,1,3] left to right into an empty sorted list.", new String[]{"[5] → [2,5] → [2,4,5] → [1,2,4,5] → [1,2,3,4,5]", "[5] → [5,2] → [5,2,4] → [5,2,4,1] → [5,2,4,1,3]"}, 0, "Insert [5,2,4,1,3] left to right into an empty sorted list.", "___", "[5] → [2,5] → [2,4,5] → [1,2,4,5] → [1,2,3,4,5]", "[5] → [5,2] → [5,2,4] → [5,2,4,1] → [5,2,4,1,3]")},
        {new Step("Quicksort partitions", "Quicksort chooses a value called a pivot. Put smaller values on one side and larger or equal values on the other, then sort each side in the same way.", "[3,1,5,2]\nPivot: 3\nLeft: [1,2], right: [5]", "After sorting the two sides, put the pivot between them. Empty lists and single-item lists are already sorted.", "Sort [4,1,6,2,5,3], always choosing the first pivot. Record all nonempty partitions.", new String[]{"4: [1,6] | [2,5,3]; result [1,2,3,4,5,6]", "4: [1,2,3] | [6,5]; 1: [] | [2,3]; 2: [] | [3]; 3: [] | []; 6: [5] | []; 5: [] | []; result [1,2,3,4,5,6]"}, 1, "Sort [4,1,6,2,5,3], always choosing the first pivot. Record all nonempty partitions.", "___", "4: [1,2,3] | [6,5]; 1: [] | [2,3]; 2: [] | [3]; 3: [] | []; 6: [5] | []; 5: [] | []; result [1,2,3,4,5,6]", "4: [1,6] | [2,5,3]; result [1,2,3,4,5,6]")},
        {new Step("Best and worst inputs", "When inserting into an array, a value that belongs near the front may require shifting many existing items. Quicksort is fastest when its pivot divides the work fairly evenly.", "[1,2,3] → 0 inverted pairs\n[3,2,1] → 3 inverted pairs", "With the usual array insertion algorithm, sorted input needs the fewest shifts. If Haskell scans a list from its front, comparison costs can differ. First-pivot quicksort on already sorted input splits very unevenly.", "Compare ascending, descending and mixed lists for left-to-right insertion sort and first-pivot quicksort.", new String[]{"Ascending: fewest shifts (0 inversions); descending: most shifts (10 inversions); mixed: intermediate. First-pivot quicksort on ascending/descending lists makes partitions of sizes 0 and n-1, yielding quadratic work.", "Descending is always best for insertion sort; sorted input guarantees balanced quicksort."}, 0, "Compare ascending, descending and mixed lists for left-to-right insertion sort and first-pivot quicksort.", "___", "Ascending: fewest shifts (0 inversions); descending: most shifts (10 inversions); mixed: intermediate. First-pivot quicksort on ascending/descending lists makes partitions of sizes 0 and n-1, yielding quadratic work.", "Descending is always best for insertion sort; sorted input guarantees balanced quicksort.")},
        {new Step("Insert descending", "Descending order means biggest to smallest. To insert a new value, walk through the list until you find where it belongs.", "Insert 7 into [9,5,2]\n→ [9,7,5,2]", "Keep values that are bigger than the new one. Insert before the first value that is no bigger, or at the end if needed.", "Implement insertDesc :: Ord a => a -> [a] -> [a].", new String[]{"insertDesc x (y:ys)\n  | x <= y = x:y:ys\n  | otherwise = y:insertDesc x ys", "insertDesc x [] = [x]\ninsertDesc x (y:ys)\n  | x >= y = x:y:ys\n  | otherwise = y:insertDesc x ys"}, 1, "Implement insertDesc :: Ord a => a -> [a] -> [a].", "___", "insertDesc x [] = [x]\ninsertDesc x (y:ys)\n  | x >= y = x:y:ys\n  | otherwise = y:insertDesc x ys", "insertDesc x (y:ys)\n  | x <= y = x:y:ys\n  | otherwise = y:insertDesc x ys")},
        {new Step("Insertion sort descending", "Once you know how to insert one value correctly, you can sort a whole list by repeating that operation from an empty list.", "foldr insert [] [a,b,c]\n= insert a (insert b (insert c []))", "The insertion function maintains the sorted order each time. The fold repeats the insertion for every item.", "Implement insertionSortDesc using insertDesc.", new String[]{"insertionSortDesc = foldr insertDesc []", "insertionSortDesc = foldr (:) []"}, 0, "Implement insertionSortDesc using insertDesc.", "___", "insertionSortDesc = foldr insertDesc []", "insertionSortDesc = foldr (:) []")},
        {new Step("Last-pivot quicksort", "Instead of using the first item as the pivot, you can choose the last one. Remove that pivot from the items you need to sort.", "last [8,3,6] = 6\ninit [8,3,6] = [8,3]", "last gives you the pivot and init gives the other items. Handle the empty list separately, because it has no last item.", "Implement quickSortLastPivot using the last element of each nonempty list.", new String[]{"quickSortLastPivot (p:xs) = quickSortLastPivot [x | x <- xs, x < p] ++ [p] ++ quickSortLastPivot [x | x <- xs, x >= p]", "quickSortLastPivot [] = []\nquickSortLastPivot xs = quickSortLastPivot [x | x <- init xs, x < p] ++ [p] ++ quickSortLastPivot [x | x <- init xs, x >= p]\n  where p = last xs"}, 1, "Implement quickSortLastPivot using the last element of each nonempty list.", "___", "quickSortLastPivot [] = []\nquickSortLastPivot xs = quickSortLastPivot [x | x <- init xs, x < p] ++ [p] ++ quickSortLastPivot [x | x <- init xs, x >= p]\n  where p = last xs", "quickSortLastPivot (p:xs) = quickSortLastPivot [x | x <- xs, x < p] ++ [p] ++ quickSortLastPivot [x | x <- xs, x >= p]")},
        {new Step("Extended tree type", "Some trees have a value with no children, some have branches, and some are completely empty. A data type can describe all three possibilities.", "data Tree a = Empty\n  | Leaf a\n  | Node (Tree a) a (Tree a)", "Empty holds nothing. Leaf holds one value. Node holds a value and two smaller trees of the same kind.", "Define BaumExt a with Leer, BlattExt and KnotenExt.", new String[]{"data BaumExt a = Leer | BlattExt a | KnotenExt (BaumExt a) a (BaumExt a) deriving (Show)", "data BaumExt a = BlattExt a | KnotenExt (BaumExt a) a (BaumExt a)"}, 0, "Define BaumExt a with Leer, BlattExt and KnotenExt.", "___", "data BaumExt a = Leer | BlattExt a | KnotenExt (BaumExt a) a (BaumExt a) deriving (Show)", "data BaumExt a = BlattExt a | KnotenExt (BaumExt a) a (BaumExt a)")},
        {new Step("Insert into BST", "A search tree lets you decide where a new value goes by comparing it with the current value. The task sends smaller or equal values left and larger ones right.", "Insert 3 into leaf 5:\n  5\n /\n3", "An empty tree becomes a leaf. A leaf may become a node with a new branch. Continue down the appropriate branch if the tree already has children.", "Implement insertBST; <= goes left, > goes right. Handle empty, leaf and node.", new String[]{"insertBST x Leer = Leer\ninsertBST x (BlattExt y) = BlattExt x", "insertBST x Leer = BlattExt x\ninsertBST x (BlattExt y)\n  | x <= y = KnotenExt (BlattExt x) y Leer\n  | otherwise = KnotenExt Leer y (BlattExt x)\ninsertBST x (KnotenExt l y r)\n  | x <= y = KnotenExt (insertBST x l) y r\n  | otherwise = KnotenExt l y (insertBST x r)"}, 1, "Implement insertBST; <= goes left, > goes right. Handle empty, leaf and node.", "___", "insertBST x Leer = BlattExt x\ninsertBST x (BlattExt y)\n  | x <= y = KnotenExt (BlattExt x) y Leer\n  | otherwise = KnotenExt Leer y (BlattExt x)\ninsertBST x (KnotenExt l y r)\n  | x <= y = KnotenExt (insertBST x l) y r\n  | otherwise = KnotenExt l y (insertBST x r)", "insertBST x Leer = Leer\ninsertBST x (BlattExt y) = BlattExt x")},
        {new Step("Traverse extended tree", "An inorder traversal visits the left branch, the current value and then the right branch. Leaves and empty trees have their own simple rules.", "Empty → []\nLeaf 4 → [4]\nNode with left 2, root 5, right 7 → [2,5,7]", "An empty tree gives no values. A leaf gives one value. Join the results from a node in the correct order.", "Implement inOrder :: BaumExt a -> [a].", new String[]{"inOrder Leer = []\ninOrder (BlattExt x) = [x]\ninOrder (KnotenExt l x r) = inOrder l ++ [x] ++ inOrder r", "inOrder (KnotenExt l x r) = [x] ++ inOrder l ++ inOrder r"}, 0, "Implement inOrder :: BaumExt a -> [a].", "___", "inOrder Leer = []\ninOrder (BlattExt x) = [x]\ninOrder (KnotenExt l x r) = inOrder l ++ [x] ++ inOrder r", "inOrder (KnotenExt l x r) = [x] ++ inOrder l ++ inOrder r")},
        {new Step("treeSort", "Tree sort first puts all the values into a search tree. Then it reads that tree from left to right in sorted order.", "Input: [3,1,2,1]\nBuild a search tree\nInorder: [1,1,2,3]", "Start with an empty tree and repeatedly insert each item. The traversal gives the sorted list, and duplicate values are not lost.", "Build a BST with foldr and insertBST; then traverse it.", new String[]{"treeSort = inOrder . foldr insertBST (BlattExt 0)", "treeSort = inOrder . foldr insertBST Leer"}, 1, "Build a BST with foldr and insertBST; then traverse it.", "___", "treeSort = inOrder . foldr insertBST Leer", "treeSort = inOrder . foldr insertBST (BlattExt 0)")}
    });
    private static final String[] SOURCES = {"module LibraryTitle where\n\nimport Medium\ntitel :: Medium -> String\ntitel (Buch _ t _) = t\ntitel (Film _ t _) = t\n",
        "module LibraryLength where\n\nimport Medium\nistLang :: Medium -> Bool\nistLang (Buch _ t _) = length t > 20\nistLang (Film _ _ m) = m > 120\n",
        "module LibraryFilter where\n\nimport Medium\nimport LibraryLength\nfilterLang :: [Medium] -> [Medium]\nfilterLang [] = []\nfilterLang (m:ms)\n  | istLang m = m : filterLang ms\n  | otherwise = filterLang ms\n",
        "1.1a.1: Write the set of possible dice outcomes.\n\n{1,2,3,4,5,6}\n\nA standard die has six distinct outcomes, numbered 1 to 6.\n",
        "1.1a.2: Express all square numbers in set notation.\n\n{n² | n ∈ ℤ}\n\nSquaring an integer gives a nonnegative square; allowing integer n includes 0.\n",
        "1.1a.3: Express all integer pairs that differ by exactly 3.\n\n{(x,y) ∈ ℤ² | |x-y| = 3}\n\nAbsolute difference includes both possible directions.\n",
        "1.1b.1: Is x ≤ y transitive? Justify.\n\nYes: x ≤ y and y ≤ z imply x ≤ z.\n\nTransitivity is about chaining two related pairs, not symmetry.\n",
        "1.1b.2: Is x ≠ y transitive? Give a counterexample.\n\nNo: 1 ≠ 2 and 2 ≠ 1, but 1 = 1.\n\nThe first and third elements can coincide.\n",
        "1.1b.3: Is x divisible by y transitive?\n\nYes: x = ky and y = lz imply x = klz.\n\nOn the relation's domain with defined divisibility, multiplication of integer quotients proves transitivity.\n",
        "1.2.1: Express f(x) = x + 2 as a lambda.\n\n\\x -> x + 2\n\nA lambda binds its argument before ->.\n",
        "1.2.2: Express f(y) = y + x²; x is free.\n\n\\y -> y + x^2\n\nBind y only; x remains free.\n",
        "1.2.3: Express f(x,y) = y + 3x.\n\n\\x y -> y + 3*x\n\nMultiple parameters are curried in Haskell.\n",
        "1.2.4: Express f(x,y,z) = (x+y)(z-x).\n\n\\x y z -> (x+y)*(z-x)\n\nKeep the original order of subtraction.\n",
        "1.3.1: Reduce (λx → x+3) 5.\n\n(λx → x+3) 5 → 5+3 → 8\n\nBeta reduction substitutes the argument for the bound parameter.\n",
        "1.3.2: Reduce (λx → x²) 3.\n\n(λx → x²) 3 → 3² → 9\n\nThe exponent is 2.\n",
        "1.3.3: Reduce (λy → (λx → x²+y) 3) 5.\n\n(λy → (λx → x²+y) 3) 5 → (λx → x²+5) 3 → 3²+5 → 14\n\nFirst substitute y=5; then x=3.\n",
        "1.3.4: Reduce (λy → (λx → x+y)) x without capturing free x.\n\n(λy → (λz → z+y)) x → λz → z+x\n\nAlpha-rename the inner bound variable before substituting the free argument x.\n",
        "module AddOne where\n\naddOne :: Int -> Int\naddOne x = x + 1\n",
        "1.4a.2: Give the type of a function taking a list of integers and returning their sum.\n\nsumList :: [Int] -> Int\n\nThe brackets indicate a list; the result is one integer.\n",
        "module FirstElement where\n\nfirstElement :: [a] -> a\nfirstElement (x:_) = x\n",
        "1.4a.4: Give a suitable type for doubling every element of a numeric list.\n\ndoubleAll :: Num a => [a] -> [a]\n\nNum is needed for multiplication; all elements and the result list share type a.\n",
        "module MakePair where\n\nmakePair :: a -> b -> (a,b)\nmakePair x y = (x,y)\n",
        "module PointIf where\n\nclassifyPoint :: (Int,Int) -> String\nclassifyPoint (x,y) = if x == 0 && y == 0 then \"Ursprung\" else if y == 0 then \"x-Achse\" else if x == 0 then \"y-Achse\" else \"Sonstiges\"\n",
        "module PointPatterns where\n\nclassifyPoint :: (Int,Int) -> String\nclassifyPoint (0,0) = \"Ursprung\"\nclassifyPoint (_,0) = \"x-Achse\"\nclassifyPoint (0,_) = \"y-Achse\"\nclassifyPoint _ = \"Sonstiges\"\n",
        "module PointGuards where\n\nclassifyPoint :: (Int,Int) -> String\nclassifyPoint (x,y)\n  | x == 0 && y == 0 = \"Ursprung\"\n  | y == 0 = \"x-Achse\"\n  | x == 0 = \"y-Achse\"\n  | otherwise = \"Sonstiges\"\n",
        "1.6: What are XOR outputs for TT, TF, FT, FF?\n\nFalse, True, True, False\n\nExclusive OR is true exactly when the inputs differ.\n",
        "module BooleanXor where\n\nxor :: Bool -> Bool -> Bool\nxor True False = True\nxor False True = True\nxor _ _ = False\n",
        "2.1: Apply (λn → n*f(n-1)) 5 once.\n\n5*f(4)\n\nSubstitute 5 for n and evaluate 5-1.\n",
        "2.1: Replace f(4) with the lambda and apply it.\n\n5*((λn → n*f(n-1)) 4) → 5*(4*f(3))\n\nThe recursive argument decreases by one.\n",
        "2.1: Replace f(3) with the lambda and apply it.\n\n5*(4*((λn → n*f(n-1)) 3)) → 5*(4*(3*f(2)))\n\nThis is the third application; the sheet asks for three, not full evaluation.\n",
        "module RemoveElem where\n\nremoveElem :: Eq a => a -> [a] -> [a]\nremoveElem _ [] = []\nremoveElem a (x:xs)\n  | a == x = removeElem a xs\n  | otherwise = x : removeElem a xs\n",
        "module CountEqual where\n\ncountEqual :: Eq a => [a] -> [a] -> Int\ncountEqual [] _ = 0\ncountEqual _ [] = 0\ncountEqual (x:xs) (y:ys) = (if x == y then 1 else 0) + countEqual xs ys\n",
        "2.3: Evaluate the supplied filter even [1,2,3,4,5,6], which has no [] equation.\n\nfilter even [2,3,4,5,6] → 2:filter even [3,4,5,6] → 2:filter even [4,5,6] → 2:4:filter even [5,6] → 2:4:filter even [6] → 2:4:6:filter even [] → error\n\nThe initial odd 1 is skipped. When the recursion demands the empty tail, no pattern matches; laziness may expose the prefix first.\n",
        "module TotalFilter where\n\nimport Prelude hiding (filter)\nfilter :: (a -> Bool) -> [a] -> [a]\nfilter _ [] = []\nfilter p (x:xs)\n  | p x = x : filter p xs\n  | otherwise = filter p xs\n",
        "module RecursiveSum where\n\nsumme :: [Int] -> Int\nsumme [] = 0\nsumme (x:xs) = x + summe xs\n",
        "module RecursivePositive where\n\nallPositive :: [Int] -> Bool\nallPositive [] = True\nallPositive (x:xs) = x > 0 && allPositive xs\n",
        "module FoldSum where\n\nsumme :: [Int] -> Int\nsumme = foldr (+) 0\n",
        "module FoldPositive where\n\nallPositive :: [Int] -> Bool\nallPositive = foldr (\\x acc -> x > 0 && acc) True\n",
        "2.4.3: Evaluate foldr (+) 0 [1,2,3] and foldl (+) 0 [1,2,3]; explain equality and give a counterexample.\n\nfoldr: 1+(2+(3+0))=6; foldl: ((0+1)+2)+3=6. Addition is associative with identity 0. Subtraction: foldr (-) 0 [1,2,3]=2; foldl (-) 0 [1,2,3]=-6.\n\nRight and left folds associate differently; subtraction is not associative.\n",
        "module FoldFilter where\n\nffilter :: (a -> Bool) -> [a] -> [a]\nffilter p = foldr (\\x acc -> if p x then x:acc else acc) []\n",
        "module SearchTree where\n\ndata Baum a = Leer | Knoten (Baum a) a (Baum a) deriving (Show)\nbaum :: Baum Int\nbaum = Knoten (Knoten (Knoten Leer 1 Leer) 2 (Knoten Leer 3 Leer)) 4 (Knoten Leer 7 Leer)\n",
        "3.2.2: Give preorder, inorder, postorder and decide whether this tree is a BST.\n\nPre: [4,2,1,3,7]; In: [1,2,3,4,7]; Post: [1,3,2,7,4]. Yes: each left subtree is smaller and right subtree larger.\n\nPre visits root first; in visits left/root/right; post visits root last.\n",
        "module TreeInOrder where\n\nimport SearchTree\nlisteInOrder :: Baum a -> [a]\nlisteInOrder Leer = []\nlisteInOrder (Knoten l x r) = listeInOrder l ++ [x] ++ listeInOrder r\n",
        "module StrictOrder where\n\nistSortiert :: Ord a => [a] -> Bool\nistSortiert [] = True\nistSortiert [_] = True\nistSortiert (x:y:xs) = x < y && istSortiert (y:xs)\n",
        "module CheckBST where\n\nimport SearchTree\nimport TreeInOrder\nimport StrictOrder\nistBST :: Ord a => Baum a -> Bool\nistBST = istSortiert . listeInOrder\n",
        "3.3.1: Evaluate [x^2 | x <- [1..5]].\n\n[1,4,9,16,25]\n\nSquare each value in generator order.\n",
        "3.3.1: Evaluate [x*y | x <- [1..3], y <- [1..2]].\n\n[1,2,2,4,3,6]\n\nFor each x, iterate through both y values.\n",
        "3.3.2: Evaluate the product list when the generator order is reversed and explain.\n\n[1,2,3,2,4,6]; y is now the outer loop, so the order changes.\n\nGenerator order defines nested iteration order, even when the multiset is identical.\n",
        "3.3.3: Produce numbers 1 to 30 divisible by 3 using a comprehension.\n\n[x | x <- [1..30], x `mod` 3 == 0]\n\nKeep values with remainder zero.\n",
        "3.3.4: Generate [(1,1),(1,2),(1,3),(2,2),(2,3),(3,3)].\n\n[(x,y) | x <- [1..3], y <- [x..3]]\n\nThe inner generator starts at x so y >= x.\n",
        "module DoubleAll where\n\ndoubleAll :: [Int] -> [Int]\ndoubleAll xs = [2*x | x <- xs]\n",
        "module OddSquares where\n\noddSquares :: [Int]\noddSquares = [x^2 | x <- [1..31], odd x]\n",
        "module DivisibleByThree where\n\nmultiplesOfThree :: Int -> [Int]\nmultiplesOfThree n = [d | d <- [1..n], n `mod` d == 0, d `mod` 3 == 0]\n",
        "module IncreasingPairs where\n\npairsIncreasing :: Int -> [(Int,Int)]\npairsIncreasing n = [(x,y) | x <- [1..n], y <- [x+1..n]]\n",
        "module Positions where\n\nposition :: Eq a => a -> [a] -> [Int]\nposition a xs = [i | (i,x) <- zip [0..] xs, x == a]\n",
        "4.1a: Extend the lecture solver without changing its helpers. Define solutionsAll :: [Int] -> Int -> [Expr]. Assume the lecture provides exprs and eval.\n\nsolutionsAll ns target = [e | ns' <- permutations ns, e <- exprs ns', eval e == [target]]\n\nUse full permutations, not choices of subsets. Import Data.List (permutations); if the lecture uses perms rather than permutations, use that existing helper. The exact lecture implementation was not supplied. This is a compatible extension for the exprs/eval interface.\n",
        "4.1b: Extend Op and its Show instance, keeping the previous constructors and their symbols.\n\ndata Op = Add | Sub | Mul | Div | Pow\n-- in instance Show Op:\nshow Pow = \"^\"\n\nAdd the constructor without removing existing operations. Show must render the caret symbol.\n",
        "4.1b: Add the Pow case to valid with base >1 and exponent in [2,4].\n\nvalid Pow x y = x > 1 && y >= 2 && y <= 4\n\nBoth bounds on the exponent are inclusive, while the base must strictly exceed 1.\n",
        "4.1b: Extend apply and combine so exponentiation is evaluated and generated.\n\napply Pow x y = x ^ y\n-- extend the operation list used by combine:\nops = [Add, Sub, Mul, Div, Pow]\n\nRetain the original combine logic, extend its operation enumeration, and keep the original validity checks. If combine is written as separate cases, add the corresponding Pow case.\n",
        "4.1: Evaluate eval (App Pow (Val 2) (Val 3)), solutions [2,3] 8, solutionsAll [2,3] 2 and solutionsAll [2,3] 5 under the stated examples.\n\n[8]; [(2^3)]; []; [(2+3),(3+2)]\n\nPower is exponentiation and solutionsAll must use both numbers. The sheet expects both addition orders; do not prune these as commutative duplicates.\n",
        "4.2a: Insert [5,2,4,1,3] left to right into an empty sorted list.\n\n[5] → [2,5] → [2,4,5] → [1,2,4,5] → [1,2,3,4,5]\n\nInsert every next element into its sorted position.\n",
        "4.2b: Sort [4,1,6,2,5,3], always choosing the first pivot. Record all nonempty partitions.\n\n4: [1,2,3] | [6,5]; 1: [] | [2,3]; 2: [] | [3]; 3: [] | []; 6: [5] | []; 5: [] | []; result [1,2,3,4,5,6]\n\nPartition into values < pivot on the left and >= pivot on the right, recursively. Singleton partitions need no further sorting.\n",
        "4.2c: Compare ascending, descending and mixed lists for left-to-right insertion sort and first-pivot quicksort.\n\nAscending: fewest shifts (0 inversions); descending: most shifts (10 inversions); mixed: intermediate. First-pivot quicksort on ascending/descending lists makes partitions of sizes 0 and n-1, yielding quadratic work.\n\nFor array-style insertion, inversions count shifts. A Haskell implementation scanning the sorted prefix from its head may have opposite comparison costs; the sortedness and first-pivot quicksort degeneration are unchanged.\n",
        "module InsertDesc where\n\ninsertDesc :: Ord a => a -> [a] -> [a]\ninsertDesc x [] = [x]\ninsertDesc x (y:ys)\n  | x >= y = x:y:ys\n  | otherwise = y:insertDesc x ys\n",
        "module InsertionDesc where\n\nimport InsertDesc\ninsertionSortDesc :: Ord a => [a] -> [a]\ninsertionSortDesc = foldr insertDesc []\n",
        "module QuickSortLast where\n\nquickSortLastPivot :: Ord a => [a] -> [a]\nquickSortLastPivot [] = []\nquickSortLastPivot xs = quickSortLastPivot [x | x <- init xs, x < p] ++ [p] ++ quickSortLastPivot [x | x <- init xs, x >= p]\n  where p = last xs\n",
        "module ExtendedTree where\n\ndata BaumExt a = Leer | BlattExt a | KnotenExt (BaumExt a) a (BaumExt a) deriving (Show)\n",
        "module TreeInsert where\n\nimport ExtendedTree\ninsertBST :: Ord a => a -> BaumExt a -> BaumExt a\ninsertBST x Leer = BlattExt x\ninsertBST x (BlattExt y)\n  | x <= y = KnotenExt (BlattExt x) y Leer\n  | otherwise = KnotenExt Leer y (BlattExt x)\ninsertBST x (KnotenExt l y r)\n  | x <= y = KnotenExt (insertBST x l) y r\n  | otherwise = KnotenExt l y (insertBST x r)\n",
        "module ExtendedInOrder where\n\nimport ExtendedTree\ninOrder :: BaumExt a -> [a]\ninOrder Leer = []\ninOrder (BlattExt x) = [x]\ninOrder (KnotenExt l x r) = inOrder l ++ [x] ++ inOrder r\n",
        "module TreeSort where\n\nimport ExtendedTree\nimport TreeInsert\nimport ExtendedInOrder\ntreeSort :: Ord a => [a] -> [a]\ntreeSort = inOrder . foldr insertBST Leer\n"};
    static final String[] TITLES = join(BASE_TITLES, PrerequisiteLessons.titles());
    static final String[] FILES = join(BASE_FILES, PrerequisiteLessons.files());
    static final Step[][] STEPS = join(BASE_STEPS, PrerequisiteLessons.steps());

    private static <T> T[] join(T[] old, T[] extra) {
        T[] out = java.util.Arrays.copyOf(old, old.length + extra.length);
        System.arraycopy(extra, 0, out, old.length, extra.length);
        return out;
    }
    static int projectOf(int feature) {
        for (int i=0; i<PROJECTS.length; i++) for (int f:PROJECTS[i].features) if (f==feature) return i;
        throw new IllegalArgumentException("Unknown feature");
    }
    static String source(int index) {
        if (index >= BASE_TITLES.length) return PrerequisiteLessons.source(index-BASE_TITLES.length);
        if (index >= 2) return SOURCES[index-2];
        if (index == 0) return "module BookId where\n\ntype BookId = Int\n";
        return "module Medium where\n\ntype BookId = Int\n\n"
            + "data Medium = Buch BookId String String | Film Int String Int deriving (Show)\n";
    }

    private Exercises() {}
}
