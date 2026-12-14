# Active revision builds

Only the original 72 Learn features are required. The extra prerequisite projects are not in the active learning path. Existing feature IDs, progress keys and former practice repositories are retained. The corrected builds have separate IDs, so existing code is not overwritten or incorrectly marked complete. Each is a pure Haskell module; its module declaration is fixed scaffolding, not an assessed concept. No IO, Maybe, map, test-helper imports or unseen expression-tree generator is required. The Countdown-inspired project is intentionally a two-input puzzle rather than a reconstruction of unavailable lecture helpers. All references below are zero-based original Exercises feature indices.

## Functional Programming Lab

1. Complete the six possible die outcomes. — Learn 5, 20
2. Return the square of the supplied integer. — Learn 6, 16, 19
3. For these two numbers, return their nonnegative difference. — Learn 7, 24, 26
4. Check that the two numbers differ by exactly three. — Learn 7, 24
5. The comparisons 2 <= 4 and 4 <= 9 hold. Choose their transitive conclusion. — Learn 8, 24
6. 1 differs from 2 and 2 differs from 1. Does 1 differ from itself? — Learn 9, 27
7. 20 = 2*10 and 10 = 5*2. Write 20 as a multiple of 2. — Learn 10, 14
8. Write a lambda that adds two to its input. — Learn 11, 19
9. Return a function that adds the square of the outer x to y. — Learn 12, 16, 17
10. Complete the lambda for f(x,y) = y + 3*x. — Learn 13
11. Complete f(x,y,z) = (x+y)*(z-x). — Learn 14
12. Return a lambda that adds outer x to the new input z. — Learn 17, 18
13. Add one to the number n. — Learn 19
14. Return a pair with the first input first and the second input second. — Learn 23
15. For a nonempty list, return its first item. — Learn 21
16. Classify the point that is neither the origin nor on an axis. — Learn 24, 25, 26
17. XOR returns False when its two inputs match. — Learn 27, 28
18. Evaluate the formula on inputs 2 and 5, and put the correct expected result in the pair. — Learn 15, 16, 17, 19
19. Is the distance condition True for the pair (7,4)? — Learn 7, 24, 27, 28
20. Use the recursive factorial rule for positive n. — Learn 29, 30, 31, 26
21. Remove every occurrence of the specified value, continuing on the remaining list. — Learn 32
22. After comparing the first two items, compare both remaining lists. — Learn 33
23. Return an empty list in the empty-input case. — Learn 34, 35, 41
24. The sum of an empty list is zero. — Learn 36
25. Both the current value and all remaining values must be positive. — Learn 37
26. Use the starting value for addition in the right fold. — Learn 38
27. An empty list cannot contain a nonpositive number. Choose the starting value. — Learn 39
28. Keep x in the folded result if p x is True. — Learn 41
29. Clean a list by removing the marker 99, then retaining positive values. — Learn 32, 35, 41, 11, 26
30. Return the sum of the cleaned list, rather than the uncleaned list. — Learn 36, 38
31. Check that all cleaned values are positive. — Learn 37, 39
32. Contrast right-associated subtraction with left-associated subtraction. — Learn 40, 23
33. Compare the cleaned readings with the reference readings. — Learn 33, 32
34. Choose the expected result of factorial 5. — Learn 29, 30, 31, 23
35. Predict the cleaned readings after removing 99 and nonpositive values. — Learn 32, 35, 36, 23
36. Predict the total of the cleaned readings. — Learn 36, 38, 23
37. Predict the pair of subtraction-fold results for [1,2,3]. — Learn 40, 23
38. Make BookId an alias for Int. — Learn 0
39. Declare books and films, with display support as taught. — Learn 1
40. Extract the title stored in the Film constructor. — Learn 2
41. A film is long if it lasts strictly more than 120 minutes. — Learn 3
42. When the first item is not long, continue with the remaining media. — Learn 4
43. Return the titles of the supplied media, using a comprehension. — Learn 2, 48, 52
44. Get the titles of only the long media; the filter runs first. — Learn 4, 46, 2
45. Keep media that satisfy the long-media predicate. — Learn 3, 50
46. Construct a tree with root 4, smaller left subtree and larger right subtree. — Learn 42
47. Place the current node between the left and right traversal results. — Learn 44
48. Require strictly increasing adjacent values, rejecting duplicates. — Learn 45
49. First traverse the tree, then check whether the resulting list is strictly increasing. — Learn 46
50. Double the IDs in the ordered catalogue index. — Learn 44, 46, 52
51. Generate odd squares with at most three digits. — Learn 53
52. Keep positive divisors of n that are also divisible by three. — Learn 54
53. Make every ID pair strictly increasing. — Learn 55
54. Start indexing the title list at zero. — Learn 56
55. Find every zero-based occurrence of the requested title. — Learn 2, 56, 46
56. Set the short film's duration to exactly the boundary, 120 minutes. — Learn 1, 3
57. Predict the titles of the two long media in sample. — Learn 2, 3, 4, 23
58. Predict the inorder traversal of the catalogue's three IDs. — Learn 43, 44, 23
59. The catalogue index has smaller IDs on the left and larger IDs on the right. Predict istBST. — Learn 45, 46, 23
60. Predict the zero-based position of Journey in sample. — Learn 56, 23
61. Add the power constructor to the operations used in this two-number puzzle. — Learn 58
62. Display Pow using the power symbol. — Learn 58
63. Allow exponent four as well as two and three. — Learn 59
64. Calculate the power of x with exponent y. — Learn 60
65. Include power among the available operations. — Learn 60
66. Try the two orders of the two numbers. Keep only valid operations. — Learn 57, 60, 48, 55, 59
67. Keep only valid operations whose result equals the requested target. — Learn 57, 50, 59, 60
68. Continue inserting x into the remaining list when x belongs after y. — Learn 65
69. Use an empty list as the initial result of insertion sort. — Learn 66
70. Use the final item as the pivot, not the first. — Learn 67
71. Allow empty trees as well as leaves and nodes. — Learn 68
72. Send equal and smaller values to the left branch, keeping duplicates. — Learn 69
73. A leaf contributes a list containing its one value. — Learn 70
74. Start the fold with the empty tree. — Learn 71
75. Sort all matching results in descending order. — Learn 57, 60, 66
76. Predict two raised to the third power. — Learn 59, 60, 23
77. Both inputs 2 and 3 must be used. Choose the expected results reaching target 2. — Learn 57, 61, 23
78. Both input orders give addition result 5. Choose the list of matching results. — Learn 57, 61, 23
79. Predict insertion sort of [3,1,5,2,4] in descending order. — Learn 66, 23
80. Predict last-pivot quicksort of [4,2,5,1,3] in ascending order. — Learn 67, 23
81. Predict tree sort of [4,2,5,1,3,2], preserving both copies of 2. — Learn 71, 23
82. Remove the sentinel and nonpositive numbers, then sort the cleaned values in descending order. — Learn 32, 35, 38, 66
83. Double every ordered index value, using the earlier comprehension and tree sort. — Learn 52, 71
84. Find Journey among long media titles, after filtering out short media. — Learn 2, 4, 56, 23
85. Summarise readings with the original total and the cleaned total. — Learn 32, 35, 36, 38, 23
86. Sort all valid two-number puzzle results in ascending order. — Learn 57, 59, 60, 67
87. Sort every matching result with tree sort, retaining duplicates. — Learn 57, 60, 71
88. Predict Journey's position among the long titles, not all media. — Learn 3, 4, 46, 56, 23
89. Predict the descending sorted positive readings after removing 99. — Learn 32, 35, 66, 23
90. Predict the sorted doubled values, retaining repeated inputs. — Learn 52, 71, 23
91. Predict the original total and the cleaned total for [1,-2,99,4]. — Learn 36, 38, 23
92. Predict the two matching addition results, retaining both copies. — Learn 57, 60, 71, 23

## Number & Logic Workshop

1. Complete the six possible die outcomes. — Learn 5, 20
2. Return the square of the supplied integer. — Learn 6, 16, 19
3. For these two numbers, return their nonnegative difference. — Learn 7, 24, 26
4. Check that the two numbers differ by exactly three. — Learn 7, 24
5. The comparisons 2 <= 4 and 4 <= 9 hold. Choose their transitive conclusion. — Learn 8, 24
6. 1 differs from 2 and 2 differs from 1. Does 1 differ from itself? — Learn 9, 27
7. 20 = 2*10 and 10 = 5*2. Write 20 as a multiple of 2. — Learn 10, 14
8. Write a lambda that adds two to its input. — Learn 11, 19
9. Return a function that adds the square of the outer x to y. — Learn 12, 16, 17
10. Complete the lambda for f(x,y) = y + 3*x. — Learn 13
11. Complete f(x,y,z) = (x+y)*(z-x). — Learn 14
12. Return a lambda that adds outer x to the new input z. — Learn 17, 18
13. Add one to the number n. — Learn 19
14. Return a pair with the first input first and the second input second. — Learn 23
15. For a nonempty list, return its first item. — Learn 21
16. Classify the point that is neither the origin nor on an axis. — Learn 24, 25, 26
17. XOR returns False when its two inputs match. — Learn 27, 28
18. Evaluate the formula on inputs 2 and 5, and put the correct expected result in the pair. — Learn 15, 16, 17, 19
19. Is the distance condition True for the pair (7,4)? — Learn 7, 24, 27, 28

## Data Cleaning Pipeline

1. Use the recursive factorial rule for positive n. — Learn 29, 30, 31, 26
2. Remove every occurrence of the specified value, continuing on the remaining list. — Learn 32
3. After comparing the first two items, compare both remaining lists. — Learn 33
4. Return an empty list in the empty-input case. — Learn 34, 35, 41
5. The sum of an empty list is zero. — Learn 36
6. Both the current value and all remaining values must be positive. — Learn 37
7. Use the starting value for addition in the right fold. — Learn 38
8. An empty list cannot contain a nonpositive number. Choose the starting value. — Learn 39
9. Keep x in the folded result if p x is True. — Learn 41
10. Clean a list by removing the marker 99, then retaining positive values. — Learn 32, 35, 41, 11, 26
11. Return the sum of the cleaned list, rather than the uncleaned list. — Learn 36, 38
12. Check that all cleaned values are positive. — Learn 37, 39
13. Contrast right-associated subtraction with left-associated subtraction. — Learn 40, 23
14. Compare the cleaned readings with the reference readings. — Learn 33, 32
15. Choose the expected result of factorial 5. — Learn 29, 30, 31, 23
16. Predict the cleaned readings after removing 99 and nonpositive values. — Learn 32, 35, 36, 23
17. Predict the total of the cleaned readings. — Learn 36, 38, 23
18. Predict the pair of subtraction-fold results for [1,2,3]. — Learn 40, 23

## Smart Media Catalogue

1. Make BookId an alias for Int. — Learn 0
2. Declare books and films, with display support as taught. — Learn 1
3. Extract the title stored in the Film constructor. — Learn 2
4. A film is long if it lasts strictly more than 120 minutes. — Learn 3
5. When the first item is not long, continue with the remaining media. — Learn 4
6. Return the titles of the supplied media, using a comprehension. — Learn 2, 48, 52
7. Get the titles of only the long media; the filter runs first. — Learn 4, 46, 2
8. Keep media that satisfy the long-media predicate. — Learn 3, 50
9. Construct a tree with root 4, smaller left subtree and larger right subtree. — Learn 42
10. Place the current node between the left and right traversal results. — Learn 44
11. Require strictly increasing adjacent values, rejecting duplicates. — Learn 45
12. First traverse the tree, then check whether the resulting list is strictly increasing. — Learn 46
13. Double the IDs in the ordered catalogue index. — Learn 44, 46, 52
14. Generate odd squares with at most three digits. — Learn 53
15. Keep positive divisors of n that are also divisible by three. — Learn 54
16. Make every ID pair strictly increasing. — Learn 55
17. Start indexing the title list at zero. — Learn 56
18. Find every zero-based occurrence of the requested title. — Learn 2, 56, 46
19. Set the short film's duration to exactly the boundary, 120 minutes. — Learn 1, 3
20. Predict the titles of the two long media in sample. — Learn 2, 3, 4, 23
21. Predict the inorder traversal of the catalogue's three IDs. — Learn 43, 44, 23
22. The catalogue index has smaller IDs on the left and larger IDs on the right. Predict istBST. — Learn 45, 46, 23
23. Predict the zero-based position of Journey in sample. — Learn 56, 23

## Puzzle Solver & Ranking Engine

1. Add the power constructor to the operations used in this two-number puzzle. — Learn 58
2. Display Pow using the power symbol. — Learn 58
3. Allow exponent four as well as two and three. — Learn 59
4. Calculate the power of x with exponent y. — Learn 60
5. Include power among the available operations. — Learn 60
6. Try the two orders of the two numbers. Keep only valid operations. — Learn 57, 60, 48, 55, 59
7. Keep only valid operations whose result equals the requested target. — Learn 57, 50, 59, 60
8. Continue inserting x into the remaining list when x belongs after y. — Learn 65
9. Use an empty list as the initial result of insertion sort. — Learn 66
10. Use the final item as the pivot, not the first. — Learn 67
11. Allow empty trees as well as leaves and nodes. — Learn 68
12. Send equal and smaller values to the left branch, keeping duplicates. — Learn 69
13. A leaf contributes a list containing its one value. — Learn 70
14. Start the fold with the empty tree. — Learn 71
15. Sort all matching results in descending order. — Learn 57, 60, 66
16. Predict two raised to the third power. — Learn 59, 60, 23
17. Both inputs 2 and 3 must be used. Choose the expected results reaching target 2. — Learn 57, 61, 23
18. Both input orders give addition result 5. Choose the list of matching results. — Learn 57, 61, 23
19. Predict insertion sort of [3,1,5,2,4] in descending order. — Learn 66, 23
20. Predict last-pivot quicksort of [4,2,5,1,3] in ascending order. — Learn 67, 23
21. Predict tree sort of [4,2,5,1,3,2], preserving both copies of 2. — Learn 71, 23
