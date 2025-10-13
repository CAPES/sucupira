package br.gov.capes.arq.dao.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import javax.inject.Qualifier;

/**
 * 
 * @author Mário Melo
 *
 */
@Qualifier
@Target( { ElementType.TYPE, ElementType.METHOD,ElementType.FIELD,ElementType.PARAMETER })
@Retention(RetentionPolicy.RUNTIME)
public @interface PostgresConnection {

}
