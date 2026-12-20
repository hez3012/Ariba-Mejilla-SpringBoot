package com.pup.taguig.myblog.service.support;

import java.util.function.Function;

@FunctionalInterface
public interface DtoMapper<S, T> extends Function<S, T> {

    T map(S source);

    @Override
    default T apply(S source) {
        return map(source);
    }
}
