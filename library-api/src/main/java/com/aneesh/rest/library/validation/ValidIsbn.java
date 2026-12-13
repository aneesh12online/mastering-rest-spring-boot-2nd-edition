package com.aneesh.rest.library.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = IsbnValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidIsbn {
    String message() default "must be a valid ISBN-13 (for example 978-0-306-40615-7)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
