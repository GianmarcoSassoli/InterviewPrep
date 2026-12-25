package com.library.model;

public enum HoldStatus {
    /** In line, the book is not here yet. */
    WAITING,
    /** The book is on the pickup shelf for this member. */
    READY,
    /** The member borrowed the book. */
    COLLECTED,
    CANCELLED
}
