module order.processing {
    requires static lombok;

    exports dut.java.pr4.processing;
    exports dut.java.pr4.processing.model;

    exports dut.java.pr4.processing.validation to order.storage;
}
