package com.mayik.order_service.application.port.out;

import java.util.function.Supplier;

public interface TxRunner {
    <T> T inTransaction(Supplier<T> action);
}