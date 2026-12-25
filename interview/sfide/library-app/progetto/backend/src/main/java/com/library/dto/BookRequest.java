package com.library.dto;

/** A member asking for a book, to borrow it or to join its waiting list. */
public record BookRequest(Long bookId, Long memberId) {
}
