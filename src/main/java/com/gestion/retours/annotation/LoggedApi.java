package com.gestion.retours.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marque un contrôleur REST pour journalisation / timing (aspect AOP).
 * Équivalent « middleware » : log durée + contexte sans polluer chaque méthode.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface LoggedApi {

    /** Libellé court dans les logs (ex. {@code Retours}, {@code Auth}). */
    String value() default "";
}
