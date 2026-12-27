package org.ura.application;

import java.util.function.Supplier;

/** Runs a use case so that everything it changes is saved, or nothing is. */
public interface Transactions {

    <T> T run(Supplier<T> work);
}
