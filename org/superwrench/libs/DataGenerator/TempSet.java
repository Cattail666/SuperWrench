package org.superwrench.libs.DataGenerator;

public class TempSet {
    @FunctionalInterface
    public interface Function4<A, B, C, D, R> {
        R apply(A a, B b, C c, D d);
    }
}
