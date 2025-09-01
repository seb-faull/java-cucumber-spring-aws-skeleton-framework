package com.happytesting.aws.client.common.enums;

import lombok.AllArgsConstructor;
import lombok.ToString;

@ToString(onlyExplicitlyIncluded = true)
@AllArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public enum DomainEvent {

    MATCH_CHANGED("MatchChanged");

    @ToString.Include
    private final String value;

}
