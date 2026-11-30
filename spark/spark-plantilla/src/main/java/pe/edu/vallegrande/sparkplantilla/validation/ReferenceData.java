package pe.edu.vallegrande.sparkplantilla.validation;

import org.apache.spark.sql.Column;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import pe.edu.vallegrande.contracts.QualityRule;

import java.util.List;

import static org.apache.spark.sql.functions.col;

public record ReferenceData(Dataset<Row> plantilla) {


    public static ReferenceData empety() {
        return new ReferenceData(null);
    }

    public static List<Column> enrollmentRules() {
        return List.of(
                ValidationRules.rule(col("Product Category").isNull().and(col("prod_catg").isNotNull()), QualityRule.CAMPO_REQUERIDO)
        );
    }

    public ReferenceData wihtSale(Dataset<Row> value) {
        return new ReferenceData(value);
    }

    public Dataset<Row> joinEnrollment(Dataset<Row> facts) {
        return facts
                .join(plantilla, col("Product Category").equalTo(col("prod_catg")), "left");
    }

}
