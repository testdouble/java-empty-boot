package com.testdouble.accountsreceivable.model;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ProductOrServiceValidator implements ConstraintValidator<ProductOrService, LineItem> {
    @Override
    public boolean isValid(LineItem lineItem, ConstraintValidatorContext context) {
        if (lineItem.getProduct() == null && lineItem.getService() == null) {
            return fail(context, "A line item must be either a product or a service");
        } else if (lineItem.getProduct() != null && lineItem.getService() != null) {
            return fail(context, "A line item can't be both a product and a service");
        }
        return true;
    }

    private boolean fail(ConstraintValidatorContext context, String message) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message).addConstraintViolation();
        return false;
    }
}
