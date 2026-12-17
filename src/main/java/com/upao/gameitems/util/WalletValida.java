package com.upao.gameitems.util;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import jakarta.validation.constraints.Pattern;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = {})
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Pattern(regexp = Constantes.PATRON_WALLET, message = Constantes.MENSAJE_WALLET)
public @interface WalletValida {

    String message() default Constantes.MENSAJE_WALLET;

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
