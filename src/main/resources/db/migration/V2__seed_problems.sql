-- ============================================================
--  CodeClash  –  V2  Seed 12 DSA problems
-- ============================================================

INSERT INTO problems (title, difficulty, statement_markdown, constraints, starter_code_java, hidden_judge_notes) VALUES

-- 1. Two Sum
('Two Sum', 'EASY',
$$Given an array of integers `nums` and an integer `target`, return **indices** of the two numbers such that they add up to `target`.

You may assume that each input would have **exactly one solution**, and you may not use the same element twice.

You can return the answer in any order.

**Example 1:**
```
Input: nums = [2,7,11,15], target = 9
Output: [0,1]
```

**Example 2:**
```
Input: nums = [3,2,4], target = 6
Output: [1,2]
```$$,
'2 ≤ nums.length ≤ 10⁴; -10⁹ ≤ nums[i] ≤ 10⁹; -10⁹ ≤ target ≤ 10⁹; exactly one valid answer exists',
$$import java.util.*;
class Solution {
    public int[] twoSum(int[] nums, int target) {
        // your code here
    }
}$$,
'Award full correctness if solution uses a HashMap for O(n) time. Deduct points for O(n²) brute force but still award partial correctness if logic is right. Check edge cases: negative numbers, target split across negative and positive. Quality: check for clean variable names, no unnecessary allocations.'),

-- 2. Valid Parentheses
('Valid Parentheses', 'EASY',
$$Given a string `s` containing just the characters `(`, `)`, `{`, `}`, `[` and `]`, determine if the input string is valid.

An input string is valid if:
- Open brackets must be closed by the same type of brackets.
- Open brackets must be closed in the correct order.
- Every close bracket has a corresponding open bracket of the same type.

**Example 1:** Input: `"()"` → Output: `true`
**Example 2:** Input: `"()[]{}"` → Output: `true`
**Example 3:** Input: `"(]"` → Output: `false`$$,
'1 ≤ s.length ≤ 10⁴; s consists of parentheses only',
$$class Solution {
    public boolean isValid(String s) {
        // your code here
    }
}$$,
'Correct solution uses a Stack. Award full correctness for stack-based O(n) solution. Verify edge cases: empty string (true), single char (false), nested mixed. Deduct for not handling empty stack pop gracefully. Quality: clean and readable stack usage.'),

-- 3. Merge Intervals
('Merge Intervals', 'MEDIUM',
$$Given an array of `intervals` where `intervals[i] = [starti, endi]`, merge all overlapping intervals, and return an array of the non-overlapping intervals that cover all the intervals in the input.

**Example 1:**
```
Input: intervals = [[1,3],[2,6],[8,10],[15,18]]
Output: [[1,6],[8,10],[15,18]]
```

**Example 2:**
```
Input: intervals = [[1,4],[4,5]]
Output: [[1,5]]
```$$,
'1 ≤ intervals.length ≤ 10⁴; intervals[i].length == 2; 0 ≤ starti ≤ endi ≤ 10⁴',
$$import java.util.*;
class Solution {
    public int[][] merge(int[][] intervals) {
        // your code here
    }
}$$,
'Must sort by start time first. Correct merging logic checks if current start ≤ prev end. Award full correctness for O(n log n) sorted approach. Deduct for wrong merge condition or not handling single-interval input. Quality: avoid unnecessary copies, clean list-to-array conversion.'),

-- 4. LRU Cache
('LRU Cache', 'MEDIUM',
$$Design a data structure that follows the constraints of a **Least Recently Used (LRU) cache**.

Implement the `LRUCache` class:
- `LRUCache(int capacity)` Initialize the LRU cache with **positive** size `capacity`.
- `int get(int key)` Return the value of the `key` if it exists, otherwise return `-1`.
- `void put(int key, int value)` Update the value of the `key` if it exists. Otherwise, add the key-value pair to the cache. If the number of keys exceeds the `capacity`, evict the **least recently used** key.

The functions `get` and `put` must each run in `O(1)` average time complexity.

**Example:**
```
LRUCache lRUCache = new LRUCache(2);
lRUCache.put(1, 1); // cache is {1=1}
lRUCache.put(2, 2); // cache is {1=1, 2=2}
lRUCache.get(1);    // return 1
lRUCache.put(3, 3); // evicts key 2, cache is {1=1, 3=3}
lRUCache.get(2);    // return -1 (not found)
```$$,
'1 ≤ capacity ≤ 3000; 0 ≤ key ≤ 10⁴; 0 ≤ value ≤ 10⁵; At most 2×10⁵ calls to get and put',
$$import java.util.*;
class LRUCache {
    public LRUCache(int capacity) {
        // your code here
    }
    public int get(int key) {
        // your code here
    }
    public void put(int key, int value) {
        // your code here
    }
}$$,
'Optimal solution uses LinkedHashMap or a custom doubly-linked list + HashMap for true O(1). Award full correctness for both approaches. Deduct heavily if O(1) is not achieved. Check eviction order. Quality: clean node class if using custom DLL, proper encapsulation.'),

-- 5. Binary Tree Level Order Traversal
('Binary Tree Level Order Traversal', 'MEDIUM',
$$Given the `root` of a binary tree, return *the level order traversal of its nodes' values* (i.e., from left to right, level by level).

**Example 1:**
```
Input: root = [3,9,20,null,null,15,7]
Output: [[3],[9,20],[15,7]]
```

**Example 2:**
```
Input: root = [1]
Output: [[1]]
```

**Example 3:**
```
Input: root = []
Output: []
```$$,
'The number of nodes in the tree is in the range [0, 2000]; -1000 ≤ Node.val ≤ 1000',
$$import java.util.*;
class TreeNode {
    int val;
    TreeNode left, right;
    TreeNode(int val) { this.val = val; }
}
class Solution {
    public List<List<Integer>> levelOrder(TreeNode root) {
        // your code here
    }
}$$,
'Correct solution uses BFS with a queue, tracking level boundaries. Award full correctness for BFS. Award partial correctness for DFS with level tracking. Check: null root returns empty list, single node returns [[val]]. Quality: clean queue usage, avoid unnecessary re-polling.'),

-- 6. Climbing Stairs
('Climbing Stairs', 'EASY',
$$You are climbing a staircase. It takes `n` steps to reach the top.

Each time you can either climb `1` or `2` steps. In how many distinct ways can you climb to the top?

**Example 1:** Input: `n = 2` → Output: `2` (1+1, 2)
**Example 2:** Input: `n = 3` → Output: `3` (1+1+1, 1+2, 2+1)$$,
'1 ≤ n ≤ 45',
$$class Solution {
    public int climbStairs(int n) {
        // your code here
    }
}$$,
'Classic Fibonacci. Award full correctness for O(n) DP or O(1) space Fibonacci. Award partial for memoized recursion. Award minimal correctness for correct recursive with exponential time. Quality: O(1) space solution preferred.'),

-- 7. Maximum Subarray (Kadane''s)
('Maximum Subarray', 'MEDIUM',
$$Given an integer array `nums`, find the **subarray** with the largest sum, and return *its sum*.

**Example 1:**
```
Input: nums = [-2,1,-3,4,-1,2,1,-5,4]
Output: 6   // subarray [4,-1,2,1]
```

**Example 2:** Input: `nums = [1]` → Output: `1`
**Example 3:** Input: `nums = [5,4,-1,7,8]` → Output: `23`$$,
'1 ≤ nums.length ≤ 10⁵; -10⁴ ≤ nums[i] ≤ 10⁴',
$$class Solution {
    public int maxSubArray(int[] nums) {
        // your code here
    }
}$$,
'Optimal: Kadane''s algorithm O(n). Award full correctness for Kadane''s. Deduct for divide-and-conquer (correct but O(n log n)). Check: all-negative array returns max single element. Quality: clean variable names, no unnecessary arrays.'),

-- 8. Number of Islands
('Number of Islands', 'MEDIUM',
$$Given an `m x n` 2D binary grid which represents a map of `1`s (land) and `0`s (water), return *the number of islands*.

An **island** is surrounded by water and is formed by connecting adjacent lands horizontally or vertically.

**Example 1:**
```
Input: grid = [
  ["1","1","1","1","0"],
  ["1","1","0","1","0"],
  ["1","1","0","0","0"],
  ["0","0","0","0","0"]
]
Output: 1
```$$,
'm == grid.length; n == grid[i].length; 1 ≤ m, n ≤ 300; grid[i][j] is ''0'' or ''1''',
$$class Solution {
    public int numIslands(char[][] grid) {
        // your code here
    }
}$$,
'Correct solutions: DFS flood-fill or BFS or Union-Find. All are O(m*n). Award full correctness for any correct traversal that properly marks visited cells. Deduct for not handling boundary conditions or re-visiting cells. Quality: clean recursive DFS preferred; check for stack overflow mention on large input.'),

-- 9. Coin Change
('Coin Change', 'MEDIUM',
$$You are given an integer array `coins` representing coins of various denominations and an integer `amount` representing a total amount of money.

Return *the fewest number of coins that you need to make up that amount*. If that amount cannot be made, return `-1`.

**Example 1:**
```
Input: coins = [1,5,11], amount = 11
Output: 1
```

**Example 2:**
```
Input: coins = [2], amount = 3
Output: -1
```$$,
'1 ≤ coins.length ≤ 12; 1 ≤ coins[i] ≤ 2³¹-1; 0 ≤ amount ≤ 10⁴',
$$import java.util.*;
class Solution {
    public int coinChange(int[] coins, int[] amount) {
        // Hint: parameter above is wrong for testing convenience; use int amount
    }
    public int coinChange(int[] coins, int amount) {
        // your code here
    }
}$$,
'Correct: bottom-up DP O(amount * coins.length). Award full for BFS (also optimal). Deduct for greedy (incorrect). Check: amount=0 returns 0, no solution returns -1. Quality: proper dp array initialization, clean loop structure.'),

-- 10. Dijkstra Shortest Path
('Network Delay Time', 'HARD',
$$You are given a network of `n` nodes, labeled from `1` to `n`. You are also given `times`, a list of travel times as directed edges `times[i] = (ui, vi, wi)`, where `ui` is the source node, `vi` is the target node, and `wi` is the time it takes for a signal to travel from source to target.

We will send a signal from a given node `k`. Return *the minimum time it takes for all the `n` nodes to receive the signal*. If it is impossible for all `n` nodes to receive the signal, return `-1`.

**Example:**
```
Input: times = [[2,1,1],[2,3,1],[3,4,1]], n = 4, k = 2
Output: 2
```$$,
'1 ≤ k ≤ n ≤ 100; 1 ≤ times.length ≤ 6000; All pairs (ui, vi) are distinct; 0 ≤ wi ≤ 100',
$$import java.util.*;
class Solution {
    public int networkDelayTime(int[][] times, int n, int k) {
        // your code here – use Dijkstra''s algorithm
    }
}$$,
'Optimal: Dijkstra with a min-heap O((V+E) log V). Award full correctness for correct Dijkstra. Award partial for Bellman-Ford (O(VE), correct but slower). Verify: unreachable nodes return -1, single node returns 0. Quality: adjacency list preferred over matrix, clean priority queue usage.'),

-- 11. Word Break
('Word Break', 'HARD',
$$Given a string `s` and a dictionary of strings `wordDict`, return `true` if `s` can be segmented into a space-separated sequence of one or more dictionary words.

Note that the same word in the dictionary may be reused multiple times in the segmentation.

**Example 1:**
```
Input: s = "leetcode", wordDict = ["leet","code"]
Output: true
```

**Example 2:**
```
Input: s = "applepenapple", wordDict = ["apple","pen"]
Output: true
```

**Example 3:**
```
Input: s = "catsandog", wordDict = ["cats","dog","sand","and","cat"]
Output: false
```$$,
'1 ≤ s.length ≤ 300; 1 ≤ wordDict.length ≤ 1000; 1 ≤ wordDict[i].length ≤ 20; s and wordDict[i] consist of only lowercase English letters; All strings in wordDict are unique',
$$import java.util.*;
class Solution {
    public boolean wordBreak(String s, List<String> wordDict) {
        // your code here
    }
}$$,
'Optimal: DP O(n²) with HashSet for O(1) word lookup. Award full for correct DP. Award partial for memoized DFS. Award minimal for correct brute-force. Check empty string edge case. Quality: use HashSet for dict, clean DP loop.'),

-- 12. Trapping Rain Water
('Trapping Rain Water', 'HARD',
$$Given `n` non-negative integers representing an elevation map where the width of each bar is `1`, compute how much water it can trap after raining.

**Example 1:**
```
Input: height = [0,1,0,2,1,0,1,3,2,1,2,1]
Output: 6
```

**Example 2:**
```
Input: height = [4,2,0,3,2,5]
Output: 9
```$$,
'n == height.length; 1 ≤ n ≤ 2×10⁴; 0 ≤ height[i] ≤ 10⁵',
$$class Solution {
    public int trap(int[] height) {
        // your code here
    }
}$$,
'Optimal: two-pointer O(n) O(1) space. Award full for two-pointer or monotonic stack. Award strong partial for O(n) space precomputation (left max / right max arrays). Deduct for O(n²) brute force but award partial correctness. Quality: two-pointer is cleanest; check for clear pointer movement logic.');
