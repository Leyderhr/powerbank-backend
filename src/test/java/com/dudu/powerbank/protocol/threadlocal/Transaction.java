package com.dudu.powerbank.protocol.threadlocal;

import lombok.Data;

@Data
public class Transaction {
    private long index;
    private String name;

    @Override
    public String toString() {
        return "Transaction{" +
                "index=" + index +
                ", name='" + name + '\'' +
                '}' + "@" + Integer.toHexString(hashCode());
    }
}
