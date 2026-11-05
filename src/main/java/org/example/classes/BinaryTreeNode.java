package org.example.classes;

import org.example.annotations.Generatable;

public class BinaryTreeNode {
    private Integer data;
    @Generatable(generationDepth = 2)
    private BinaryTreeNode left;
    @Generatable(generationDepth = 3)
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
