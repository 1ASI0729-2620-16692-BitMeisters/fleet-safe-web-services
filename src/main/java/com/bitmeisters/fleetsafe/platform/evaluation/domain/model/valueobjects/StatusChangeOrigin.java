package com.bitmeisters.fleetsafe.platform.evaluation.domain.model.valueobjects;

/**
 * What changed the operational status of a vehicle.
 */
public enum StatusChangeOrigin {
    /** The first evaluation of a completed inspection. */
    INSPECTION,
    /** A new evaluation of an inspection that had already been evaluated, after a corrective action. */
    REEVALUATION,
    /** A supervisor or an administrator lifted the block of the vehicle, giving a reason. */
    BLOCK_LIFT
}
