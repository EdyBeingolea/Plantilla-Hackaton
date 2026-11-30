package pe.edu.vallegrande.sparkplantilla.validation;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import pe.edu.vallegrande.contracts.PlantillaSchema;
import pe.edu.vallegrande.contracts.QualityRule;

import java.util.List;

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
        Dataset<Row> joined = raw.join(references.plantilla().select(col("prod_catg"))) ;
        return  ValidationRules.check(table(), joined, List.of(
           rule(col("Quantity").isNotNull().and(col("Quantity").isNull()), QualityRule.CANTIDAD_INEXISTENTE)
        ));
    }

    @Override
    public Dataset<Row> silver(Dataset<Row> check) {
        return null;
    }

    @Override
    public ReferenceData publish(Dataset<Row> check, ReferenceData reference) {
        return reference.wihtSale(ValidationRules.valid(check)
                .select(col("Product Category").alias("prod_catg"))
        );
    }
}
