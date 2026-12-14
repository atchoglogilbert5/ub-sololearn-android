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
                return "squares :: [Int]\nsquares = [x^2 | x <- [1..5]]\n-- [1,4,9,16,25]";
            case "Products":
                return "products :: [Int]\nproducts = [x*y | x <- [1..3], y <- [1..2]]\n-- [1,2,2,4,3,6]";
            case "Swap generators":
                return "products :: [Int]\nproducts = [x*y | y <- [1..2], x <- [1..3]]\n-- [1,2,3,2,4,6]";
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

    static String syntax(String code,String notes) {
        if (!code.contains("::")) return notes;
        String extra="";
        if (!notes.contains("::")) extra+=":: — Declares the type of the function or value.\n";
        if (code.contains("->") && !notes.contains("type arrow") && !notes.contains("argument/result types"))
            extra+="Type signature -> — Separates input types from the result type.\n";
        return extra+notes;
    }
}
