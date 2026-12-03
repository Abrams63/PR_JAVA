module order.storage {
    requires transitive order.processing;
    requires static lombok;

    exports dut.java.pr4.storage;
}
