package com.bancoestudio.infrastructure.persistence;

import org.hibernate.boot.model.FunctionContributions;
import org.hibernate.boot.model.FunctionContributor;
import org.hibernate.type.StandardBasicTypes;

/**
 * Registra en Hibernate la función SQL public.f_unaccent (creada en supabase_schema.sql) con retorno String,
 * para usarla en JPQL: f_unaccent(lower(m.nombre)) like :patron  ->  "calculo" encuentra "Cálculo".
 * Se carga vía META-INF/services/org.hibernate.boot.model.FunctionContributor.
 */
public class PostgresFunctionContributor implements FunctionContributor {

    @Override
    public void contributeFunctions(FunctionContributions functionContributions) {
        functionContributions.getFunctionRegistry().registerPattern(
                "f_unaccent",
                "public.f_unaccent(?1)",
                functionContributions.getTypeConfiguration().getBasicTypeRegistry().resolve(StandardBasicTypes.STRING));
    }
}
