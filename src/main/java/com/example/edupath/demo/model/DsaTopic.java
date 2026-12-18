package com.example.edupath.demo.model;

public enum DsaTopic {
    ARRAYS_STRINGS("Arrays & Strings", 30),
    BINARY_SEARCH_SLIDING_WINDOW("Binary Search & Sliding Window", 18),
    LINKED_LIST("Linked Lists", 14),
    STACKS_QUEUES("Stacks & Queues", 14),
    TREES_BST("Trees & BST", 22),
    HEAPS_TRIES("Heaps & Tries", 12),
    GRAPHS("Graphs & BFS/DFS", 20),
    DYNAMIC_PROGRAMMING("Dynamic Programming", 25),
    GREEDY_BACKTRACKING("Greedy & Backtracking", 16),
    BIT_MATH("Bit Manipulation & Math", 12);

    private final String displayName;
    private final int defaultTarget;

    DsaTopic(String displayName, int defaultTarget) {
        this.displayName = displayName;
        this.defaultTarget = defaultTarget;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getDefaultTarget() {
        return defaultTarget;
    }
}
