package pe.edu.vallegrande.sparkplantilla.validation;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import pe.edu.vallegrande.contracts.PlantillaSchema;
import pe.edu.vallegrande.contracts.QualityRule;

import java.util.List;

import static org.apache.spark.sql.functions.expr;
import static org.apache.spark.sql.functions.col;
import static pe.edu.vallegrande.sparkplantilla.validation.ValidationRules.rule;

public final class SaleValidator implements TableValidator {

    private static final String EMAIL_PATTERN = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    @Override
    public String table() {
        return PlantillaSchema.PLANTILLA;
    }

    @Override
    public Dataset<Row> check(Dataset<Row> raw, ReferenceData references) {
        return ValidationRules.check(table(), raw, List.of(
                rule(ValidationRules.invalidPositive(
                        expr("try_cast(regexp_replace(trim(`Quantity`), '[,$]', '') AS INT)")),
                        QualityRule.CANTIDAD_INEXISTENTE)));
    }

    @Override
    public Dataset<Row> silver(Dataset<Row> check) {
        return ValidationRules.valid(check).select(ValidationRules.columns(PlantillaSchema.columns(table())));
    }

    @Override
    public ReferenceData publish(Dataset<Row> check, ReferenceData reference) {
        return reference.wihtSale(ValidationRules.valid(check)
                .select(col("Product Category").alias("prod_catg"))
        );
    }
}
