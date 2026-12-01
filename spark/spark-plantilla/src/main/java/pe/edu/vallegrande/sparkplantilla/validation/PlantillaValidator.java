package pe.edu.vallegrande.sparkplantilla.validation;

import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import pe.edu.vallegrande.sparkcore.layer.BronzeTables;
import pe.edu.vallegrande.sparkcore.layer.ValidationResult;
import pe.edu.vallegrande.sparkplantilla.extracion.CsvExtractor;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.apache.spark.sql.functions.col;

public final class PlantillaValidator {

    private final List<TableValidator> validators ;

    public PlantillaValidator(){
        this(List.of(new SaleValidator()));
    }

    public PlantillaValidator(List<TableValidator> validators){
        this.validators = List.copyOf(validators);
    }

    public ValidationResult validate(BronzeTables bronze) {
        Map<String, Dataset<Row>> checked = new LinkedHashMap<>();
        Map<String, Dataset<Row>> silver = new LinkedHashMap<>();
        ReferenceData references = ReferenceData.empety();
        Dataset<Row> reject = null;
        for (TableValidator validator : validators){
            Dataset<Row> table = validator.check(bronze.table(validator.table()) , references);
            references = validator.publish(table, references);
            checked.put(validator.table(), table);
            silver.put(validator.table(), validator.silver(table));
            Dataset<Row> invalid = ValidationRules.rejected(validator.table(), table);
            reject = reject == null ? invalid : reject.unionByName(invalid);
        }
        return ValidationResult.of(checked, silver, reject.orderBy(col("tabla"), col(CsvExtractor.ROW)));
    }
}
