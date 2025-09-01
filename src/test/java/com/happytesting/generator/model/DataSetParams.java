package com.happytesting.generator.model;

import lombok.Getter;

@Getter
public final class DataSetParams {

    private final long hashCount;
    private final long sourceCount;
    private final long periodCount;
    private final boolean matched;

    /**
     * Constructs a new DataSetParams object with specified parameters.
     * <p>
     * Each hash value will be generated and associated with every source for all the specified periods.
     * <p>
     * For example, if `hashCount` is 2, `sourceCount` is 3, and `periodCount` is 4,
     * this means that each of the 2 hash values will be repeated for all 3 sources across all 4 periods,
     * resulting in a total of 2×3×4 = 24 aggregates.
     *
     * @param hashCount   The number of hash entries.
     * @param sourceCount The number of source entries.
     * @param periodCount The number of period entries.
     * @param matched     Whether the data is matched or not.
     */
    public DataSetParams(long hashCount, long sourceCount, long periodCount, boolean matched) {
        this.hashCount = hashCount;
        this.sourceCount = sourceCount;
        this.periodCount = periodCount;
        this.matched = matched;
    }

    /**
     * Constructs a new DataSetParams object with default source count and unmatched state.
     * <p>
     * Each hash value will be generated and associated with only 1 source for all the specified periods.
     * <p>
     * For example, if `hashCount` is 2 and `periodCount` is 4,
     * this means that each of the 2 hash values will be created for all 4 periods,
     * resulting in a total of 2×1×4 = 8 aggregates.
     *
     * @param hashCount   The number of hash entries.
     * @param periodCount The number of period entries.
     */
    public DataSetParams(long hashCount, long periodCount) {
        this(hashCount, 1, periodCount, false);
    }

    /**
     * Constructs a new DataSetParams object with a default source count.
     * <p>
     * Each hash value will be generated and associated with only 1 source for all the specified periods.
     * The data can be either matched or unmatched.
     * <p>
     * For example, if `hashCount` is 3, `periodCount` is 5, and `matched` is true,
     * this means that each of the 3 hash values will be created for all 5 periods,
     * resulting in a total of 3×1×5 = 15 aggregates.
     *
     * @param hashCount   The number of hash entries.
     * @param periodCount The number of period entries.
     * @param matched     Whether the data is matched or not.
     */
    public DataSetParams(long hashCount, long periodCount, boolean matched) {
        this(hashCount, 1, periodCount, matched);
    }

    /**
     * Constructs a new DataSetParams object with default source and period counts.
     * <p>
     * Each hash value will be generated and associated with only 1 source and a single period.
     * The data can be either matched or unmatched.
     * <p>
     * For example, if `hashCount` is 4 and `matched` is false,
     * this means that each of the 4 hash values will be created for just 1 period,
     * resulting in a total of 4×1×1 = 4 aggregates.
     *
     * @param hashCount The number of hash entries.
     * @param matched   Whether the data is matched or not.
     */
    public DataSetParams(long hashCount, boolean matched) {
        this(hashCount, 1, 1, matched);
    }

    /**
     * Calculates and returns the aggregate count based on hash, source, and period counts.
     *
     * @return The total aggregates count.
     */
    public long aggregatesCount() {
        return hashCount * sourceCount * periodCount;
    }
}
