package com.doug.microshop.product.application.exception;

public class ProductConflictException extends RuntimeException {

    public ProductConflictException(String name) {
        super("Já existe um produto com o nome: " + name);
    }
}