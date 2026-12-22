package org.example.classes;

import org.example.annotations.GeneratableWithDepth;

public class BinaryTreeNode {
    private final Integer data;
    @GeneratableWithDepth(generationDepth = 2)
    private BinaryTreeNode left;
    @GeneratableWithDepth(generationDepth = 3)
    private BinaryTreeNode right;

    public BinaryTreeNode(Integer data, BinaryTreeNode left, BinaryTreeNode right) {
        this.data = data;
        this.left = left;
        this.right = right;
    }

    public Integer getData() {
        return data;
    }

    public BinaryTreeNode getLeft() {
        return left;
    }

    public BinaryTreeNode getRight() {
        return right;
    }

    public void setLeft(BinaryTreeNode left) {
        this.left = left;
    }

    public void setRight(BinaryTreeNode right) {
        this.right = right;
    }
}
