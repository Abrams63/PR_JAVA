module order.concurrency {
    requires transitive order.storage;
    requires static lombok;

    exports dut.java.pr4.concurrency;
}
