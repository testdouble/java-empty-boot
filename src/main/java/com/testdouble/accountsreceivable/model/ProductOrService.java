package com.testdouble.accountsreceivable.model;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * A line item must be either a product or a service, and not both.
 */
@Documented
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ProductOrServiceValidator.class)
public @interface ProductOrService {
    String message() default "A line item must be either a product or a service";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
