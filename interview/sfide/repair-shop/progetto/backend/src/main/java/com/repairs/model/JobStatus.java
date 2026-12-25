package com.repairs.model;

public enum JobStatus {

    /** In the queue. */
    WAITING,

    /** On the bench. */
    REPAIRING,

    /** Repaired, but not checked yet. */
    CHECKING,

    /** The customer can come and get it. */
    READY,

    CANCELLED
}
